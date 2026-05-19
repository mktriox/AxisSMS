package com.mktriox.axissms.sales.controller;

import com.mktriox.axissms.sales.dto.PaymentDTO;
import com.mktriox.axissms.transfer.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping("/process/{saleId}")
    public ResponseEntity<PaymentDTO> processPayment(
            @PathVariable Long saleId,
            @RequestBody PaymentDTO paymentDTO) {
        return ResponseEntity.ok(paymentService.processPayment(saleId, paymentDTO));
    }
}
