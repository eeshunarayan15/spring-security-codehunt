package com.codehunt.security.controller;

import com.codehunt.security.dto.TransactionRequestDTO;
import com.codehunt.security.entities.Transaction;
import com.codehunt.security.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionRepository transactionRepository;

    @PostMapping
    public ResponseEntity<String> createTransaction(@RequestBody TransactionRequestDTO requestDTO) {
        // Get current authenticated user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUser = authentication.getName();

        // Create transaction
        Transaction transaction = new Transaction();
        transaction.setFromAccount(requestDTO.getFromAccount());
        transaction.setToAccount(requestDTO.getToAccount());
        transaction.setAmount(requestDTO.getAmount());
        transaction.setTimestamp(LocalDateTime.now());
        transaction.setStatus("COMPLETED");
        transaction.setUserId(currentUser);

        // Save transaction
        transactionRepository.save(transaction);

        return ResponseEntity.ok("Transaction completed successfully");
    }

    @GetMapping
    public ResponseEntity<List<Transaction>> getMyTransactions() {
        // Get current authenticated user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUser = authentication.getName();

        // Get all transactions for this user
        List<Transaction> transactions = transactionRepository.findByUserId(currentUser);

        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Transaction> getTransaction(@PathVariable Long id) {
        // Get current authenticated user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUser = authentication.getName();

        // Get the transaction
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        // Check if the transaction belongs to the current user
        if (!transaction.getUserId().equals(currentUser)) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(transaction);
    }
}