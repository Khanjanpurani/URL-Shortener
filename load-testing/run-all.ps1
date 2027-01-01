<#
  Runs the whole k6 suite in one go and saves every summary.

    1. shorten smoke   (rate-limit key cleared first)   -> should be all 200
    2. shorten spike   (rate-limit key cleared first)   -> 200s + fast 429s
    3. redirect smoke / load / stress / spike            -> Redis INFO stats before/after each

  Usage (from the load-testing folder, app + MySQL + Redis containers running):
    powershell -ExecutionPolicy Bypass -File .\run-all.ps1 -RedisContainer <your-redis-container-name>

  Options:
    -SkipShorten     only run the redirect tests
    -SkipRedirect    only run the shorten tests
    -PauseSeconds    rest between tests so one test does not affect the next (default 15)

  Output: .\results\<timestamp>\*.txt (k6 summaries) + summary.md (Redis hit ratio table)
#>
param(
    [Parameter(Mandatory = $true)][string]$RedisContainer,
    [switch]$SkipShorten,
    [switch]$SkipRedirect,
    [int]$PauseSeconds = 15
)

$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

$stamp = Get-Date -Format 'yyyy-MM-dd_HH-mm'
$outDir = Join-Path $PSScriptRoot "results\$stamp"
New-Item -ItemType Directory -Force -Path $outDir | Out-Null

function Invoke-Redis([string]$command) {
    # runs redis-cli INSIDE the Redis container, so you do not need redis-cli installed
    $out = docker exec $RedisContainer sh -c $command
    if ($LASTEXITCODE -ne 0) { throw "redis command failed: $command" }
    return $out
}

function Clear-RateLimit {
    # deletes every rate-limit key, so each test starts with an empty counter
    Invoke-Redis "redis-cli --scan --pattern 'rate-limit:user:*' | xargs -r redis-cli DEL" | Out-Null
    Write-Host "  rate-limit keys cleared"
}

function Get-RedisStats {
    $info = Invoke-Redis 'redis-cli INFO stats'
    $stats = @{ hits = 0; misses = 0 }
    foreach ($line in $info) {
        if ($line -match '^keyspace_hits:(\d+)') { $stats.hits = [long]$Matches[1] }
        if ($line -match '^keyspace_misses:(\d+)') { $stats.misses = [long]$Matches[1] }
    }
    return $stats
}

function Invoke-K6([string]$script, [string]$type) {
    $name = "$([IO.Path]::GetFileNameWithoutExtension($script))-$type"
    Write-Host ""
    Write-Host "=== $name ===" -ForegroundColor Cyan
    # k6 prints the final summary on stdout (saved to the file) and progress/logs on stderr (shown live)
    $lines = & k6 run -e TEST_TYPE=$type $script
    $code = $LASTEXITCODE
    $lines | Set-Content -Encoding UTF8 -Path (Join-Path $outDir "$name.txt")
    $lines | Write-Host
    # exit code 99 = a threshold failed (the test still ran); anything else non-zero = the test itself failed
    if ($code -ne 0) { Write-Host "  k6 exit code $code" -ForegroundColor Yellow }
    return $code
}

# ---------- checks before starting ----------
docker exec $RedisContainer redis-cli PING | Out-Null
if ($LASTEXITCODE -ne 0) { throw "Redis container '$RedisContainer' is not reachable" }
if (-not (Get-Command k6 -ErrorAction SilentlyContinue)) { throw "k6 is not on PATH" }

$summary = @("# k6 run $stamp", "")

# ---------- shorten ----------
if (-not $SkipShorten) {
    $summary += "## Shorten", "", "| Test | k6 exit code |", "|---|---|"
    foreach ($type in @('smoke', 'spike')) {
        Clear-RateLimit
        $code = Invoke-K6 'shorten-url-test.js' $type
        $summary += "| $type | $code |"
        Start-Sleep -Seconds $PauseSeconds
    }
    $summary += ""
}

# ---------- redirect ----------
if (-not $SkipRedirect) {
    $summary += "## Redirect (Redis cache)", "",
        "| Test | keyspace_hits | keyspace_misses | hit ratio | k6 exit code |",
        "|---|---|---|---|---|"
    foreach ($type in @('smoke', 'load', 'stress', 'spike')) {
        Clear-RateLimit   # setup() creates 200 URLs through POST /s
        $before = Get-RedisStats
        $code = Invoke-K6 'redirect.js' $type
        $after = Get-RedisStats

        $hits = $after.hits - $before.hits
        $misses = $after.misses - $before.misses
        $total = $hits + $misses
        if ($total -gt 0) { $ratio = '{0:P1}' -f ($hits / $total) } else { $ratio = 'n/a' }

        Write-Host "  Redis: hits=$hits misses=$misses ratio=$ratio" -ForegroundColor Green
        $summary += "| $type | $hits | $misses | $ratio | $code |"
        Start-Sleep -Seconds $PauseSeconds
    }
    $summary += ""
}

$summary | Set-Content -Encoding UTF8 -Path (Join-Path $outDir 'summary.md')
Write-Host ""
Write-Host "Done. Results in $outDir" -ForegroundColor Cyan
$summary | Write-Host