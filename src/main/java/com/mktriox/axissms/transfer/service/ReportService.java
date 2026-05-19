package com.mktriox.axissms.transfer.service;

import com.mktriox.axissms.sales.dto.ReportDTO;
import com.mktriox.axissms.sales.enums.CardType;
import com.mktriox.axissms.transfer.repository.CardTransactionRepository;
import com.mktriox.axissms.transfer.repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final SaleRepository saleRepository;
    private final CardTransactionRepository cardTransactionRepository;

    public ReportDTO generateDailyReport(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(LocalTime.MAX);

        // Asegurar que nunca sean null con COALESCE en las queries o aquí
        BigDecimal totalRevenue = saleRepository.calculateTotalRevenue(start, end);
        Long totalSales = saleRepository.countSalesInPeriod(start, end);
        BigDecimal creditTotal = cardTransactionRepository.sumByCardTypeAndDate(CardType.CREDIT, start, end);
        BigDecimal debitTotal = cardTransactionRepository.sumByCardTypeAndDate(CardType.DEBIT, start, end);

        // Normalizar valores null a cero
        totalRevenue = totalRevenue != null ? totalRevenue : BigDecimal.ZERO;
        creditTotal = creditTotal != null ? creditTotal : BigDecimal.ZERO;
        debitTotal = debitTotal != null ? debitTotal : BigDecimal.ZERO;

        // Ahora totalRevenue nunca es null, no hay NullPointerException
        BigDecimal cashTotal = totalRevenue.subtract(creditTotal.add(debitTotal));

        return ReportDTO.builder()
                .reportDate(date)
                .totalRevenue(totalRevenue)
                .totalSalesCount(totalSales != null ? totalSales : 0L)
                .creditCardTotal(creditTotal)
                .debitCardTotal(debitTotal)
                .cashTotal(cashTotal)
                .build();
    }
}
