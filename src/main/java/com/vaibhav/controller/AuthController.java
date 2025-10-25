package com.vaibhav.controller;

import com.vaibhav.dto.request.LoginRequest;
import com.vaibhav.dto.request.RegisterRequest;
import com.vaibhav.dto.request.TokenRefreshRequest;
import com.vaibhav.dto.response.AuthResponse;
import com.vaibhav.dto.response.LoginResponse;
import com.vaibhav.dto.response.UserResponse;
import com.vaibhav.model.RefreshToken;
import com.vaibhav.model.User;
import com.vaibhav.repository.UserRepository;
import com.vaibhav.service.AuthService;
import com.vaibhav.service.RefreshTokenService;
import com.vaibhav.service.UserService;
import com.vaibhav.util.JwtUtil;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthService authService;
    
    @Autowired
    private RefreshTokenService refreshTokenService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private UserRepository userRepository;

    @PostMapping("/register")
    public UserResponse register(@RequestBody RegisterRequest request) {
        return userService.registerUser(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        User user = authService.authenticate(request.getEmail(), request.getPassword());
        // Generate access token
        String accessToken = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        // Generate refresh token
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);
        return new AuthResponse(accessToken, refreshToken.getToken());
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@RequestBody TokenRefreshRequest request) {
        RefreshToken oldToken = refreshTokenService.verifyToken(request.getRefreshToken());
        User user = oldToken.getUser();
        // Generate new access token
        String newAccessToken = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        // Rotate refresh token
        RefreshToken newRefreshToken = refreshTokenService.rotateToken(oldToken);
        return new AuthResponse(newAccessToken, newRefreshToken.getToken());
    }
    
    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestBody TokenRefreshRequest request) {
        refreshTokenService.revokeToken(request.getRefreshToken());
        return ResponseEntity.ok("Logged out successfully");
    }
    
    @PostMapping("/logout-all")
    public ResponseEntity<String> logoutAll(Principal principal) {
        User user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        refreshTokenService.revokeAllTokensForUser(user);
        return ResponseEntity.ok("Logged out from all devices");
    }
}