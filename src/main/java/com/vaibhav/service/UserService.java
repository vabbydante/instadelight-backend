package com.vaibhav.service;

import com.vaibhav.dto.request.RegisterRequest;
import com.vaibhav.dto.response.UserResponse;
import com.vaibhav.model.User;
import com.vaibhav.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserResponse registerUser(RegisterRequest request) {
        // Create new User object
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword())); // hash password
        user.setRole(User.Role.CUSTOMER); // default role

        // Save to DB
        User saved = userRepository.save(user);

        // Build response
        UserResponse response = new UserResponse();
        response.setId(saved.getId());
        response.setName(saved.getName());
        response.setEmail(saved.getEmail());
        response.setRole(saved.getRole().name());

        return response;
    }
}