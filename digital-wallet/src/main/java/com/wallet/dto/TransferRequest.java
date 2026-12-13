package com.wallet.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Request body for P2P wallet transfers.
 */
public record TransferRequest(
        @NotBlank(message = "Recipient email is required") @Email(message = "Invalid recipient email") String recipientEmail,
        @NotNull(message = "Amount is required") @DecimalMin(value = "0.01", message = "Amount must be positive") BigDecimal amount
) {
}
