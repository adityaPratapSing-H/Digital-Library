package com.wallet.kafka;

import java.math.BigDecimal;

/**
 * Kafka event payload sent when a P2P transfer succeeds.
 */
public record TransferEvent(Long senderUserId, BigDecimal amount) {
}
