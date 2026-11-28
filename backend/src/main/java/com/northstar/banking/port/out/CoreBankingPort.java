package com.northstar.banking.port.out;

import com.northstar.banking.model.BankingModels.Account;
import com.northstar.banking.model.BankingModels.AccountStatement;
import com.northstar.banking.model.BankingModels.BankCard;
import com.northstar.banking.model.BankingModels.DashboardResponse;
import com.northstar.banking.model.BankingModels.TransferRequest;
import com.northstar.banking.model.BankingModels.TransferResponse;
import com.northstar.banking.model.ProductModels.CasaRequest;

public interface CoreBankingPort {
    DashboardResponse dashboard(String userId);
    Account openAccount(String userId, CasaRequest request);
    Account updateAccount(String userId,String accountId,String name);
    Account accountDetails(String userId,String accountId);
    AccountStatement accountStatement(String userId,String accountId);
    TransferResponse transfer(String userId,TransferRequest request);
    BankCard setCardFrozen(String userId,String cardId,boolean frozen);
}
