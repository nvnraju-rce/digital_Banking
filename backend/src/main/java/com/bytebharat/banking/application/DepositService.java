package com.bytebharat.banking.application;

import com.bytebharat.banking.model.ProductModels.DepositRequest;
import com.bytebharat.banking.model.ProductModels.DepositStatement;
import com.bytebharat.banking.model.ProductModels.DepositStatementLine;
import com.bytebharat.banking.model.ProductModels.FixedDeposit;
import com.bytebharat.banking.payment.port.out.AccountLedgerPort;
import com.bytebharat.banking.port.out.ProductDataPort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DepositService {
    private static final BigDecimal ANNUAL_RATE = new BigDecimal("6.75");
    private final ProductDataPort products;
    private final AccountLedgerPort ledger;

    public DepositService(ProductDataPort products, AccountLedgerPort ledger) {
        this.products = products;
        this.ledger = ledger;
    }

    public List<FixedDeposit> deposits(String userId) { return products.deposits(userId); }

    public FixedDeposit details(String userId, String depositId) { return findDeposit(userId, depositId); }

    public DepositStatement statement(String userId, String depositId) {
        FixedDeposit deposit = findDeposit(userId, depositId);
        LocalDate openedOn = deposit.maturityDate().minusMonths(deposit.tenureMonths());
        return new DepositStatement(deposit, List.of(
                new DepositStatementLine(openedOn, "Principal placed", deposit.principal().negate(), deposit.principal()),
                new DepositStatementLine(deposit.maturityDate(), "Projected maturity value", deposit.maturityValue(), deposit.maturityValue())
        ));
    }

    @Transactional public synchronized FixedDeposit open(String userId, DepositRequest request) {
        if (request == null || request.sourceAccountId() == null || request.principal() == null
                || request.principal().signum() <= 0 || request.tenureMonths() < 1 || request.tenureMonths() > 120) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Provide an account, positive principal and tenure from 1 to 120 months.");
        }
        ledger.reserveForDeposit(userId,request.sourceAccountId(), request.principal());
        FixedDeposit deposit = createDeposit("FD-" + UUID.randomUUID().toString().substring(0,12).toUpperCase(), request.sourceAccountId(),
                request.principal(), request.tenureMonths(), LocalDate.now());
        products.saveDeposit(userId, deposit);
        return deposit;
    }

    private FixedDeposit findDeposit(String userId, String depositId) {
        return products.findDeposit(userId, depositId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fixed deposit was not found."));
    }

    private FixedDeposit createDeposit(String id, String accountId, BigDecimal principal, int months, LocalDate openedOn) {
        BigDecimal maturity = principal.multiply(BigDecimal.ONE.add(
                        ANNUAL_RATE.divide(new BigDecimal("1200"), 8, RoundingMode.HALF_UP)).pow(months))
                .setScale(2, RoundingMode.HALF_UP);
        return new FixedDeposit(id, accountId, principal.setScale(2, RoundingMode.HALF_UP), ANNUAL_RATE,
                months, maturity, openedOn.plusMonths(months), "ACTIVE");
    }
}
