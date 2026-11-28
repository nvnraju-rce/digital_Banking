package com.bytebharat.banking.adapter.out;

import com.bytebharat.banking.core.CoreBankingService;
import com.bytebharat.banking.model.BankingModels.Account;
import com.bytebharat.banking.model.BankingModels.AccountStatement;
import com.bytebharat.banking.model.BankingModels.BankCard;
import com.bytebharat.banking.model.BankingModels.DashboardResponse;
import com.bytebharat.banking.model.BankingModels.TransferRequest;
import com.bytebharat.banking.model.BankingModels.TransferResponse;
import com.bytebharat.banking.model.ProductModels.CasaRequest;
import com.bytebharat.banking.payment.port.out.AccountLedgerPort;
import com.bytebharat.banking.port.out.CoreBankingPort;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@ConditionalOnProperty(prefix = "core.banking", name = "type", havingValue = "database", matchIfMissing = true)
public class DatabaseCoreBankingAdapter implements CoreBankingPort, AccountLedgerPort {
    private final CoreBankingService coreLedger;

    public DatabaseCoreBankingAdapter(CoreBankingService coreLedger) {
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
