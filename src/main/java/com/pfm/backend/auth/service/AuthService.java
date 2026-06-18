package com.pfm.backend.auth.service;

import com.pfm.backend.auth.domain.UserAccount;
import com.pfm.backend.auth.mapper.UserMapper;
import com.pfm.backend.auth.web.dto.AuthResponse;
import com.pfm.backend.auth.web.dto.LoginRequest;
import com.pfm.backend.auth.web.dto.RegisterRequest;
import com.pfm.backend.auth.web.dto.UserResponse;
import com.pfm.backend.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public AuthResponse register(RegisterRequest req) {
        if (userMapper.findByEmail(req.email()) != null) {
            throw new IllegalArgumentException("Email already registered");
        }
        var user = new UserAccount(null, req.email(), passwordEncoder.encode(req.password()), req.displayName(), null);
        userMapper.insert(user);
        return toAuthResponse(user);
    }

    public AuthResponse login(LoginRequest req) {
        var user = userMapper.findByEmail(req.email());
        if (user == null || !passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        return toAuthResponse(user);
    }

    private AuthResponse toAuthResponse(UserAccount user) {
        String token = jwtTokenProvider.createToken(user.getId());
        return new AuthResponse(token, new UserResponse(user.getId(), user.getEmail(), user.getDisplayName()));
    }
}
