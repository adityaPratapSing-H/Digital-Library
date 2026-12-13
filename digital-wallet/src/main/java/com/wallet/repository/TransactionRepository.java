package com.wallet.repository;

import com.wallet.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Data access for Transaction entities.
 */
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Returns a wallet's transactions ordered from newest to oldest.
    List<Transaction> findByWalletIdOrderByCreatedAtDesc(Long walletId);

    // Sums a user's transactions of a given type (e.g. BANK_WITHDRAWAL) since a timestamp.
    @Query("""
            SELECT COALESCE(SUM(t.amount), 0)
            FROM Transaction t
            WHERE t.wallet.user.id = :userId
              AND t.type = :type
              AND t.createdAt >= :since
            """)
    BigDecimal sumUserTransactionsSince(
            @Param("userId") Long userId,
            @Param("type") Transaction.Type type,
            @Param("since") LocalDateTime since);
}
