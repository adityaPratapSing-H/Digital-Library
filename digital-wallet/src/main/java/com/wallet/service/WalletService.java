package com.wallet.service;

import com.wallet.dto.*;
import com.wallet.entity.Transaction;
import com.wallet.entity.Transaction.PaymentMethod;
import com.wallet.entity.Transaction.Type;
import com.wallet.entity.User;
import com.wallet.entity.User.Role;
import com.wallet.entity.Wallet;
import com.wallet.kafka.RewardProducer;
import com.wallet.kafka.TransferEvent;
import com.wallet.payment.PaymentStrategyFactory;
import com.wallet.repository.TransactionRepository;
import com.wallet.repository.UserRepository;
import com.wallet.repository.WalletRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Core wallet business logic for balance queries, deposits, transfers, and withdrawals.
 */
@Service
public class WalletService {

    private static final BigDecimal REGULAR_DAILY_LIMIT = new BigDecimal("20000");
    private static final BigDecimal REGULAR_FEE_RATE = new BigDecimal("0.01");
    private static final BigDecimal PRO_FEE_RATE = new BigDecimal("0.0075");

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final PaymentStrategyFactory paymentStrategyFactory;
    private final RewardProducer rewardProducer;

    // Injects repositories, payment factory, and Kafka reward producer.
    public WalletService(
            UserRepository userRepository,
            WalletRepository walletRepository,
            TransactionRepository transactionRepository,
            PaymentStrategyFactory paymentStrategyFactory,
            RewardProducer rewardProducer) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.paymentStrategyFactory = paymentStrategyFactory;
        this.rewardProducer = rewardProducer;
    }

    // Returns the user's current balance, role, and transaction history.
    @Transactional(readOnly = true)
    public WalletResponse getWallet(String email) {
        User user = findUser(email);
        Wallet wallet = findWallet(user.getId());
        List<TransactionResponse> history = transactionRepository.findByWalletIdOrderByCreatedAtDesc(wallet.getId())
                .stream()
                .map(TransactionResponse::from)
                .toList();
        return new WalletResponse(wallet.getBalance(), user.getRole(), history);
    }

    // Adds money using the selected payment strategy and records an ADD_MONEY transaction.
    @Transactional
    public WalletOperationResponse addMoney(String email, AddMoneyRequest request) {
        User user = findUser(email);
        Wallet wallet = findWallet(user.getId());

        String confirmation = paymentStrategyFactory.getStrategy(request.paymentMethod()).pay(request.amount());
        wallet.setBalance(wallet.getBalance().add(request.amount()));
        walletRepository.save(wallet);

        saveTransaction(wallet, Type.ADD_MONEY, request.amount(), BigDecimal.ZERO, request.paymentMethod());
        return new WalletOperationResponse(confirmation, wallet.getBalance());
    }

    // Transfers money between two users by email and triggers a Kafka reward event.
    @Transactional
    public WalletOperationResponse transfer(String senderEmail, TransferRequest request) {
        String recipientEmail = request.recipientEmail().trim().toLowerCase();
        if (senderEmail.equalsIgnoreCase(recipientEmail)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot transfer to your own wallet");
        }

        User sender = findUser(senderEmail);
        User recipient = findUser(recipientEmail);
        Wallet senderWallet = findWallet(sender.getId());
        Wallet recipientWallet = findWallet(recipient.getId());

        if (senderWallet.getBalance().compareTo(request.amount()) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient balance");
        }

        senderWallet.setBalance(senderWallet.getBalance().subtract(request.amount()));
        recipientWallet.setBalance(recipientWallet.getBalance().add(request.amount()));
        walletRepository.save(senderWallet);
        walletRepository.save(recipientWallet);

        saveTransaction(senderWallet, Type.P2P_TRANSFER, request.amount(), BigDecimal.ZERO, PaymentMethod.WALLET);
        saveTransaction(recipientWallet, Type.P2P_TRANSFER, request.amount(), BigDecimal.ZERO, PaymentMethod.WALLET);
        rewardProducer.sendTransferEvent(new TransferEvent(sender.getId(), request.amount()));

        return new WalletOperationResponse("Transfer successful", senderWallet.getBalance());
    }

    // Withdraws funds to a bank account after checking role limits and applying fees.
    @Transactional
    public WalletOperationResponse withdraw(String email, WithdrawRequest request) {
        User user = findUser(email);
        Wallet wallet = findWallet(user.getId());
        BigDecimal amount = request.amount();

        if (user.getRole() == Role.REGULAR) {
            BigDecimal withdrawn24h = transactionRepository.sumUserTransactionsSince(
                    user.getId(), Type.BANK_WITHDRAWAL, LocalDateTime.now().minusHours(24));
            if (withdrawn24h.add(amount).compareTo(REGULAR_DAILY_LIMIT) > 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "REGULAR 24h withdrawal limit of ₹20,000 exceeded");
            }
        }

        BigDecimal feeRate = user.getRole() == Role.PRO ? PRO_FEE_RATE : REGULAR_FEE_RATE;
        BigDecimal fee = amount.multiply(feeRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalDebit = amount.add(fee);

        if (wallet.getBalance().compareTo(totalDebit) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient balance for withdrawal and fee");
        }

        String confirmation = paymentStrategyFactory.getStrategy(PaymentMethod.BANK).pay(amount);
        wallet.setBalance(wallet.getBalance().subtract(totalDebit));
        walletRepository.save(wallet);

        saveTransaction(wallet, Type.BANK_WITHDRAWAL, amount, fee, PaymentMethod.BANK);
        return new WalletOperationResponse(confirmation + " (fee: ₹" + fee + ")", wallet.getBalance());
    }

    // Finds a user by normalized email or throws 404.
    private User findUser(String email) {
        return userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + email));
    }

    // Finds a wallet by user ID or throws 404.
    private Wallet findWallet(Long userId) {
        return walletRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Wallet not found"));
    }

    // Persists a new transaction record for the given wallet.
    private void saveTransaction(Wallet wallet, Type type, BigDecimal amount, BigDecimal fee, PaymentMethod method) {
        transactionRepository.save(new Transaction(wallet, type, amount, fee, method));
    }
}
