package com.mktriox.axissms.sales.entity;

import com.mktriox.axissms.sales.enums.CardType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "card_transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    @Column(nullable = false)
    private String cardNumberMasked;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CardType cardType;

    @Column(nullable = false)
    private String cardHolderName;

    private String bankName;

    @Column(nullable = false)
    private String transactionId;

    @Column(nullable = false)
    private String responseCode;

    private String responseMessage;

    private LocalDateTime transactionDate;

    @PrePersist
    protected void onCreate(){
        transactionDate = LocalDateTime.now();
    }

}
