package com.bytebharat.banking.persistence;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface BankCardRepository extends JpaRepository<BankCardRecord,String>{List<BankCardRecord> findAllByOwnerUserIdOrderById(String ownerUserId);Optional<BankCardRecord> findByIdAndOwnerUserId(String id,String ownerUserId);}
