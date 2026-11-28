package com.bytebharat.banking.persistence;
import jakarta.persistence.*;import java.math.BigDecimal;import java.time.LocalDate;
@Entity @Table(name="loan_application",indexes=@Index(name="idx_loan_owner",columnList="owner_user_id"))
public class LoanRecord{
 @Id @Column(length=48) private String id;@Column(name="owner_user_id",nullable=false,length=80) private String ownerUserId;@Column(nullable=false,precision=19,scale=2) private BigDecimal amount;@Column(name="tenure_months",nullable=false) private int tenureMonths;@Column(nullable=false,length=180) private String purpose;@Column(name="monthly_payment",nullable=false,precision=19,scale=2) private BigDecimal indicativeMonthlyPayment;@Column(nullable=false,length=24) private String status;@Column(name="applied_on",nullable=false) private LocalDate appliedOn;
 protected LoanRecord(){}public LoanRecord(String id,String owner,BigDecimal amount,int months,String purpose,BigDecimal payment,String status,LocalDate date){this.id=id;ownerUserId=owner;this.amount=amount;tenureMonths=months;this.purpose=purpose;indicativeMonthlyPayment=payment;this.status=status;appliedOn=date;}
 public String getId(){return id;}public String getOwnerUserId(){return ownerUserId;}public BigDecimal getAmount(){return amount;}public int getTenureMonths(){return tenureMonths;}public String getPurpose(){return purpose;}public BigDecimal getIndicativeMonthlyPayment(){return indicativeMonthlyPayment;}public String getStatus(){return status;}public LocalDate getAppliedOn(){return appliedOn;}
}
