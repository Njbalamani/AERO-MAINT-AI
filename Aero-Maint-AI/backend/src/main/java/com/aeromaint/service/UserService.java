package com.aeromaint.service;

import com.aeromaint.domain.Enums.Role;
import com.aeromaint.domain.Organization;
import com.aeromaint.domain.User;
import com.aeromaint.dto.AuthDtos.ChangePasswordRequest;
import com.aeromaint.dto.AuthDtos.CreateUserRequest;
import com.aeromaint.dto.AuthDtos.UpdateUserRequest;
import com.aeromaint.dto.AuthDtos.UserDto;
import com.aeromaint.repository.OrganizationRepository;
import com.aeromaint.repository.UserRepository;
import com.aeromaint.security.SecurityUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public UserService(UserRepository userRepository, OrganizationRepository organizationRepository,
                       PasswordEncoder passwordEncoder, AuditService auditService) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<UserDto> list() {
        return userRepository.findByOrganizationIdOrderByFullNameAsc(SecurityUtils.orgId())
                .stream().map(AuthService::toDto).toList();
    }

    @Transactional
    public UserDto create(CreateUserRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username already exists");
        }
        Organization org = organizationRepository.findById(SecurityUtils.orgId())
                .orElseThrow(() -> new NoSuchElementException("Organization not found"));
        User user = new User();
        user.setOrganization(org);
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setFullName(request.fullName());
        user.setRole(Role.valueOf(request.role()));
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setEnabled(true);
        userRepository.save(user);
        auditService.record("USER_CREATE", "User", user.getId(), "Created user " + user.getUsername());
        return AuthService.toDto(user);
    }

    @Transactional
    public UserDto update(Long id, UpdateUserRequest request) {
        User user = loadScoped(id);
        if (request.email() != null) user.setEmail(request.email());
        if (request.fullName() != null) user.setFullName(request.fullName());
        if (request.role() != null) user.setRole(Role.valueOf(request.role()));
        if (request.enabled() != null) user.setEnabled(request.enabled());
        userRepository.save(user);
        auditService.record("USER_UPDATE", "User", id, "Updated user " + user.getUsername());
        return AuthService.toDto(user);
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        User user = userRepository.findByUsername(SecurityUtils.username())
                .orElseThrow(() -> new NoSuchElementException("User not found"));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        auditService.record("PASSWORD_CHANGE", "User", user.getId(), "Password changed");
    }

    private User loadScoped(Long id) {
        return userRepository.findById(id)
                .filter(u -> u.getOrganization().getId().equals(SecurityUtils.orgId()))
                .orElseThrow(() -> new NoSuchElementException("User not found"));
    }
}
