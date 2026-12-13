package com.wallet.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Declares the Kafka topic used for transfer cashback rewards.
 */
@Configuration
public class KafkaConfig {

    public static final String TOPIC = "wallet-rewards";

    // Creates the wallet-rewards topic with 3 partitions and 1 replica.
    @Bean
    public NewTopic walletRewardsTopic() {
        return TopicBuilder.name(TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
