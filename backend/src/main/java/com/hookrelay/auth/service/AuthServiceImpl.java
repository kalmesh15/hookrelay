package com.hookrelay.auth.service;

import com.hookrelay.auth.dto.RegisterRequest;
import com.hookrelay.auth.dto.RegisterResponse;
import com.hookrelay.auth.entity.User;
import com.hookrelay.auth.exception.EmailAlreadyExistsException;
import com.hookrelay.auth.repository.UserRepository;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public RegisterResponse register(RegisterRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException();
        }

        String passwordHash =
                passwordEncoder.encode(request.password());

        User user = new User(
                request.fullName().trim(),
                email,
                passwordHash
        );

        User savedUser;

        try {
            savedUser = userRepository.saveAndFlush(user);

        } catch (DataIntegrityViolationException exception) {

            if (isDuplicateEmail(exception)) {
                throw new EmailAlreadyExistsException();
            }

            throw exception;
        }

        return new RegisterResponse(
                savedUser.getId().toString(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getStatus(),
                "User registered successfully"
        );
    }

    private boolean isDuplicateEmail(
            DataIntegrityViolationException exception) {

        Throwable cause = exception;

        while (cause != null) {

            if (cause instanceof ConstraintViolationException violation) {

                String constraintName = violation.getConstraintName();

                return constraintName != null &&
                        (constraintName.equalsIgnoreCase("uk_users_email")
                                || constraintName.toLowerCase(Locale.ROOT)
                                .endsWith(".uk_users_email"));
            }

            cause = cause.getCause();
        }

        return false;
    }
}