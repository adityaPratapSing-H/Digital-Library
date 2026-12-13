package com.wallet.payment;

import com.wallet.entity.Transaction.PaymentMethod;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Handles bank payments and withdrawals.
 */
@Component
public class BankPaymentStrategy implements PaymentStrategy {

    // Identifies this strategy as BANK.
    @Override
    public PaymentMethod getMethod() {
        return PaymentMethod.BANK;
    }

    // Simulates a bank transfer and returns a confirmation string.
    @Override
    public String pay(BigDecimal amount) {
        return "Processed ₹" + amount + " via BANK";
    }
}
