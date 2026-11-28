package com.bytebharat.banking.persistence;

import com.bytebharat.banking.auth.DigitalUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.*;

/** Moves the existing sample workspace into database tables once; runtime reads and writes use those tables. */
@Component
@Order(2)
public class DemoBankingDataInitializer implements ApplicationRunner {
 private final DigitalUserRepository users;private final BankAccountRepository accounts;private final BankTransactionRepository transactions;private final BankCardRepository cards;private final FixedDepositRepository deposits;private final LoanRepository loans;private final boolean enabled;
 public DemoBankingDataInitializer(DigitalUserRepository users,BankAccountRepository accounts,BankTransactionRepository transactions,BankCardRepository cards,FixedDepositRepository deposits,LoanRepository loans,@Value("${app.demo-data.enabled:false}") boolean enabled){this.users=users;this.accounts=accounts;this.transactions=transactions;this.cards=cards;this.deposits=deposits;this.loans=loans;this.enabled=enabled;}
 @Override @Transactional public void run(ApplicationArguments args){if(!enabled)return;String owner=users.findByUserIdIgnoreCase("customer").map(u->u.getUserId()).orElse(null);if(owner==null||accounts.existsByOwnerUserId(owner))return;
  accounts.save(new BankAccountRecord("ACC-2048",owner,"Everyday account","Savings","•••• 2048",new BigDecimal("84205.55"),"INR","ACTIVE"));accounts.save(new BankAccountRecord("ACC-8831",owner,"Growth savings","Savings","•••• 8831",new BigDecimal("76802.20"),"INR","ACTIVE"));accounts.save(new BankAccountRecord("ACC-4620",owner,"Rainy day reserve","Savings","•••• 4620",new BigDecimal("6500.00"),"INR","ACTIVE"));
  OffsetDateTime now=OffsetDateTime.now(ZoneId.of("Asia/Kolkata"));tx(owner,"ACC-2048","Blue Bottle Coffee","Food & drink","-680.00",now.minusHours(2),"Card ending 7104");tx(owner,"ACC-2048","Transfer from Maya","Transfer","12500.00",now.minusDays(1),"Received");tx(owner,"ACC-2048","Metro Transit","Transport","-125.00",now.minusDays(3),"Card ending 7104");tx(owner,"ACC-2048","ByteBharat Utilities","Home & bills","-8420.00",now.minusDays(4),"Monthly bill");tx(owner,"ACC-8831","Monthly savings","Savings","15000.00",now.minusDays(6),"Automatic deposit");tx(owner,"ACC-2048","Campus Bookstore","Shopping","-3875.00",now.minusDays(8),"Card ending 7104");tx(owner,"ACC-8831","Fixed deposit opened","Deposit","-50000.00",now.minusDays(9),"Deposit funding");tx(owner,"ACC-4620","Fixed deposit opened","Deposit","-25000.00",now.minusDays(10),"Deposit funding");
  cards.save(new BankCardRecord("CARD-7104",owner,"ByteBharat Everyday","•••• 7104","VISA","09/29",false,new BigDecimal("100000.00")));
  LocalDate today=LocalDate.now(ZoneId.of("Asia/Kolkata"));fd(owner,"FD-1001","ACC-8831","50000",12,today);fd(owner,"FD-1002","ACC-4620","25000",24,today);loan(owner,"LN-2001","500000",36,"Home improvement",today);loan(owner,"LN-2002","150000",24,"Education",today);
 }
 private void tx(String owner,String account,String counterparty,String category,String amount,OffsetDateTime at,String note){transactions.save(new BankTransactionRecord("TX-"+java.util.UUID.randomUUID().toString().replace("-","").substring(0,20).toUpperCase(),owner,account,counterparty,category,new BigDecimal(amount),at,"POSTED",note));}
 private void fd(String owner,String id,String account,String amount,int months,LocalDate opened){BigDecimal principal=new BigDecimal(amount),rate=new BigDecimal("6.75");BigDecimal maturity=principal.multiply(BigDecimal.ONE.add(rate.divide(new BigDecimal("1200"),8,java.math.RoundingMode.HALF_UP)).pow(months)).setScale(2,java.math.RoundingMode.HALF_UP);deposits.save(new FixedDepositRecord(id,owner,account,principal,rate,months,maturity,opened.plusMonths(months),"ACTIVE"));}
 private void loan(String owner,String id,String amount,int months,String purpose,LocalDate applied){BigDecimal principal=new BigDecimal(amount),monthlyRate=new BigDecimal("12.00").divide(new BigDecimal("1200"),10,java.math.RoundingMode.HALF_UP);double power=Math.pow(1+monthlyRate.doubleValue(),months);BigDecimal payment=principal.multiply(monthlyRate).multiply(BigDecimal.valueOf(power)).divide(BigDecimal.valueOf(power-1),2,java.math.RoundingMode.HALF_UP);loans.save(new LoanRecord(id,owner,principal,months,purpose,payment,"UNDER_REVIEW",applied));}
}
