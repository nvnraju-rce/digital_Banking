package com.bytebharat.banking.api;

import com.bytebharat.banking.application.LoanService;
import com.bytebharat.banking.model.ProductModels.Loan;
import com.bytebharat.banking.model.ProductModels.LoanRequest;
import com.bytebharat.banking.model.ProductModels.LoanStatement;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class LoansController {
    private final LoanService loans;

    public LoansController(LoanService loans) {
        this.loans = loans;
    }

    @GetMapping("/api/modules/loans")
    public List<Loan> loans(@AuthenticationPrincipal Jwt jwt) {
        return loans.loans(jwt.getSubject());
    }

    @PostMapping("/api/modules/loans")
    public Loan applyLoan(@AuthenticationPrincipal Jwt jwt, @RequestBody LoanRequest request) {
        return loans.apply(jwt.getSubject(), request);
    }

    @GetMapping("/api/modules/loans/{loanId}")
    public Loan loanDetails(@AuthenticationPrincipal Jwt jwt, @PathVariable String loanId) {
        return loans.details(jwt.getSubject(), loanId);
    }

    @GetMapping("/api/modules/loans/{loanId}/statement")
    public LoanStatement loanStatement(@AuthenticationPrincipal Jwt jwt, @PathVariable String loanId) {
        return loans.statement(jwt.getSubject(), loanId);
    }
}
