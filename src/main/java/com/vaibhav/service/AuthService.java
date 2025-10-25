package com.vaibhav.service;

import com.vaibhav.dto.request.LoginRequest;
import com.vaibhav.dto.response.AuthResponse;
import com.vaibhav.dto.response.LoginResponse;
import com.vaibhav.model.RefreshToken;
import com.vaibhav.model.User;
import com.vaibhav.repository.UserRepository;
import com.vaibhav.util.JwtUtil;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private JwtUtil jwtUtil;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    public LoginResponse login(LoginRequest request) {
    	User user = null;
    	try {
    	    Optional<User> optionalUser = userRepository.findByEmail(request.getEmail());
    	    if (optionalUser.isPresent()) {
    	        user = optionalUser.get();
    	    }
    	} catch (RuntimeException e) {
    		e.printStackTrace();
    		log.error("Error inside login : " + user);
    	}

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials for User: " + user.getName());
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setRole(user.getRole().name());
        return response;
    }
    
    public User authenticate(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid credentials for User: " + email);
        }
        return user;
    }
}