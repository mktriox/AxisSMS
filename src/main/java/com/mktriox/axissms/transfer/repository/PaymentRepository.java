package com.mktriox.axissms.transfer.repository;

import com.mktriox.axissms.sales.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findBySaleId(Long saleId);

    List<Payment> findByProcessedTrue();

    List<Payment> findByProcessedFalse();

    @Query("SELECT p FROM Payment p WHERE p.processedAt BETWEEN :start AND :end")
    List<Payment> findByProcessedAtBetween(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.processed = true AND p.processedAt BETWEEN :start AND :end")
    BigDecimal sumProcessedPaymentsInPeriod(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    @Query("SELECT p FROM Payment p JOIN FETCH p.sale WHERE p.id = :id")
    Optional<Payment> findByIdWithSale(@Param("id") Long id);

    @Query("SELECT p FROM Payment p LEFT JOIN FETCH p.cardTransaction WHERE p.sale.id = :saleId")
    Optional<Payment> findBySaleIdWithCardTransaction(@Param("saleId") Long saleId);

    boolean existsBySaleId(Long saleId);

}
