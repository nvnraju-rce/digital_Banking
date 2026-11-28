package com.northstar.banking.adapter.out;

import com.northstar.banking.core.PersistentCoreBankingService;
import com.northstar.banking.model.BankingModels.Account;
import com.northstar.banking.model.BankingModels.AccountStatement;
import com.northstar.banking.model.BankingModels.BankCard;
import com.northstar.banking.model.BankingModels.DashboardResponse;
import com.northstar.banking.model.BankingModels.TransferRequest;
import com.northstar.banking.model.BankingModels.TransferResponse;
import com.northstar.banking.model.ProductModels.CasaRequest;
import com.northstar.banking.payment.port.out.AccountLedgerPort;
import com.northstar.banking.port.out.CoreBankingPort;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class CoreBankingAdapter implements CoreBankingPort, AccountLedgerPort {
    private final PersistentCoreBankingService coreLedger;

    public CoreBankingAdapter(PersistentCoreBankingService coreLedger) {
        this.coreLedger = coreLedger;
    }

    @Override
    public DashboardResponse dashboard(String userId) {
        return coreLedger.dashboard(userId);
    }

    @Override
    public Account openAccount(String userId,CasaRequest request) {
        return coreLedger.openAccount(userId,request);
    }

    @Override
    public Account updateAccount(String userId,String accountId,String name){return coreLedger.updateAccount(userId,accountId,name);}
    @Override
    public Account accountDetails(String userId,String accountId) {
        return coreLedger.accountDetails(userId,accountId);
    }

    @Override
    public AccountStatement accountStatement(String userId,String accountId) {
        return coreLedger.accountStatement(userId,accountId);
    }

    @Override
    public TransferResponse transfer(String userId,TransferRequest request) {
        return coreLedger.transfer(userId,request);
    }

    @Override
    public BankCard setCardFrozen(String userId,String cardId, boolean frozen) {
        return coreLedger.setCardFrozen(userId,cardId, frozen);
    }

    @Override
    public TransferResponse transferOwnAccounts(String userId,TransferRequest request) {
        return coreLedger.transfer(userId,request);
    }

    @Override
    public void debitForPayment(String userId,String sourceAccountId, BigDecimal paymentAmount, BigDecimal fee,
                                String category, String memo) {
        coreLedger.debitForPayment(userId,sourceAccountId, paymentAmount, fee, category, memo);
    }

    @Override
    public void reserveForDeposit(String userId,String sourceAccountId, BigDecimal principal) {
        coreLedger.reserveForDeposit(userId,sourceAccountId, principal);
    }
}
