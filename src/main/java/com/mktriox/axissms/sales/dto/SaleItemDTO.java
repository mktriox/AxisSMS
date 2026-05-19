package com.mktriox.axissms.sales.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SaleItemDTO {
    private Long productId;
    private Integer quantity;
    private BigDecimal discount;
}
