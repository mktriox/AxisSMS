package com.mktriox.axissms.sales.controller;

import com.mktriox.axissms.sales.entity.PaymentMethodEntity;
import com.mktriox.axissms.transfer.service.PaymentMethodService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payment-methods")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class PaymentMethodController {

    private final PaymentMethodService paymentMethodService;

    @GetMapping
    public ResponseEntity<List<PaymentMethodEntity>> getActiveMethods() {
        return ResponseEntity.ok(paymentMethodService.getAllActiveMethods());
    }

    @GetMapping("/{code}")
    public ResponseEntity<PaymentMethodEntity> getByCode(@PathVariable String code) {
        return ResponseEntity.ok(paymentMethodService.getByCode(code));
    }

    @PostMapping
    public ResponseEntity<PaymentMethodEntity> create(@RequestBody PaymentMethodEntity method) {
        return ResponseEntity.ok(paymentMethodService.createMethod(method));
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<PaymentMethodEntity> toggleActive(@PathVariable Long id) {
        return ResponseEntity.ok(paymentMethodService.toggleActive(id));
    }
}
