package com.financial.simplebanking.service;

import com.financial.simplebanking.dto.LoginRequest;
import com.financial.simplebanking.dto.LoginResponse;
import com.financial.simplebanking.dto.UserRegistrationRequest;
import com.financial.simplebanking.dto.UserResponse;
import com.financial.simplebanking.exception.UserAlreadyExistsException;
import com.financial.simplebanking.model.User;
import com.financial.simplebanking.repository.UserRepository;
import com.financial.simplebanking.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public UserResponse registerUser(UserRegistrationRequest request) {
        // Check if username already exists
        userRepository.findByUsername(request.getUsername()).ifPresent(user -> {
            throw new UserAlreadyExistsException("Username " + request.getUsername() + " already exists.");
        });

        // Create new user
        User newUser = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .build();

        User savedUser = userRepository.save(newUser);

        return UserResponse.fromEntity(savedUser);
    }
    
    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        var user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(); // Should not happen if authentication is successful
        var jwtToken = jwtService.generateToken(user);
        return LoginResponse.builder().token(jwtToken).build();
    }
}
