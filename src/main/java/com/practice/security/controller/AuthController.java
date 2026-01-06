package com.practice.security.controller;

import com.practice.security.service.impl.JwtService;
import com.practice.security.service.UserAccountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final UserAccountRepository repo;
    private final JwtService jwt;
    private final PasswordEncoder encoder;

    public AuthController(UserAccountRepository repo, JwtService jwt, PasswordEncoder encoder) {
        this.repo = repo;
        this.jwt = jwt;
        this.encoder = encoder;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> req) {
        var userOpt = repo.findByUsername(req.get("username"));
        if (userOpt.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        var user = userOpt.get();
        if (!encoder.matches(req.get("password"), user.getPasswordHash()))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        return ResponseEntity.ok(Map.of("token", jwt.generateToken(user)));
    }
}

