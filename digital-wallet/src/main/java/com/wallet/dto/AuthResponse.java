package com.wallet.dto;

import com.wallet.entity.User.Role;

/**
 * Response body containing the JWT token and user role.
 */
public record AuthResponse(String token, Role role) {
}
