package com.hookrelay.auth.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;

public record RegisterRequest(

        @NotBlank(message = "Full name is required")
        @Size(min=3,max=120, message = "Full name must contain 3 to 120 characters")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Size(max = 254, message = "Email cannot exceed 254 characters")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min=15, max=72, message = "Password must contains 15 to 72 characters")
        String password
) {

    @Override
    public  String toString(){
        return "RegisterRequest[REDACTED]";
    }

    @AssertTrue(
            message = "Password must not exceed 72 UTF-8 bytes"
    )
    public boolean isPasswordWithinByteLimit() {

        return password == null ||
                password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
