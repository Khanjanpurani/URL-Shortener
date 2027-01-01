<#
  Quick functional check of the rate limiter (run BEFORE the k6 suite).

    1. one request            -> Redis counter must be 1 (proves the filter runs once per request)
    2. requests up to -Limit  -> all 200
    3. request -Limit + 1     -> 429 with a Retry-After header
    4. request with NO token  -> 401/403 expected; also look for a NullPointerException in the app log

  Usage (from the load-testing folder, containers running):
    powershell -ExecutionPolicy Bypass -File .\check-rate-limit.ps1 -RedisContainer <your-redis-container-name>
#>
param(
    [Parameter(Mandatory = $true)][string]$RedisContainer,
    [int]$Limit = 100,
    [string]$BaseUrl = 'http://localhost:8080',
    [string]$UserName = 'k6tester',
    [string]$Password = 'TestPass123!'
)

$ErrorActionPreference = 'Stop'

function Invoke-Redis([string]$command) {
    $out = docker exec $RedisContainer sh -c $command
    if ($LASTEXITCODE -ne 0) { throw "redis command failed: $command" }
    return $out
}

function Clear-RateLimit {
    Invoke-Redis "redis-cli --scan --pattern 'rate-limit:user:*' | xargs -r redis-cli DEL" | Out-Null
}

# POST /s and return status + Retry-After, without throwing on 4xx/5xx (PowerShell 5.1 throws by default)
function Send-Shorten([string]$token, [int]$n) {
    $headers = @{}
    if ($token) { $headers['Authorization'] = "Bearer $token" }
    $body = '{"url":"https://example.com/rate-limit-check?n=' + $n + '&t=' + (Get-Date).Ticks + '"}'
    try {
        $r = Invoke-WebRequest -UseBasicParsing -Method Post -Uri "$BaseUrl/s" -Headers $headers `
            -ContentType 'application/json' -Body $body
        return @{ status = [int]$r.StatusCode; retryAfter = $r.Headers['Retry-After'] }
    } catch {
        $resp = $_.Exception.Response
        if ($null -eq $resp) { throw }
        return @{ status = [int]$resp.StatusCode; retryAfter = $resp.Headers['Retry-After'] }
    }
}

function Write-Check([string]$label, [bool]$ok, [string]$detail) {
    if ($ok) { Write-Host "PASS  $label  $detail" -ForegroundColor Green }
    else { Write-Host "FAIL  $label  $detail" -ForegroundColor Red }
}

# ---------- login ----------
$login = Invoke-RestMethod -Method Post -Uri "$BaseUrl/auth/login" -ContentType 'application/json' `
    -Body (@{ userName = $UserName; password = $Password } | ConvertTo-Json)
$token = $login.token
if (-not $token) { throw 'No token in login response' }

Clear-RateLimit

# ---------- 1. one request = counter 1 ----------
$first = Send-Shorten $token 1
$key = Invoke-Redis "redis-cli --scan --pattern 'rate-limit:user:*'" | Select-Object -First 1
$count = Invoke-Redis "redis-cli GET $key"
$ttl = Invoke-Redis "redis-cli TTL $key"
Write-Check 'first request is 200' ($first.status -eq 200) "status=$($first.status)"
Write-Check 'counter after 1 request = 1' ("$count" -eq '1') "key=$key value=$count ttl=$ttl"

# ---------- 2. up to the limit = 200 ----------
$bad = 0
for ($i = 2; $i -le $Limit; $i++) {
    if ((Send-Shorten $token $i).status -ne 200) { $bad++ }
}
Write-Check "requests 2..$Limit are 200" ($bad -eq 0) "non-200=$bad"

# ---------- 3. limit + 1 = 429 + Retry-After ----------
$over = Send-Shorten $token ($Limit + 1)
Write-Check "request $($Limit + 1) is 429" ($over.status -eq 429) "status=$($over.status)"
Write-Check 'Retry-After >= 1' ([int]"0$($over.retryAfter)" -ge 1) "Retry-After=$($over.retryAfter)"

# ---------- 4. no token ----------
$anon = Send-Shorten $null 0
$anonOk = ($anon.status -eq 401) -or ($anon.status -eq 403)
Write-Check 'no token -> 401/403' $anonOk "status=$($anon.status)"
Write-Host '      Also check the app log (docker logs <app-container>) for NullPointerException in RateLimitFilter:' -ForegroundColor Yellow
Write-Host '      the error can still end as 403, because /error is not permitAll in your security config.' -ForegroundColor Yellow

Clear-RateLimit
Write-Host 'rate-limit keys cleared'