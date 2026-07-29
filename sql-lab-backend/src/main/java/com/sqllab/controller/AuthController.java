package com.sqllab.controller;

import com.sqllab.dto.AuthRequest;
import com.sqllab.dto.AuthResponse;
import com.sqllab.dto.UserDto;
import com.sqllab.security.AuthContext;
import com.sqllab.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> me() {
        Long currentUserId = AuthContext.getCurrentUser().userId();
        return ResponseEntity.ok(authService.getUserProfile(currentUserId));
    }
}
