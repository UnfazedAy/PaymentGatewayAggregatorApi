package com.unfazeday.paymentgatewayaggregatorapi.service;

import com.unfazeday.paymentgatewayaggregatorapi.dto.authDto.AuthResponse;
import com.unfazeday.paymentgatewayaggregatorapi.dto.authDto.LoginRequest;
import com.unfazeday.paymentgatewayaggregatorapi.dto.authDto.RegisterRequest;
import com.unfazeday.paymentgatewayaggregatorapi.exception.ApiException;
import com.unfazeday.paymentgatewayaggregatorapi.model.User;
import com.unfazeday.paymentgatewayaggregatorapi.repository.UserRepository;
import com.unfazeday.paymentgatewayaggregatorapi.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    public AuthResponse register(RegisterRequest request) {
        // Check that the user doesn't exist yet
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ApiException(
                    "Email already exists",
                    HttpStatus.CONFLICT
            );
        }

        // Create new user
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setActive(true);

        User savedUser = userRepository.save(user);

        // Generate the JWT response
        String jwtToken = jwtService.generateToken(savedUser, savedUser.getId());

        return new AuthResponse(
                jwtToken,
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getFullName(),
                savedUser.getApiKey(),
                "User registered successfully"
        );
    }

    public AuthResponse login(LoginRequest request) {
        // Authenticate user
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        // If authentication is successfull then generate token
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ApiException(
                        "User not found",
                        HttpStatus.NOT_FOUND
                ));

        String jwtToken = jwtService.generateToken(user, user.getId());

        return new AuthResponse(
                jwtToken,
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getApiKey(),
                "Login successful"
        );
    }
}
