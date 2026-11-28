package com.bytebharat.banking.persistence;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.OffsetDateTime;
import java.util.*;
public interface BankTransactionRepository extends JpaRepository<BankTransactionRecord,String> {
 List<BankTransactionRecord> findTop30ByOwnerUserIdOrderByOccurredAtDesc(String ownerUserId);
 List<BankTransactionRecord> findAllByOwnerUserIdAndAccountIdOrderByOccurredAtDesc(String ownerUserId,String accountId);
 List<BankTransactionRecord> findAllByOwnerUserIdAndOccurredAtGreaterThanEqualOrderByOccurredAtDesc(String ownerUserId,OffsetDateTime from);
 boolean existsByOwnerUserId(String ownerUserId);
}
