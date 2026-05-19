package com.mktriox.axissms.transfer.service;

import com.mktriox.axissms.sales.entity.Product;
import com.mktriox.axissms.transfer.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BarcodeService {
    private final ProductRepository productRepository;

    public Product scanBarcode(String barcode) {
        return productRepository.findByBarcode(barcode)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con código: " + barcode));
    }

    public boolean validateBarcode(String barcode) {
        if (barcode == null || barcode.isEmpty()) return false;
        // EAN-13: 13 dígitos numéricos
        // UPC-A: 12 dígitos numéricos
        // Code128: alfanumérico, longitud variable
        return barcode.matches("^\\d{12,13}$") || barcode.matches("^[A-Za-z0-9]{6,20}$");
    }
}
