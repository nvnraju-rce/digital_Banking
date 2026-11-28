package com.bytebharat.banking.api;

import com.bytebharat.banking.application.TransferService;
import com.bytebharat.banking.model.BankingModels.TransferRequest;
import com.bytebharat.banking.model.BankingModels.TransferResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

@RestController
public class TransfersController {
    private final TransferService transfers;

    public TransfersController(TransferService transfers) {
        this.transfers = transfers;
    }

    @PostMapping("/api/core/transfers")
    public TransferResponse transfer(@AuthenticationPrincipal Jwt jwt,@RequestBody TransferRequest request) {
        return transfers.transfer(jwt.getSubject(),request);
    }
}
