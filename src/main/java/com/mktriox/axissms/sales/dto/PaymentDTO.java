package com.mktriox.axissms.sales.dto;

import com.mktriox.axissms.sales.enums.CardType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PaymentDTO {
    private Long id;
    private BigDecimal amount;
    private Boolean processed;
    private String authorizationCode;
    private LocalDateTime processedAt;

    // Campos para tarjeta
    private String cardNumber;
    private String cardHolderName;
    private String bankName;
    private CardType cardType;
    private String cardNumberMasked;
}
