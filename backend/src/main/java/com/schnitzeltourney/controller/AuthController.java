package com.schnitzeltourney.controller;

import com.schnitzeltourney.dto.LoginRequest;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication")
@RequiredArgsConstructor
public class AuthController {

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@Valid @RequestBody LoginRequest request) {
        // Scaffold only: accepts username/password but does NOT verify against a database.
        // The PasswordEncoder bean is available for future use but not called here.
        return ResponseEntity.ok(Map.of("message", "Login successful (auth not enforced in v1)"));
    }
}
