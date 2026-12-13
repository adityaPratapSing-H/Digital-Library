package com.wallet.dto;

import com.wallet.entity.User.Role;

import java.math.BigDecimal;
import java.util.List;

/**
 * Response body for wallet balance, user role, and transaction history.
 */
public record WalletResponse(
        BigDecimal balance,
        Role role,
        List<TransactionResponse> transactions
) {
}
