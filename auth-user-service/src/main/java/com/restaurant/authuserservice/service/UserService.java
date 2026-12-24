package com.restaurant.authuserservice.service;

import com.restaurant.authuserservice.dto.LoginRequest;
import com.restaurant.authuserservice.dto.LoginResponse;
import com.restaurant.authuserservice.dto.RegisterRequest;
import com.restaurant.authuserservice.dto.UserResponse;
import com.restaurant.authuserservice.dto.CreateUserRequest;

import com.restaurant.authuserservice.exception.InvalidCredentialsException;
import com.restaurant.authuserservice.model.Role;
import com.restaurant.authuserservice.model.User;
import com.restaurant.authuserservice.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // LOGIN
    public LoginResponse login(LoginRequest request, JwtService jwtService) {

        User user = userRepository.findByEmail(request.email())
                .filter(User::isActive)
                .filter(u -> passwordEncoder.matches(
                        request.password(),
                        u.getPasswordHash()))
                .orElseThrow(InvalidCredentialsException::new);

        UserResponse response = new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole()
        );

        return new LoginResponse(
                jwtService.generateToken(user),
                "Bearer",
                jwtService.getExpirationSeconds(),
                response
        );
    }

    // GET CURRENT USER
    public UserResponse getByEmail(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole()
        );
    }

    // PUBLIC CUSTOMER REGISTRATION
    @Transactional
    public UserResponse registerCustomer(RegisterRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalStateException("Email is already registered");
        }

        User user = new User();

        user.setFullName(request.fullName());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.CUSTOMER);

        User saved = userRepository.save(user);

        return new UserResponse(
                saved.getId(),
                saved.getFullName(),
                saved.getEmail(),
                saved.getRole()
        );
    }

    // ADMIN CREATES USERS
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalStateException("Email is already registered");
        }

        User user = new User();

        user.setFullName(request.fullName());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());

        User saved = userRepository.save(user);

        return new UserResponse(
                saved.getId(),
                saved.getFullName(),
                saved.getEmail(),
                saved.getRole()
        );
    }
}