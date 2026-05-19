package com.mktriox.axissms.sales.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductDTO {
    private Long id;
    private String barcode;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stockQuantity;
    private Integer minStockAlert;
    private Boolean active;
}
