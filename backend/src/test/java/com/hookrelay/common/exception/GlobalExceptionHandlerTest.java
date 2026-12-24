package com.hookrelay.common.exception;

import com.hookrelay.auth.exception.EmailAlreadyExistsException;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import org.springframework.web.bind.annotation.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .standaloneSetup(new TestController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldReturnConflictForDuplicateEmail()
            throws Exception {

        mockMvc.perform(get("/test/duplicate-email"))

                .andExpect(status()
                        .isConflict())

                .andExpect(jsonPath("$.status")
                        .value(409))

                .andExpect(jsonPath("$.errorCode")
                        .value("EMAIL_ALREADY_EXISTS"))

                .andExpect(jsonPath("$.detail")
                        .value("Email is already registered"));
    }

    @Test
    void shouldReturnBadRequestForInvalidEmail()
            throws Exception {

        String requestBody = """
                {
                    "email": "invalid-email"
                }
                """;

        mockMvc.perform(
                        post("/test/validation")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )

                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.status")
                        .value(400))

                .andExpect(jsonPath("$.errorCode")
                        .value("VALIDATION_FAILED"))

                .andExpect(jsonPath("$.errors.email")
                        .value("Invalid email format"));
    }

    @RestController
    static class TestController {

        @GetMapping("/test/duplicate-email")
        public void duplicateEmail() {
            throw new EmailAlreadyExistsException();
        }

        @PostMapping("/test/validation")
        public void validateRequest(
                @Valid @RequestBody TestRequest request) {
        }
    }

    record TestRequest(

            @NotBlank(message = "Email is required")
            @Email(message = "Invalid email format")
            String email

    ) {}
}