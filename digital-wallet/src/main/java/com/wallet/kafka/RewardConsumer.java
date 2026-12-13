package com.wallet.kafka;

import com.wallet.entity.Transaction;
import com.wallet.entity.Transaction.PaymentMethod;
import com.wallet.entity.Transaction.Type;
import com.wallet.entity.Wallet;
import com.wallet.repository.TransactionRepository;
import com.wallet.repository.WalletRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Consumes transfer events from Kafka and credits a random cashback reward.
 */
@Service
public class RewardConsumer {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    // Injects repositories to credit the sender's wallet and save the reward transaction.
    public RewardConsumer(WalletRepository walletRepository, TransactionRepository transactionRepository) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
    }

    // Credits a random ₹5-₹50 reward to the sender's wallet on each transfer event.
    @Transactional
    @KafkaListener(topics = KafkaConfig.TOPIC, groupId = "reward-group")
    public void consume(TransferEvent event) {
        Wallet wallet = walletRepository.findByUserId(event.senderUserId())
                .orElseThrow(() -> new IllegalStateException("Wallet not found for user: " + event.senderUserId()));

        BigDecimal reward = BigDecimal.valueOf(ThreadLocalRandom.current().nextInt(5, 51));
        wallet.setBalance(wallet.getBalance().add(reward));
        walletRepository.save(wallet);

        transactionRepository.save(new Transaction(wallet, Type.REWARD, reward, BigDecimal.ZERO, PaymentMethod.SYSTEM));
    }
}
