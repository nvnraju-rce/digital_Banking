package com.bytebharat.banking.payment.port.out;
import com.bytebharat.banking.model.BankingModels.TransferRequest;
import com.bytebharat.banking.model.BankingModels.TransferResponse;
import java.math.BigDecimal;
public interface AccountLedgerPort {
 TransferResponse transferOwnAccounts(String userId,TransferRequest request);
 void debitForPayment(String userId,String sourceAccountId,BigDecimal paymentAmount,BigDecimal fee,String category,String memo);
 void reserveForDeposit(String userId,String sourceAccountId,BigDecimal principal);
}
