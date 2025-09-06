package com.Bondly.auth.service;


import com.Bondly.auth.dto.LoginRequest;
import com.Bondly.exception.AuthenticationException;
import com.Bondly.exception.DuplicateResourceException;
import com.Bondly.security.JwtResponse;
import com.Bondly.user.dto.UserRegistrationDto;
import com.Bondly.user.model.User;
import com.Bondly.user.repository.UserRepository;
import com.Bondly.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Service
@RequiredArgsConstructor // Lombok creates a constructor for all final fields
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder; // We'll configure this next
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public User registerUser(UserRegistrationDto registrationDto) {
        // 1. Check if email already exists
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new DuplicateResourceException("Email is already in use!");
        }

        // 2. Map DTO to User entity
        User user = new User();
        user.setFirstName(registrationDto.getFirstName());
        user.setLastName(registrationDto.getLastName());
        user.setEmail(registrationDto.getEmail());
        user.setPassword(passwordEncoder.encode(registrationDto.getPassword())); // Encode the password!
        user.setDateOfBirth(registrationDto.getDateOfBirth());
        // ... set other fields if needed

        // 3. Save user to database
        return userRepository.save(user);
    }

    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtil.generateToken((UserDetails) authentication.getPrincipal());

            // Get user details to include in the response
            User user = userRepository.findByEmail(loginRequest.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found after successful authentication"));

            return new JwtResponse(jwt, user.getId(), user.getEmail(), user.getFirstName(), user.getLastName());
        } catch (BadCredentialsException e) {
            throw new AuthenticationException("Invalid email or password");
        }
    }
}