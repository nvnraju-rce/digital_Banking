package com.northstar.banking.api;
import com.northstar.banking.payment.application.PaymentService;
import com.northstar.banking.payment.domain.PaymentModels.PaymentReceipt;
import com.northstar.banking.payment.domain.PaymentModels.PaymentRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
@RestController @RequestMapping("/api/modules/payments")
public class PaymentController {
 private final PaymentService payments;
 public PaymentController(PaymentService payments){this.payments=payments;}
 @PostMapping public PaymentReceipt makePayment(@AuthenticationPrincipal Jwt jwt,@RequestBody PaymentRequest request){return payments.makePayment(jwt.getSubject(),request);}
}
