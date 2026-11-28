package com.bytebharat.banking.persistence;
import org.springframework.data.jpa.repository.JpaRepository;import java.util.*;
public interface FixedDepositRepository extends JpaRepository<FixedDepositRecord,String>{List<FixedDepositRecord> findAllByOwnerUserIdOrderByMaturityDateAsc(String owner);Optional<FixedDepositRecord> findByOwnerUserIdAndId(String owner,String id);}
