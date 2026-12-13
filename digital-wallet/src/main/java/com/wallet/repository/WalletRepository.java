package com.wallet.repository;

import com.wallet.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Data access for Wallet entities.
 */
public interface WalletRepository extends JpaRepository<Wallet, Long> {

    // Finds a wallet by the owner's user ID.
    Optional<Wallet> findByUserId(Long userId);

    // Finds a wallet by the owner's email address.
    Optional<Wallet> findByUserEmail(String email);
}
