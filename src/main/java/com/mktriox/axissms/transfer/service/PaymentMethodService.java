package com.mktriox.axissms.transfer.service;

import com.mktriox.axissms.sales.entity.PaymentMethodEntity;
import com.mktriox.axissms.transfer.repository.PaymentMethodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentMethodService {

    private final PaymentMethodRepository paymentMethodRepository;

    @Transactional(readOnly = true)
    public List<PaymentMethodEntity> getAllActiveMethods() {
        return paymentMethodRepository.findByActiveTrueOrderByDisplayOrderAsc();
    }

    @Transactional(readOnly = true)
    public PaymentMethodEntity getByCode(String code) {
        return paymentMethodRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Método de pago no encontrado: " + code));
    }

    @Transactional
    public PaymentMethodEntity createMethod(PaymentMethodEntity method) {
        if (paymentMethodRepository.existsByCode(method.getCode())) {
            throw new RuntimeException("Ya existe un método de pago con el código: " + method.getCode());
        }
        return paymentMethodRepository.save(method);
    }

    @Transactional
    public PaymentMethodEntity toggleActive(Long id) {
        PaymentMethodEntity method = paymentMethodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Método de pago no encontrado"));
        method.setActive(!method.getActive());
        return paymentMethodRepository.save(method);
    }
}
