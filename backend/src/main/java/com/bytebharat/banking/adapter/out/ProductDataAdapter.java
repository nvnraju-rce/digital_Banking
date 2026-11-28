package com.bytebharat.banking.adapter.out;

import com.bytebharat.banking.model.ProductModels.FixedDeposit;
import com.bytebharat.banking.model.ProductModels.Loan;
import com.bytebharat.banking.port.out.ProductDataPort;
import org.springframework.stereotype.Component;

import com.bytebharat.banking.persistence.FixedDepositRecord;
import com.bytebharat.banking.persistence.FixedDepositRepository;
import com.bytebharat.banking.persistence.LoanRecord;
import com.bytebharat.banking.persistence.LoanRepository;
import java.util.List;
import java.util.Optional;

@Component
public class ProductDataAdapter implements ProductDataPort {
    private final FixedDepositRepository deposits;
    private final LoanRepository loans;
    public ProductDataAdapter(FixedDepositRepository deposits,LoanRepository loans){this.deposits=deposits;this.loans=loans;}

    @Override
    public List<FixedDeposit> deposits(String userId) {
        return deposits.findAllByOwnerUserIdOrderByMaturityDateAsc(userId).stream().map(ProductDataAdapter::deposit).toList();
    }

    @Override
    public Optional<FixedDeposit> findDeposit(String userId, String depositId) {
        return deposits.findByOwnerUserIdAndId(userId,depositId).map(ProductDataAdapter::deposit);
    }

    @Override
    public void saveDeposit(String userId, FixedDeposit deposit) {
        deposits.save(new FixedDepositRecord(deposit.id(),userId,deposit.sourceAccountId(),deposit.principal(),deposit.annualRate(),deposit.tenureMonths(),deposit.maturityValue(),deposit.maturityDate(),deposit.status()));
    }

    @Override
    public List<Loan> loans(String userId) {
        return loans.findAllByOwnerUserIdOrderByAppliedOnDesc(userId).stream().map(ProductDataAdapter::loan).toList();
    }

    @Override
    public Optional<Loan> findLoan(String userId, String loanId) {
        return loans.findByOwnerUserIdAndId(userId,loanId).map(ProductDataAdapter::loan);
    }

    @Override
    public void saveLoan(String userId, Loan loan) {
        loans.save(new LoanRecord(loan.id(),userId,loan.amount(),loan.tenureMonths(),loan.purpose(),loan.indicativeMonthlyPayment(),loan.status(),loan.appliedOn()));
    }
    private static FixedDeposit deposit(FixedDepositRecord d){return new FixedDeposit(d.getId(),d.getSourceAccountId(),d.getPrincipal(),d.getAnnualRate(),d.getTenureMonths(),d.getMaturityValue(),d.getMaturityDate(),d.getStatus());}
    private static Loan loan(LoanRecord l){return new Loan(l.getId(),l.getAmount(),l.getTenureMonths(),l.getPurpose(),l.getIndicativeMonthlyPayment(),l.getStatus(),l.getAppliedOn());}
}
