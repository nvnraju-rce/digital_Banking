package com.bytebharat.banking.persistence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface BankAccountRepository extends JpaRepository<BankAccountRecord,String> {
    List<BankAccountRecord> findAllByOwnerUserIdOrderById(String ownerUserId);
    Optional<BankAccountRecord> findByIdAndOwnerUserId(String id,String ownerUserId);
    boolean existsByOwnerUserId(String ownerUserId);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select a from BankAccountRecord a where a.id=:id and a.ownerUserId=:owner") Optional<BankAccountRecord> lockOwned(@Param("id") String id,@Param("owner") String owner);
}
