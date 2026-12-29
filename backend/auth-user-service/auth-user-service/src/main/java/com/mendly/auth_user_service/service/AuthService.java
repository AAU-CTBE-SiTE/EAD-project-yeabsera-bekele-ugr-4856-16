package com.mendly.auth_user_service.service;

import com.mendly.auth_user_service.dto.RegisterRequest;
import com.mendly.auth_user_service.entity.Role;
import com.mendly.auth_user_service.entity.User;
import com.mendly.auth_user_service.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.mendly.auth_user_service.dto.LoginRequest;
import com.mendly.auth_user_service.dto.LoginResponse;
import com.mendly.auth_user_service.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public String register(RegisterRequest request) {

        // Check whether the email is already registered
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }

        // Create a new user
        User user = new User();

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());

        // Hash the password before storing it
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Public registration always creates a CUSTOMER
        user.setRole(Role.CUSTOMER);

        // Save the user in the database
        userRepository.save(user);

        return "Registration successful";
    }
    public LoginResponse login(LoginRequest request) {

        // Find the user using their email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        // Verify the submitted password against the stored hash
        if (!passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        // Generate a JWT token
        String token = jwtService.generateToken(user);

        // Return the token and user information
        return new LoginResponse(
                user.getId(),
                token,
                user.getFullName(),
                user.getEmail(),
                user.getRole()
        );
    }
}