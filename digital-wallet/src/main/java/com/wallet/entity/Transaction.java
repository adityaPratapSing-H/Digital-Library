package com.wallet.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Records a wallet transaction (deposit, transfer, withdrawal, or reward).
 */
@Entity
@Table(name = "transactions")
public class Transaction {

    public enum Type {
        ADD_MONEY, P2P_TRANSFER, BANK_WITHDRAWAL, REWARD
    }

    public enum PaymentMethod {
        CARD, UPI, BANK, WALLET, SYSTEM
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_id", nullable = false)
    private Wallet wallet;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Type type;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal fee = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod paymentMethod;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Transaction() {
    }

    // Creates a new transaction entry for a wallet.
    public Transaction(Wallet wallet, Type type, BigDecimal amount, BigDecimal fee, PaymentMethod paymentMethod) {
        this.wallet = wallet;
        this.type = type;
        this.amount = amount;
        this.fee = fee;
        this.paymentMethod = paymentMethod;
    }

    public Long getId() { return id; }
    public Wallet getWallet() { return wallet; }
    public Type getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getFee() { return fee; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
