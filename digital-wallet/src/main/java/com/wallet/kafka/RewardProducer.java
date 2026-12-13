package com.wallet.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * Publishes transfer events to the wallet-rewards Kafka topic.
 */
@Service
public class RewardProducer {

    private final KafkaTemplate<String, TransferEvent> kafkaTemplate;

    // Injects KafkaTemplate for sending TransferEvent messages.
    public RewardProducer(KafkaTemplate<String, TransferEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    // Sends a TransferEvent keyed by the sender's user ID.
    public void sendTransferEvent(TransferEvent event) {
        kafkaTemplate.send(KafkaConfig.TOPIC, event.senderUserId().toString(), event);
    }
}
