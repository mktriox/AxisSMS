package com.mktriox.axissms.transfer.service;

import com.mktriox.axissms.sales.dto.PaymentDTO;
import com.mktriox.axissms.sales.entity.CardTransaction;
import com.mktriox.axissms.sales.entity.Payment;
import com.mktriox.axissms.sales.entity.Sale;
import com.mktriox.axissms.sales.enums.CardType;
import com.mktriox.axissms.sales.enums.PaymentMethod;
import com.mktriox.axissms.sales.enums.PaymentStatus;
import com.mktriox.axissms.transfer.exception.PaymentProcessingException;
import com.mktriox.axissms.transfer.repository.CardTransactionRepository;
import com.mktriox.axissms.transfer.repository.PaymentRepository;
import com.mktriox.axissms.transfer.repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final SaleRepository saleRepository;
    private final CardTransactionRepository cardTransactionRepository;

    @Transactional
    public PaymentDTO processPayment(Long saleId, PaymentDTO paymentDTO) {
        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada"));

        if (sale.getStatus() != PaymentStatus.PENDING) {
            throw new PaymentProcessingException("La venta ya fue procesada o cancelada");
        }

        Payment payment = Payment.builder()
                .sale(sale)
                .amount(sale.getTotalAmount())
                .processed(false)
                .build();

        // Comparación con el ENUM correcto
        if (sale.getPaymentMethod() == PaymentMethod.CARD) {
            CardType detectedType = detectCardType(paymentDTO.getCardNumber());

            boolean approved = simulateCardProcessing(paymentDTO, detectedType);

            if (!approved) {
                sale.setStatus(PaymentStatus.REJECTED);
                saleRepository.save(sale);
                throw new PaymentProcessingException("Pago rechazado por el banco");
            }

            CardTransaction transaction = CardTransaction.builder()
                    .payment(payment)
                    .cardNumberMasked(maskCardNumber(paymentDTO.getCardNumber()))
                    .cardType(detectedType)
                    .cardHolderName(paymentDTO.getCardHolderName())
                    .bankName(paymentDTO.getBankName())
                    .transactionId(UUID.randomUUID().toString())
                    .responseCode("00")
                    .responseMessage("APROBADO")
                    .build();

            payment.setCardTransaction(transaction);
            payment.setProcessed(true);
            payment.setProcessedAt(LocalDateTime.now());
            payment.setAuthorizationCode(generateAuthCode());
        } else {
            payment.setProcessed(true);
            payment.setProcessedAt(LocalDateTime.now());
        }

        Payment saved = paymentRepository.save(payment);
        sale.setStatus(PaymentStatus.APPROVED);
        saleRepository.save(sale);

        return mapToDTO(saved);
    }

    private CardType detectCardType(String cardNumber) {
        if (cardNumber == null || cardNumber.isEmpty()) return null;
        String clean = cardNumber.replaceAll("\\D", "");
        if (clean.startsWith("4")) {
            return clean.length() == 16 ? CardType.DEBIT : CardType.CREDIT;
        }
        return CardType.CREDIT;
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) return "****";
        String clean = cardNumber.replaceAll("\\D", "");
        return "****-****-****-" + clean.substring(clean.length() - 4);
    }

    private boolean simulateCardProcessing(PaymentDTO dto, CardType type) {
        return !dto.getCardNumber().replaceAll("\\D", "").endsWith("0000");
    }

    private String generateAuthCode() {
        return String.valueOf((int)(Math.random() * 900000) + 100000);
    }

    private PaymentDTO mapToDTO(Payment p) {
        PaymentDTO dto = new PaymentDTO();
        dto.setId(p.getId());
        dto.setAmount(p.getAmount());
        dto.setProcessed(p.getProcessed());
        dto.setAuthorizationCode(p.getAuthorizationCode());
        dto.setProcessedAt(p.getProcessedAt());
        if (p.getCardTransaction() != null) {
            dto.setCardType(p.getCardTransaction().getCardType());
            dto.setCardNumberMasked(p.getCardTransaction().getCardNumberMasked());
        }
        return dto;
    }
}
