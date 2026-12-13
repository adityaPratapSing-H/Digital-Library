package com.wallet.payment;

import com.wallet.entity.Transaction.PaymentMethod;

import java.math.BigDecimal;

/**
 * Strategy interface for processing wallet top-ups and withdrawals.
 */
public interface PaymentStrategy {

    // Returns the payment method supported by this strategy.
    PaymentMethod getMethod();

    // Processes the payment and returns a simple confirmation message.
    String pay(BigDecimal amount);
}
