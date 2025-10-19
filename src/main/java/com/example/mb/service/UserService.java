package com.example.mb.service;

import com.example.mb.dto.RegisterRequest;
import com.example.mb.entity.UserEntity;
import com.example.mb.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserEntity register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }
        UserEntity user = new UserEntity();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
//        user.setIsAdmin(false); // Default to user
        // 🔑 ADMIN LOGIC IMPLEMENTATION
        boolean isCinemaAdmin = request.getEmail().toLowerCase().contains("@cinema.com");

        // Set isAdmin based on the check
        user.setIsAdmin(isCinemaAdmin);
        return userRepository.save(user);
    }

    public UserEntity findByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }
}
