package com.wallet.payment;

import com.wallet.entity.Transaction.PaymentMethod;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Handles UPI payments.
 */
@Component
public class UpiPaymentStrategy implements PaymentStrategy {

    // Identifies this strategy as UPI.
    @Override
    public PaymentMethod getMethod() {
        return PaymentMethod.UPI;
    }

    // Simulates a UPI payment and returns a confirmation string.
    @Override
    public String pay(BigDecimal amount) {
        return "Paid ₹" + amount + " using UPI";
    }
}
