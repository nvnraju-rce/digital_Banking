package com.bytebharat.banking.persistence;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name="fixed_deposit",indexes=@Index(name="idx_fd_owner",columnList="owner_user_id"))
public class FixedDepositRecord{
 @Id @Column(length=48) private String id; @Column(name="owner_user_id",nullable=false,length=80) private String ownerUserId; @Column(name="source_account_id",nullable=false,length=48) private String sourceAccountId; @Column(nullable=false,precision=19,scale=2) private BigDecimal principal; @Column(name="annual_rate",nullable=false,precision=8,scale=4) private BigDecimal annualRate; @Column(name="tenure_months",nullable=false) private int tenureMonths; @Column(name="maturity_value",nullable=false,precision=19,scale=2) private BigDecimal maturityValue; @Column(name="maturity_date",nullable=false) private LocalDate maturityDate; @Column(nullable=false,length=24) private String status;
 protected FixedDepositRecord(){} public FixedDepositRecord(String id,String owner,String source,BigDecimal principal,BigDecimal rate,int months,BigDecimal maturity,LocalDate date,String status){this.id=id;ownerUserId=owner;sourceAccountId=source;this.principal=principal;annualRate=rate;tenureMonths=months;maturityValue=maturity;maturityDate=date;this.status=status;}
 public String getId(){return id;}public String getOwnerUserId(){return ownerUserId;}public String getSourceAccountId(){return sourceAccountId;}public BigDecimal getPrincipal(){return principal;}public BigDecimal getAnnualRate(){return annualRate;}public int getTenureMonths(){return tenureMonths;}public BigDecimal getMaturityValue(){return maturityValue;}public LocalDate getMaturityDate(){return maturityDate;}public String getStatus(){return status;}
}
