package com.wallet.payment;

import com.wallet.entity.Transaction.PaymentMethod;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Handles card payments.
 */
@Component
public class CardPaymentStrategy implements PaymentStrategy {

    // Identifies this strategy as CARD.
    @Override
    public PaymentMethod getMethod() {
        return PaymentMethod.CARD;
    }

    // Simulates a card payment and returns a confirmation string.
    @Override
    public String pay(BigDecimal amount) {
        return "Paid ₹" + amount + " using CARD";
    }
}
