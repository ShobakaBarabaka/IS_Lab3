package com.shobakaBarabaka.infSys3.controller;

import com.shobakaBarabaka.infSys3.dto.RegisterRequest;
import com.shobakaBarabaka.infSys3.dto.UserResponse;
import com.shobakaBarabaka.infSys3.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService service;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return service.register(request);
    }

    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        return service.current(authentication.getName());
    }
}
