package com.bytebharat.banking.adapter.out;

import com.bytebharat.banking.model.BankingModels.Account;
import com.bytebharat.banking.model.BankingModels.AccountStatement;
import com.bytebharat.banking.model.BankingModels.BankCard;
import com.bytebharat.banking.model.BankingModels.DashboardResponse;
import com.bytebharat.banking.model.BankingModels.TransferRequest;
import com.bytebharat.banking.model.BankingModels.TransferResponse;
import com.bytebharat.banking.model.ProductModels.CasaRequest;
import com.bytebharat.banking.payment.port.out.AccountLedgerPort;
import com.bytebharat.banking.port.out.CoreBankingPort;
import com.bytebharat.banking.port.out.CoreBankingProvider;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/** Selects one configured provider once at startup and exposes the application's stable ports. */
@Component
@Primary
public class CoreBankingAdapterFactory implements CoreBankingPort, AccountLedgerPort {
    private final CoreBankingProvider provider;

    public CoreBankingAdapterFactory(List<CoreBankingProvider> providers,
            @Value("${core.banking.type:database}") String configuredType) {
        String selectedType = configuredType.trim().toLowerCase(Locale.ROOT);
        List<CoreBankingProvider> matches = providers.stream()
                .filter(candidate -> selectedType.equals(candidate.type().toLowerCase(Locale.ROOT)))
                .toList();
        if (matches.size() != 1) {
            throw new IllegalStateException("CORE_BANKING_TYPE='" + configuredType
                    + "' must match exactly one available CoreBankingProvider; found " + matches.size() + ".");
        }
        this.provider = matches.get(0);
    }

    @Override public DashboardResponse dashboard(String userId) { return provider.dashboard(userId); }
    @Override public Account openAccount(String userId, CasaRequest request) { return provider.openAccount(userId, request); }
    @Override public Account updateAccount(String userId, String accountId, String name) { return provider.updateAccount(userId, accountId, name); }
    @Override public Account accountDetails(String userId, String accountId) { return provider.accountDetails(userId, accountId); }
    @Override public AccountStatement accountStatement(String userId, String accountId) { return provider.accountStatement(userId, accountId); }
    @Override public TransferResponse transfer(String userId, TransferRequest request) { return provider.transfer(userId, request); }
    @Override public BankCard setCardFrozen(String userId, String cardId, boolean frozen) { return provider.setCardFrozen(userId, cardId, frozen); }
    @Override public TransferResponse transferOwnAccounts(String userId, TransferRequest request) { return provider.transferOwnAccounts(userId, request); }
    @Override public void debitForPayment(String userId, String sourceAccountId, BigDecimal amount, BigDecimal fee, String category, String memo) {
        provider.debitForPayment(userId, sourceAccountId, amount, fee, category, memo);
    }
    @Override public void reserveForDeposit(String userId, String sourceAccountId, BigDecimal principal) {
        provider.reserveForDeposit(userId, sourceAccountId, principal);
    }
}
