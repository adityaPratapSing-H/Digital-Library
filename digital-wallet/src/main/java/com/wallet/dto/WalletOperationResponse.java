package com.wallet.dto;

import java.math.BigDecimal;

/**
 * Simple response returned after add-money, transfer, or withdraw operations.
 */
public record WalletOperationResponse(
        String message,
        BigDecimal balance
) {
}
