package org.urlshortener.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.urlshortener.pojos.LoginRequest;
import org.urlshortener.pojos.LoginResponse;
import org.urlshortener.pojos.RegisterRequest;
import org.urlshortener.services.UserAuthService;

@RestController
@RequestMapping("/auth")
public class UserAuthController {

    private final UserAuthService userAuthService;

    public UserAuthController(UserAuthService userAuthService) {
        this.userAuthService = userAuthService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody @Valid RegisterRequest request) {

        userAuthService.registerUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("User registered successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest request) {

        String token = userAuthService.login(
                request.getUserName(),
                request.getPassword()
        );

        return ResponseEntity.ok(new LoginResponse(token));
    }
}