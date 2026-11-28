package com.bytebharat.banking.persistence;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="bank_card",indexes=@Index(name="idx_card_owner",columnList="owner_user_id"))
public class BankCardRecord {
 @Id @Column(length=48) private String id;
 @Column(name="owner_user_id",nullable=false,length=80) private String ownerUserId;
 @Column(nullable=false,length=100) private String name;
 @Column(name="masked_number",nullable=false,length=24) private String maskedNumber;
 @Column(nullable=false,length=20) private String network;
 @Column(nullable=false,length=8) private String expiry;
 @Column(nullable=false) private boolean frozen;
 @Column(name="monthly_limit",nullable=false,precision=19,scale=2) private BigDecimal monthlyLimit;
 protected BankCardRecord(){}
 public BankCardRecord(String id,String ownerUserId,String name,String maskedNumber,String network,String expiry,boolean frozen,BigDecimal monthlyLimit){this.id=id;this.ownerUserId=ownerUserId;this.name=name;this.maskedNumber=maskedNumber;this.network=network;this.expiry=expiry;this.frozen=frozen;this.monthlyLimit=monthlyLimit;}
 public String getId(){return id;} public String getOwnerUserId(){return ownerUserId;} public String getName(){return name;} public String getMaskedNumber(){return maskedNumber;} public String getNetwork(){return network;} public String getExpiry(){return expiry;} public boolean isFrozen(){return frozen;} public BigDecimal getMonthlyLimit(){return monthlyLimit;} public void setFrozen(boolean frozen){this.frozen=frozen;}
}
