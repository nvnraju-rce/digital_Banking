package com.northstar.banking.core;

import com.northstar.banking.auth.DigitalUserRepository;
import com.northstar.banking.persistence.BankAccountRepository;
import com.northstar.banking.persistence.BankCardRepository;
import com.northstar.banking.persistence.BankTransactionRepository;
import org.springframework.stereotype.Service;

/** Core banking service. Account, transaction, and card records are loaded from JPA repositories. */
@Service
public class CoreBankingService extends PersistentCoreBankingService {
    public CoreBankingService(BankAccountRepository accounts,
                              BankTransactionRepository transactions,
                              BankCardRepository cards,
                              DigitalUserRepository users) {
        super(accounts, transactions, cards, users);
    }
}
