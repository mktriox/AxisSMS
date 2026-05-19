package com.mktriox.axissms.sales.dto;

import com.mktriox.axissms.sales.enums.PaymentMethod;
import com.mktriox.axissms.sales.enums.PaymentStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SaleDTO {
    private Long id;
    private String ticketNumber;
    private LocalDateTime saleDate;
    private BigDecimal totalAmount;
    private BigDecimal taxAmount;
    private PaymentMethod paymentMethod;
    private PaymentStatus status;
    private String cashierName;
    private List<SaleItemDTO> items;
}
