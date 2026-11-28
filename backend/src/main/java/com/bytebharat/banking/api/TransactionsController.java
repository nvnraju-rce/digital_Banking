package com.bytebharat.banking.api;

import com.bytebharat.banking.application.TransactionService;
import com.bytebharat.banking.model.BankingModels.Transaction;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

@RestController
public class TransactionsController {
    private final TransactionService transactionsService;

    public TransactionsController(TransactionService transactionsService) {
        this.transactionsService = transactionsService;
    }

    @GetMapping("/api/core/transactions")
    public List<Transaction> transactions(@AuthenticationPrincipal Jwt jwt) {
        return transactionsService.transactions(jwt.getSubject());
    }
}
