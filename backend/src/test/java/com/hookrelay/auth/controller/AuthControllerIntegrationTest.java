package com.hookrelay.auth.controller;

import com.hookrelay.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import com.hookrelay.auth.entity.User;
import com.hookrelay.auth.enums.UserStatus;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .build();
    }


    @Test
    void shouldRegisterUserSuccessfully() throws Exception {

        // Arrange
        String requestBody = """
            {
                "fullName": "Kalmesh",
                "email": "Kalmesh.Test@example.com",
                "password": "SecurePassword@123"
            }
            """;

        // Act and Assert
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.fullName").value("Kalmesh"))
                .andExpect(jsonPath("$.email")
                        .value("kalmesh.test@example.com"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        // Verify database persistence
        User savedUser = userRepository
                .findByEmail("kalmesh.test@example.com")
                .orElseThrow();

        assertEquals("Kalmesh", savedUser.getFullName());
        assertEquals(UserStatus.ACTIVE, savedUser.getStatus());

        assertNotEquals(
                "SecurePassword@123",
                savedUser.getPasswordHash()
        );

        assertTrue(
                passwordEncoder.matches(
                        "SecurePassword@123",
                        savedUser.getPasswordHash()
                )
        );
    }

    @Test
    void shouldReturnConflictWhenEmailAlreadyExists() throws Exception {

        String requestBody = """
            {
                "fullName": "Kalmesh",
                "email": "duplicate@example.com",
                "password": "SecurePassword@123"
            }
            """;

        // First registration
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated());

        // Duplicate registration
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.errorCode")
                        .value("EMAIL_ALREADY_EXISTS"));
    }

    @Test
    void shouldReturnBadRequestWhenEmailIsInvalid() throws Exception {

        String requestBody = """
            {
                "fullName": "Kalmesh",
                "email": "invalid-email",
                "password": "SecurePassword@123"
            }
            """;

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errorCode")
                        .value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors.email").exists());
    }


    @Test
    void shouldReturnBadRequestWhenFullNameIsBlank() throws Exception {

        String requestBody = """
            {
                "fullName": "",
                "email": "kalmesh@example.com",
                "password": "SecurePassword@123"
            }
            """;

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errorCode")
                        .value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors.fullName").exists());
    }

    @Test
    void shouldReturnBadRequestWhenPasswordIsTooShort() throws Exception {

        String requestBody = """
            {
                "fullName": "Kalmesh",
                "email": "kalmesh@example.com",
                "password": "123"
            }
            """;

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errorCode")
                        .value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors.password").exists());
    }


}