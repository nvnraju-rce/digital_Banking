package com.bytebharat.banking.api;

import com.bytebharat.banking.application.AccountService;
import com.bytebharat.banking.model.BankingModels.Account;
import com.bytebharat.banking.model.BankingModels.AccountStatement;
import com.bytebharat.banking.model.ProductModels.CasaRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PutMapping;
import com.bytebharat.banking.model.ProductModels.CasaUpdateRequest;

import java.util.List;

@RestController
public class AccountsController {
    private final AccountService accounts;

    public AccountsController(AccountService accounts) {
        this.accounts = accounts;
    }

    @GetMapping({"/api/core/accounts", "/api/modules/casa"})
    public List<Account> accounts(@AuthenticationPrincipal Jwt jwt) {
        return accounts.accounts(jwt.getSubject());
    }

    @PostMapping("/api/modules/casa")
    public Account openCasa(@AuthenticationPrincipal Jwt jwt,@RequestBody CasaRequest request) {
        return accounts.openAccount(jwt.getSubject(),request);
    }

    @PutMapping("/api/modules/casa/{accountId}")
    public Account updateCasa(@AuthenticationPrincipal Jwt jwt,@PathVariable String accountId,@RequestBody CasaUpdateRequest request){return accounts.updateAccount(jwt.getSubject(),accountId,request.name());}

    @GetMapping("/api/modules/casa/{accountId}")
    public Account accountDetails(@AuthenticationPrincipal Jwt jwt,@PathVariable String accountId) {
        return accounts.details(jwt.getSubject(),accountId);
    }

    @GetMapping("/api/modules/casa/{accountId}/statement")
    public AccountStatement accountStatement(@AuthenticationPrincipal Jwt jwt,@PathVariable String accountId) {
        return accounts.statement(jwt.getSubject(),accountId);
    }
}
