package com.mktriox.axissms.transfer.repository;

import com.mktriox.axissms.sales.entity.CardTransaction;
import com.mktriox.axissms.sales.enums.CardType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface CardTransactionRepository extends JpaRepository<CardTransaction, Long> {

    @Query("SELECT COALESCE(SUM(ct.payment.amount), 0) FROM CardTransaction ct " +
            "WHERE ct.cardType = :type AND ct.transactionDate BETWEEN :start AND :end")
    BigDecimal sumByCardTypeAndDate(
            @Param("type") CardType type,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);
}
