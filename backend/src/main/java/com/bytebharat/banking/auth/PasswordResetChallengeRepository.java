package com.bytebharat.banking.auth;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PasswordResetChallengeRepository extends JpaRepository<PasswordResetChallengeRecord, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from PasswordResetChallengeRecord c where c.userId = :userId")
    Optional<PasswordResetChallengeRecord> findForUpdate(@Param("userId") String userId);
}
