package com.hookrelay.auth.dto;

import com.hookrelay.auth.enums.UserStatus;

public record RegisterResponse(
        String id,
        String fullName,
        String email,
        UserStatus status,
        String message

) {
}
