package com.finance.service;

import com.finance.dto.RoleUpdateRequest;
import com.finance.dto.UserResponse;
import com.finance.entity.Role;
import com.finance.entity.User;
import com.finance.entity.UserStatus;
import com.finance.exception.ResourceNotFoundException;
import com.finance.exception.UnauthorizedException;
import com.finance.repository.RoleRepository;
import com.finance.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    public UserResponse getCurrentUser() {
        User user = getCurrentAuthenticatedUser();
        return convertToUserResponse(user);
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        if (user.getDeleted()) {
            throw new ResourceNotFoundException("User", "id", id);
        }

        return convertToUserResponse(user);
    }

    public Page<UserResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAllActive(pageable)
                .map(this::convertToUserResponse);
    }

    public void updateUserRoles(Long userId, RoleUpdateRequest request) {
        // Only ADMIN can update roles
        User currentUser = getCurrentAuthenticatedUser();
        if (!hasAdminRole(currentUser)) {
            throw new UnauthorizedException("Only admins can update user roles");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (user.getDeleted()) {
            throw new ResourceNotFoundException("User", "id", userId);
        }

        // Update roles
        Set<Role> roles = new java.util.HashSet<>();
        for (String roleName : request.getRoles()) {
            Role role = roleRepository.findByName(Role.RoleType.valueOf(roleName))
                    .orElseThrow(() -> new ResourceNotFoundException("Role", "name", roleName));
            roles.add(role);
        }

        user.setRoles(roles);
        userRepository.save(user);
        log.info("Roles updated for user: {}", user.getUsername());
    }

    public void changeUserStatus(Long userId, String newStatus) {
        // Only ADMIN can change user status
        User currentUser = getCurrentAuthenticatedUser();
        if (!hasAdminRole(currentUser)) {
            throw new UnauthorizedException("Only admins can change user status");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (user.getDeleted()) {
            throw new ResourceNotFoundException("User", "id", userId);
        }

        UserStatus status = UserStatus.valueOf(newStatus);
        user.setStatus(status);
        userRepository.save(user);
        log.info("Status changed for user: {} to {}", user.getUsername(), status);
    }

    public void softDeleteUser(Long userId) {
        // Only ADMIN can delete users
        User currentUser = getCurrentAuthenticatedUser();
        if (!hasAdminRole(currentUser)) {
            throw new UnauthorizedException("Only admins can delete users");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setDeleted(true);
        userRepository.save(user);
        log.info("User soft deleted: {}", user.getUsername());
    }

    protected User getCurrentAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findActiveUserByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("User not found"));
    }

    protected boolean hasAdminRole(User user) {
        return user.getRoles().stream()
                .anyMatch(role -> role.getName() == Role.RoleType.ADMIN);
    }

    protected boolean hasAnalystOrAdminRole(User user) {
        return user.getRoles().stream()
                .anyMatch(role -> role.getName() == Role.RoleType.ANALYST || role.getName() == Role.RoleType.ADMIN);
    }

    private UserResponse convertToUserResponse(User user) {
        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .status(user.getStatus().name())
                .roles(roles)
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
