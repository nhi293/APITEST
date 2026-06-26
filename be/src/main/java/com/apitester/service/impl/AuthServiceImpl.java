package com.apitester.service.impl;

import com.apitester.dto.request.LoginRequest;
import com.apitester.dto.request.RegisterRequest;
import com.apitester.dto.response.AuthResponse;
import com.apitester.entity.User;
import com.apitester.exception.UnauthorizedException;
import com.apitester.exception.ValidationException;
import com.apitester.mapper.UserMapper;
import com.apitester.repository.UserRepository;
import com.apitester.security.JwtService;
import com.apitester.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt for user: {}", request.getUsername());

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            log.warn("Failed login attempt for user: {}", request.getUsername());
            throw new UnauthorizedException("Invalid username or password");
        }

        String token = jwtService.generateToken(user.getUsername());
        log.info("User logged in successfully: {}", user.getUsername());

        return UserMapper.toAuthResponse(user, token);
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        log.info("Registration attempt for user: {}", request.getUsername());

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ValidationException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ValidationException("Email already exists");
        }

        User user = User.builder()
                .username(request.getUsername())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .role("USER")
                .build();

        user = userRepository.save(user);

        String token = jwtService.generateToken(user.getUsername());
        log.info("User registered successfully: {}", user.getUsername());

        return UserMapper.toAuthResponse(user, token);
    }
}
