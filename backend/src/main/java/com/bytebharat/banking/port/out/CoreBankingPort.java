package com.bytebharat.banking.port.out;

import com.bytebharat.banking.model.BankingModels.Account;
import com.bytebharat.banking.model.BankingModels.AccountStatement;
import com.bytebharat.banking.model.BankingModels.BankCard;
import com.bytebharat.banking.model.BankingModels.DashboardResponse;
import com.bytebharat.banking.model.BankingModels.TransferRequest;
import com.bytebharat.banking.model.BankingModels.TransferResponse;
import com.bytebharat.banking.model.ProductModels.CasaRequest;

public interface CoreBankingPort {
    DashboardResponse dashboard(String userId);
    Account openAccount(String userId, CasaRequest request);
    Account updateAccount(String userId,String accountId,String name);
    Account accountDetails(String userId,String accountId);
    AccountStatement accountStatement(String userId,String accountId);
    TransferResponse transfer(String userId,TransferRequest request);
    BankCard setCardFrozen(String userId,String cardId,boolean frozen);
}
