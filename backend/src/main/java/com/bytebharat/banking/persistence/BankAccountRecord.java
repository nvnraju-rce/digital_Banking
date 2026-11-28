package com.bytebharat.banking.persistence;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "bank_account", indexes = @Index(name = "idx_account_owner", columnList = "owner_user_id"))
public class BankAccountRecord {
    @Id @Column(length = 48) private String id;
    @Column(name = "owner_user_id", nullable = false, length = 80) private String ownerUserId;
    @Column(nullable = false, length = 120) private String name;
    @Column(nullable = false, length = 24) private String type;
    @Column(name = "masked_number", nullable = false, length = 24) private String maskedNumber;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal balance;
    @Column(nullable = false, length = 3) private String currency;
    @Column(nullable = false, length = 20) private String status;
    @Version private long version;
    protected BankAccountRecord() {}
    public BankAccountRecord(String id, String ownerUserId, String name, String type, String maskedNumber, BigDecimal balance, String currency, String status) { this.id=id;this.ownerUserId=ownerUserId;this.name=name;this.type=type;this.maskedNumber=maskedNumber;this.balance=balance;this.currency=currency;this.status=status; }
    public String getId(){return id;} public String getOwnerUserId(){return ownerUserId;} public String getName(){return name;} public String getType(){return type;} public String getMaskedNumber(){return maskedNumber;} public BigDecimal getBalance(){return balance;} public String getCurrency(){return currency;} public String getStatus(){return status;}
    public void setBalance(BigDecimal balance){this.balance=balance;} public void setName(String name){this.name=name;}
}
