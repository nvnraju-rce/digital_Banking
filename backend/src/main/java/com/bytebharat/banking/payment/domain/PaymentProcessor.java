package com.bytebharat.banking.payment.domain;
import com.bytebharat.banking.payment.domain.PaymentModels.PaymentReceipt;
import com.bytebharat.banking.payment.domain.PaymentModels.PaymentRequest;
import java.math.BigDecimal;
public interface PaymentProcessor {
 PaymentType type();
 PaymentReceipt process(String userId,PaymentRequest request,BigDecimal amount,String reference);
}
