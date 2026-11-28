package com.northstar.banking.application;

import com.northstar.banking.model.BankingModels.Account;
import com.northstar.banking.model.BankingModels.AccountStatement;
import com.northstar.banking.model.ProductModels.CasaRequest;
import com.northstar.banking.port.out.CoreBankingPort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService {
    private final CoreBankingPort core;

    public AccountService(CoreBankingPort core) { this.core = core; }

    public List<Account> accounts(String userId) { return core.dashboard(userId).accounts(); }
    public Account openAccount(String userId,CasaRequest request) { return core.openAccount(userId,request); }
    public Account updateAccount(String userId,String accountId,String name){return core.updateAccount(userId,accountId,name);}
    public Account details(String userId,String accountId) { return core.accountDetails(userId,accountId); }
    public AccountStatement statement(String userId,String accountId) { return core.accountStatement(userId,accountId); }
}
