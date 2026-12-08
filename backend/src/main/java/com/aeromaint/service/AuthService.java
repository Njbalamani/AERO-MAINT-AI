package com.aeromaint.service;

import com.aeromaint.domain.User;
import com.aeromaint.dto.AuthDtos.LoginRequest;
import com.aeromaint.dto.AuthDtos.LoginResponse;
import com.aeromaint.dto.AuthDtos.UserDto;
import com.aeromaint.repository.UserRepository;
import com.aeromaint.security.JwtService;
import com.aeromaint.security.SecurityUtils;
import com.aeromaint.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuditService auditService;

    public AuthService(AuthenticationManager authenticationManager, UserRepository userRepository,
                       JwtService jwtService, AuditService auditService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.auditService = auditService;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        User user = userRepository.findByUsername(principal.getUsername())
                .orElseThrow(() -> new IllegalStateException("User disappeared during login"));
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
        String token = jwtService.generate(principal);
        auditService.record("LOGIN", "User", user.getId(), "User signed in");
        return new LoginResponse(token, "Bearer", jwtService.getExpirationMs(), toDto(user));
    }

    @Transactional(readOnly = true)
    public UserDto currentUser() {
        User user = userRepository.findByUsername(SecurityUtils.username())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
        return toDto(user);
    }

    public static UserDto toDto(User user) {
        return new UserDto(user.getId(), user.getUsername(), user.getFullName(), user.getEmail(),
                user.getRole().name(), user.getOrganization().getId(), user.getOrganization().getName(),
                user.isEnabled(), user.getLastLoginAt());
    }
}
