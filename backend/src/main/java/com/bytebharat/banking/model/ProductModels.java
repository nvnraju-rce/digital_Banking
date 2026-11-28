package com.bytebharat.banking.model;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
public final class ProductModels {
 private ProductModels() {}
 public record CasaRequest(String name,String type,BigDecimal openingBalance) {}
 public record CasaUpdateRequest(String name) {}
 public record DepositRequest(String sourceAccountId,BigDecimal principal,int tenureMonths) {}
 public record FixedDeposit(String id,String sourceAccountId,BigDecimal principal,BigDecimal annualRate,int tenureMonths,BigDecimal maturityValue,LocalDate maturityDate,String status) {}
 public record DepositStatement(FixedDeposit deposit,List<DepositStatementLine> entries) {}
 public record DepositStatementLine(LocalDate date,String description,BigDecimal amount,BigDecimal balance) {}
 public record LoanRequest(BigDecimal amount,int tenureMonths,String purpose) {}
 public record Loan(String id,BigDecimal amount,int tenureMonths,String purpose,BigDecimal indicativeMonthlyPayment,String status,LocalDate appliedOn) {}
 public record LoanStatement(Loan loan,BigDecimal annualRate,List<LoanInstallment> installments) {}
 public record LoanInstallment(int installmentNumber,LocalDate dueDate,BigDecimal payment,BigDecimal principal,BigDecimal interest,BigDecimal remainingPrincipal) {}
 public record ProfileUpdate(String name,String mobileNo,String emailId) {}
}
