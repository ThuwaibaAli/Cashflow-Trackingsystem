package com.thuwaiba.cashFlow.repository;

import com.thuwaiba.cashFlow.model.TransactionEntry;
import com.thuwaiba.cashFlow.other.TransactionSummary;
import com.thuwaiba.cashFlow.other.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionEntry, Long>, JpaSpecificationExecutor<TransactionEntry> {
    List<TransactionEntry> findByTypeAndUsersId(TransactionType type, Long userId);
    List<TransactionEntry> findByUsersId(Long userId);

    @Query("""
            SELECT new com.thuwaiba.cashFlow.other.TransactionSummary(
                COALESCE(SUM(CASE WHEN e.type = com.thuwaiba.cashFlow.other.TransactionType.INCOME
                    AND e.createAt < :start THEN e.amount ELSE 0.0 END), 0.0),
                COALESCE(SUM(CASE WHEN e.type = com.thuwaiba.cashFlow.other.TransactionType.EXPENSE
                    AND e.createAt < :start THEN e.amount ELSE 0.0 END), 0.0),
                COALESCE(SUM(CASE WHEN e.type = com.thuwaiba.cashFlow.other.TransactionType.INCOME
                    AND e.createAt >= :start AND e.createAt < :end THEN e.amount ELSE 0.0 END), 0.0),
                COALESCE(SUM(CASE WHEN e.type = com.thuwaiba.cashFlow.other.TransactionType.EXPENSE
                    AND e.createAt >= :start AND e.createAt < :end THEN e.amount ELSE 0.0 END), 0.0),
                COALESCE(SUM(CASE WHEN e.createAt >= :start AND e.createAt < :end THEN 1 ELSE 0 END), 0)
            )
            FROM TransactionEntry e
            WHERE (:userId IS NULL OR e.users.id = :userId)
              AND (:name IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%')))
              AND (:id IS NULL OR e.id = :id)
            """)
    TransactionSummary getTransactionSummary(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("userId") Long userId,
            @Param("name") String name,
            @Param("id") Long id);
}
