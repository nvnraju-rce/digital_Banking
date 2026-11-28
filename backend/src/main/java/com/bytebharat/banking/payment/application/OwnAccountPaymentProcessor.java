package com.bytebharat.banking.payment.application;
import com.bytebharat.banking.model.BankingModels.TransferRequest;
import com.bytebharat.banking.model.BankingModels.TransferResponse;
import com.bytebharat.banking.payment.domain.PaymentProcessor;
import com.bytebharat.banking.payment.domain.PaymentType;
import com.bytebharat.banking.payment.domain.PaymentModels.PaymentReceipt;
import com.bytebharat.banking.payment.domain.PaymentModels.PaymentRequest;
import com.bytebharat.banking.payment.port.out.AccountLedgerPort;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
@Component
public class OwnAccountPaymentProcessor implements PaymentProcessor {
 private final AccountLedgerPort ledger;
 public OwnAccountPaymentProcessor(AccountLedgerPort ledger){this.ledger=ledger;}
 @Override public PaymentType type(){return PaymentType.OWN;}
 @Override public PaymentReceipt process(String userId,PaymentRequest request,BigDecimal amount,String reference){TransferResponse result=ledger.transferOwnAccounts(userId,new TransferRequest(request.sourceAccountId(),request.destinationAccountId(),amount,request.purpose()));return new PaymentReceipt(reference,type().name(),"COMPLETED",amount,"INR",result.message());}
}
