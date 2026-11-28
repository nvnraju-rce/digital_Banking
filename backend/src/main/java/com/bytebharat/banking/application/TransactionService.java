package com.bytebharat.banking.application;

import com.bytebharat.banking.model.BankingModels.Transaction;
import com.bytebharat.banking.port.out.CoreBankingPort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionService {
    private final CoreBankingPort core;

    public TransactionService(CoreBankingPort core) { this.core = core; }

    public List<Transaction> transactions(String userId) { return core.dashboard(userId).transactions(); }
}
