package com.wallet.dto;

import com.wallet.entity.Transaction.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Request body for adding money to the wallet.
 */
public record AddMoneyRequest(
        @NotNull(message = "Amount is required") @DecimalMin(value = "0.01", message = "Amount must be positive") BigDecimal amount,
        @NotNull(message = "Payment method is required") PaymentMethod paymentMethod
) {
}
