package org.example.api.web;

import jakarta.validation.Valid;
import org.example.api.dto.LoginRequest;
import org.example.api.dto.LoginResponse;
import org.example.api.exception.BadRequestException;
import org.example.api.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtService jwtService;
    private final String username;
    private final String password;

    public AuthController(JwtService jwtService,
                          @Value("${app.auth.username}") String username,
                          @Value("${app.auth.password}") String password) {
        this.jwtService = jwtService;
        this.username = username;
        this.password = password;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        if (!username.equals(request.username()) || !password.equals(request.password())) {
            throw new BadRequestException("Identifiants invalides");
        }
        return new LoginResponse(jwtService.generateToken(request.username()));
    }
}
