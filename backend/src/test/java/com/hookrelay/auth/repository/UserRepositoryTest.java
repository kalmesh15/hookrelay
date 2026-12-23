package com.hookrelay.auth.repository;

import com.hookrelay.auth.entity.User;
import com.hookrelay.auth.enums.UserStatus;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    private User user;

    @BeforeEach
    void setUp() {

        user = new User("Kalmesh", "kalmesh@example.com", "dummyPasswordHash");
    }

    // Test 1: Save user successfully

    @Test
    void shouldSaveUserSuccessfully() {

        User savedUser = userRepository.saveAndFlush(user);

        assertNotNull(savedUser.getId());
        assertEquals("Kalmesh", savedUser.getFullName());
        assertEquals("kalmesh@example.com", savedUser.getEmail());
    }

    // Test 2: Find user by email

    @Test
    void shouldFindUserByEmail() {

        userRepository.saveAndFlush(user);
        entityManager.clear();
        Optional<User> result = userRepository.findByEmail("kalmesh@example.com");

        assertTrue(result.isPresent());
        assertEquals("Kalmesh", result.orElseThrow().getFullName());
    }

    // Test 3: Find an unknown email

    @Test
    void shouldReturnEmptyForUnknownEmail() {

        Optional<User> result = userRepository.findByEmail("unknown@example.com");

        assertTrue(result.isEmpty());
    }

    // Test 4: Check whether email exists

    @Test
    void shouldCheckIfEmailExists() {

        userRepository.saveAndFlush(user);

        boolean exists = userRepository.existsByEmail("kalmesh@example.com");

        assertTrue(exists);
    }

    // Test 5: Verify default user status

    @Test
    void shouldAssignActiveStatusByDefault() {

        User savedUser = userRepository.saveAndFlush(user);
        entityManager.clear();

        User persistedUser = userRepository.findById(savedUser.getId()).orElseThrow();

        assertEquals(UserStatus.ACTIVE, persistedUser.getStatus());
    }

    // Test 6: Reject duplicate email

    @Test
    void shouldRejectDuplicateEmail() {

        userRepository.saveAndFlush(user);

        User duplicateUser = new User("Another Developer", "kalmesh@example.com", "anotherDummyHash");

        assertThrows(
                DataIntegrityViolationException.class,
                () -> userRepository.saveAndFlush(duplicateUser)
        );
    }

    // Test 7: Verify unknown email does not exist

    @Test
    void shouldReturnFalseForNonExistingEmail() {

        boolean exists = userRepository.existsByEmail("missing@example.com");

        assertFalse(exists);
    }

    // Test 8: Verify automatic timestamps

    @Test
    void shouldGenerateTimestampsOnSave() {

        User savedUser = userRepository.saveAndFlush(user);

        entityManager.clear();

        User persistedUser = userRepository
                .findById(savedUser.getId())
                .orElseThrow();

        assertNotNull(persistedUser.getCreatedAt());
        assertNotNull(persistedUser.getUpdatedAt());
    }
}