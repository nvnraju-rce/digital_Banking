package com.bytebharat.banking.persistence;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
@Entity
@Table(name="bank_transaction",indexes={@Index(name="idx_tx_owner_time",columnList="owner_user_id,occurred_at"),@Index(name="idx_tx_account",columnList="account_id")})
public class BankTransactionRecord {
 @Id @Column(length=48) private String id;
 @Column(name="owner_user_id",nullable=false,length=80) private String ownerUserId;
 @Column(name="account_id",nullable=false,length=48) private String accountId;
 @Column(nullable=false,length=140) private String counterparty;
 @Column(nullable=false,length=60) private String category;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal amount;
 @Column(name="occurred_at",nullable=false) private OffsetDateTime occurredAt;
 @Column(nullable=false,length=24) private String status;
 @Column(length=160) private String note;
 protected BankTransactionRecord(){}
 public BankTransactionRecord(String id,String ownerUserId,String accountId,String counterparty,String category,BigDecimal amount,OffsetDateTime occurredAt,String status,String note){this.id=id;this.ownerUserId=ownerUserId;this.accountId=accountId;this.counterparty=counterparty;this.category=category;this.amount=amount;this.occurredAt=occurredAt;this.status=status;this.note=note;}
 public String getId(){return id;} public String getOwnerUserId(){return ownerUserId;} public String getAccountId(){return accountId;} public String getCounterparty(){return counterparty;} public String getCategory(){return category;} public BigDecimal getAmount(){return amount;} public OffsetDateTime getOccurredAt(){return occurredAt;} public String getStatus(){return status;} public String getNote(){return note;}
}
