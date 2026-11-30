package com.vumundzuku.services;

import com.vumundzuku.Enum.RoleType;
import com.vumundzuku.dto.request.LoginRequest;
import com.vumundzuku.dto.request.RegisterRequest;
import com.vumundzuku.dto.response.JwtAuthResponse;
import com.vumundzuku.entity.User;
import com.vumundzuku.exception.BadRequestException;
import com.vumundzuku.repository.UserRepository;
import com.vumundzuku.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServices {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    // private final NotificationService notificationService;

    @Transactional
    public JwtAuthResponse register(RegisterRequest registerRequest) {

        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new BadRequestException("Email is already registered in the system: " + registerRequest.getEmail());
        }

        if (userRepository.existsByIdNumber(registerRequest.getIdNumber())) {
            throw new BadRequestException("ID number is already registered in the system: " + registerRequest.getIdNumber());
        }

        User user = User.builder()
                .firstName(registerRequest.getFirstName())
                .lastName(registerRequest.getLastName())
                .email(registerRequest.getEmail())
                .phoneNumber(registerRequest.getPhone())
                .idNumber(registerRequest.getIdNumber())
                .dateOfBirth(registerRequest.getDateOfBirth())
                .gender(registerRequest.getGender())
                .role(RoleType.USER)
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .build();

        User savedUser = userRepository.save(user);

        String token = jwtTokenProvider.generateTokenFromUsername(savedUser.getEmail());

        return JwtAuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(String.valueOf(savedUser.getId()))
                .email(savedUser.getEmail())
                .firstName(savedUser.getFirstName())
                .lastName(savedUser.getLastName())
                .role(savedUser.getRole().name())
                .idNumber(savedUser.getIdNumber())
                .build();
    }

    @Transactional(readOnly = true)
    public JwtAuthResponse login(LoginRequest loginRequest) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
        );

        String token = jwtTokenProvider.generateToken(authentication);

        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new BadRequestException("User not found with email: " + loginRequest.getEmail()));

        return JwtAuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(String.valueOf(user.getId()))
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole().name())
                .idNumber(user.getIdNumber())
                .build();
    }
}
