package com.sqllab.controller;

import com.sqllab.dto.UserDto;
import com.sqllab.security.AuthContext;
import com.sqllab.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ProfileController {

    private final AuthService authService;

    public ProfileController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/student/profile")
    public ResponseEntity<UserDto> getStudentProfile() {
        Long userId = AuthContext.getCurrentUser().userId();
        return ResponseEntity.ok(authService.getUserProfile(userId));
    }

    @GetMapping("/instructor/profile")
    public ResponseEntity<UserDto> getInstructorProfile() {
        Long userId = AuthContext.getCurrentUser().userId();
        return ResponseEntity.ok(authService.getUserProfile(userId));
    }
}
