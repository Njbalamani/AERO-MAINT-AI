package com.aeromaint.web;

import com.aeromaint.dto.AuthDtos.ChangePasswordRequest;
import com.aeromaint.dto.AuthDtos.LoginRequest;
import com.aeromaint.dto.AuthDtos.LoginResponse;
import com.aeromaint.dto.AuthDtos.UserDto;
import com.aeromaint.service.AuthService;
import com.aeromaint.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "Authentication")
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @Operation(summary = "Authenticate and obtain a JWT")
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @Operation(summary = "Get the currently authenticated user")
    @GetMapping("/me")
    public UserDto me() {
        return authService.currentUser();
    }

    @Operation(summary = "Change the current user's password")
    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(request);
        return ResponseEntity.ok(Map.of("message", "Password updated"));
    }
}
