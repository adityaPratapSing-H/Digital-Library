package com.wallet.controller;

import com.wallet.dto.*;
import com.wallet.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Exposes authenticated wallet endpoints for balance, deposits, transfers, and withdrawals.
 */
@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final WalletService walletService;

    // Injects WalletService for handling wallet operations.
    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    // Returns the authenticated user's balance, role, and transaction history.
    @GetMapping
    public ResponseEntity<WalletResponse> getWallet(Authentication auth) {
        return ResponseEntity.ok(walletService.getWallet(auth.getName()));
    }

    // Adds funds to the authenticated user's wallet.
    @PostMapping("/add-money")
    public ResponseEntity<WalletOperationResponse> addMoney(
            Authentication auth,
            @Valid @RequestBody AddMoneyRequest request) {
        return ResponseEntity.ok(walletService.addMoney(auth.getName(), request));
    }

    // Transfers funds from the authenticated user to another user by email.
    @PostMapping("/transfer")
    public ResponseEntity<WalletOperationResponse> transfer(
            Authentication auth,
            @Valid @RequestBody TransferRequest request) {
        return ResponseEntity.ok(walletService.transfer(auth.getName(), request));
    }

    // Withdraws funds from the authenticated user's wallet to their bank.
    @PostMapping("/withdraw")
    public ResponseEntity<WalletOperationResponse> withdraw(
            Authentication auth,
            @Valid @RequestBody WithdrawRequest request) {
        return ResponseEntity.ok(walletService.withdraw(auth.getName(), request));
    }
}
