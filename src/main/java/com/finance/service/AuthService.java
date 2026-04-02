package com.finance.service;

import com.finance.dto.*;
import com.finance.entity.Role;
import com.finance.entity.User;
import com.finance.entity.UserStatus;
import com.finance.exception.InvalidCredentialsException;
import com.finance.exception.ResourceNotFoundException;
import com.finance.repository.RoleRepository;
import com.finance.repository.UserRepository;
import com.finance.security.CustomUserDetails;
import com.finance.security.JwtTokenProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    public LoginResponse register(UserRegisterRequest request) {
        // Check if username already exists
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }

        // Check if email already exists
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        // Create new user
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .status(UserStatus.ACTIVE)
                .deleted(false)
                .build();

        // Assign default VIEWER role
        Role viewerRole = roleRepository.findByName(Role.RoleType.VIEWER)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"));

        user.setRoles(new HashSet<>(Set.of(viewerRole)));
        user = userRepository.save(user);

        log.info("User registered successfully: {}", user.getUsername());

        // Generate token and return login response
        return buildLoginResponse(user);
    }

    public LoginResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );

            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            String token = jwtTokenProvider.generateToken(authentication);

            User user = userRepository.findActiveUserByUsername(request.getUsername())
                    .orElseThrow(() -> new ResourceNotFoundException("User", "username", request.getUsername()));

            log.info("User logged in successfully: {}", user.getUsername());

            Set<String> roles = user.getRoles().stream()
                    .map(role -> role.getName().name())
                    .collect(Collectors.toSet());

            return LoginResponse.builder()
                    .token(token)
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .userId(user.getId())
                    .roles(roles.stream().toList())
                    .expiresIn(jwtTokenProvider.getExpirationTime())
                    .build();
        } catch (Exception ex) {
            log.error("Authentication failed for user: {}", request.getUsername());
            throw new InvalidCredentialsException("Invalid username or password");
        }
    }

    private LoginResponse buildLoginResponse(User user) {
        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        return LoginResponse.builder()
                .username(user.getUsername())
                .email(user.getEmail())
                .userId(user.getId())
                .roles(roles.stream().toList())
                .build();
    }
}
