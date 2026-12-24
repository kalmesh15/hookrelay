package com.hookrelay.auth.service;

import com.hookrelay.auth.dto.RegisterRequest;
import com.hookrelay.auth.dto.RegisterResponse;
import com.hookrelay.auth.entity.User;
import com.hookrelay.auth.enums.UserStatus;
import com.hookrelay.auth.exception.EmailAlreadyExistsException;
import com.hookrelay.auth.repository.UserRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        // Arrange
        RegisterRequest request = new RegisterRequest(
                "Kalmesh",
                "kalmesh@gmail.com",
                "SecurePassword@123"
        );

        when(userRepository.existsByEmail("kalmesh@gmail.com"))
                .thenReturn(true);

        // Act and Assert
        assertThrows(
                EmailAlreadyExistsException.class,
                () -> authService.register(request)
        );

        // Verify
        verify(userRepository).existsByEmail("kalmesh@gmail.com");

        verifyNoInteractions(passwordEncoder);

        verify(userRepository, never())
                .saveAndFlush(any(User.class));
    }

    @Test
    void shouldRegisterUserSuccessfully() {

        // Arrange
        RegisterRequest request = new RegisterRequest(
                "Kalmesh",
                "  KALMESH@GMAIL.COM  ",
                "SecurePassword@123"
        );

        String normalizedEmail = "kalmesh@gmail.com";
        String encodedPassword = "mockEncodedPassword";

        when(userRepository.existsByEmail(normalizedEmail))
                .thenReturn(false);

        when(passwordEncoder.encode(request.password()))
                .thenReturn(encodedPassword);

        User savedUser = mock(User.class);

        when(savedUser.getId()).thenReturn(1L);
        when(savedUser.getFullName()).thenReturn("Kalmesh");
        when(savedUser.getEmail()).thenReturn(normalizedEmail);
        when(savedUser.getStatus()).thenReturn(UserStatus.ACTIVE);

        when(userRepository.saveAndFlush(any(User.class)))
                .thenReturn(savedUser);

        // Act
        RegisterResponse response = authService.register(request);

        // Assert
        assertEquals("1", response.id());
        assertEquals("Kalmesh", response.fullName());
        assertEquals(normalizedEmail, response.email());
        assertEquals(UserStatus.ACTIVE, response.status());

        // Capture
        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).saveAndFlush(userCaptor.capture());

        User capturedUser = userCaptor.getValue();

        // Verify actual entity
        assertEquals("Kalmesh", capturedUser.getFullName());
        assertEquals(normalizedEmail, capturedUser.getEmail());
        assertEquals(encodedPassword, capturedUser.getPasswordHash());
        assertNotEquals(request.password(), capturedUser.getPasswordHash());
        assertEquals(UserStatus.ACTIVE, capturedUser.getStatus());

        // Verify interactions
        verify(userRepository).existsByEmail(normalizedEmail);
        verify(passwordEncoder).encode(request.password());
    }


    @Test
    void shouldThrowEmailAlreadyExistsWhenDatabaseRejectsDuplicateEmail() {

        // Arrange
        RegisterRequest request = new RegisterRequest(
                "Kalmesh",
                "kalmesh@gmail.com",
                "SecurePassword@123"
        );

        when(userRepository.existsByEmail(request.email()))
                .thenReturn(false);

        when(passwordEncoder.encode(request.password()))
                .thenReturn("mockEncodedPassword");

        ConstraintViolationException constraintException =
                mock(ConstraintViolationException.class);

        when(constraintException.getConstraintName())
                .thenReturn("uk_users_email");

        DataIntegrityViolationException databaseException =
                new DataIntegrityViolationException(
                        "Duplicate email",
                        constraintException
                );

        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(databaseException);

        // Act and Assert
        assertThrows(
                EmailAlreadyExistsException.class,
                () -> authService.register(request)
        );

        // Verify
        verify(userRepository).existsByEmail(request.email());
        verify(passwordEncoder).encode(request.password());
        verify(userRepository).saveAndFlush(any(User.class));
    }


    @Test
    void shouldRethrowUnexpectedDatabaseIntegrityViolation() {

        // Arrange
        RegisterRequest request = new RegisterRequest(
                "Kalmesh",
                "kalmesh@gmail.com",
                "SecurePassword@123"
        );

        when(userRepository.existsByEmail(request.email()))
                .thenReturn(false);

        when(passwordEncoder.encode(request.password()))
                .thenReturn("mockEncodedPassword");

        ConstraintViolationException constraintException =
                mock(ConstraintViolationException.class);

        when(constraintException.getConstraintName())
                .thenReturn("uk_users_phone");

        DataIntegrityViolationException databaseException =
                new DataIntegrityViolationException(
                        "Unexpected constraint violation",
                        constraintException
                );

        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(databaseException);

        // Act and Assert
        DataIntegrityViolationException thrownException =
                assertThrows(
                        DataIntegrityViolationException.class,
                        () -> authService.register(request)
                );

        assertSame(databaseException, thrownException);

        // Verify
        verify(userRepository).existsByEmail(request.email());
        verify(passwordEncoder).encode(request.password());
        verify(userRepository).saveAndFlush(any(User.class));
    }
}