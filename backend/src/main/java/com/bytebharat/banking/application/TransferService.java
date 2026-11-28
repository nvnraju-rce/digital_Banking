package com.bytebharat.banking.application;

import com.bytebharat.banking.model.BankingModels.TransferRequest;
import com.bytebharat.banking.model.BankingModels.TransferResponse;
import com.bytebharat.banking.port.out.CoreBankingPort;
import org.springframework.stereotype.Service;

@Service
public class TransferService {
    private final CoreBankingPort core;

    public TransferService(CoreBankingPort core) { this.core = core; }

    public TransferResponse transfer(String userId,TransferRequest request) { return core.transfer(userId,request); }
}
