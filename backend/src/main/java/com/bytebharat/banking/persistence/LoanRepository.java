package com.bytebharat.banking.persistence;
import org.springframework.data.jpa.repository.JpaRepository;import java.util.*;
public interface LoanRepository extends JpaRepository<LoanRecord,String>{List<LoanRecord> findAllByOwnerUserIdOrderByAppliedOnDesc(String owner);Optional<LoanRecord> findByOwnerUserIdAndId(String owner,String id);}
