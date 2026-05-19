package com.mktriox.axissms.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportDTO {
    private LocalDate reportDate;
    private BigDecimal totalRevenue;
    private Long totalSalesCount;
    private BigDecimal creditCardTotal;
    private BigDecimal debitCardTotal;
    private BigDecimal cashTotal;
}
