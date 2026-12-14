package com.Bank.tujbank.repository;

import com.Bank.tujbank.model.LedgerEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {

    @Query("SELECT e FROM LedgerEntry e JOIN FETCH e.transaction t " +
            "WHERE e.account.id = :accountId " +
            "AND (:dataInicio IS NULL OR t.createdAt >= :dataInicio) " +
            "AND (:dataFim IS NULL OR t.createdAt <= :dataFim) " +
            "ORDER BY t.createdAt DESC, e.id DESC")
    Page<LedgerEntry> findByAccountIdAndPeriod(
            @Param("accountId") Long accountId,
            @Param("dataInicio") Instant dataInicio,
            @Param("dataFim") Instant dataFim,
            Pageable pageable);
}