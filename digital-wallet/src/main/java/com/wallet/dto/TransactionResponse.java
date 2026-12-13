package com.wallet.dto;

import com.wallet.entity.Transaction;
import com.wallet.entity.Transaction.PaymentMethod;
import com.wallet.entity.Transaction.Type;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Public view of a single wallet transaction.
 */
public record TransactionResponse(
        Long id,
        Type type,
        BigDecimal amount,
        BigDecimal fee,
        PaymentMethod paymentMethod,
        LocalDateTime createdAt
) {
    // Converts a Transaction entity into a TransactionResponse DTO.
    public static TransactionResponse from(Transaction tx) {
        return new TransactionResponse(
                tx.getId(),
                tx.getType(),
                tx.getAmount(),
                tx.getFee(),
                tx.getPaymentMethod(),
                tx.getCreatedAt()
        );
    }
}
