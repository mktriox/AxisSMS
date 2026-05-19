package com.mktriox.axissms.transfer.service;

import com.mktriox.axissms.sales.dto.SaleDTO;
import com.mktriox.axissms.sales.dto.SaleItemDTO;
import com.mktriox.axissms.sales.entity.Product;
import com.mktriox.axissms.sales.entity.Sale;
import com.mktriox.axissms.sales.entity.SaleItem;
import com.mktriox.axissms.sales.enums.PaymentStatus;
import com.mktriox.axissms.transfer.exception.InsufficientStockException;
import com.mktriox.axissms.transfer.repository.ProductRepository;
import com.mktriox.axissms.transfer.repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;

    @Transactional
    public SaleDTO createSale(SaleDTO saleDTO) {
        Sale sale = new Sale();
        sale.setTicketNumber(generateTicketNumber());
        sale.setCashierName(saleDTO.getCashierName());
        sale.setPaymentMethod(saleDTO.getPaymentMethod());
        sale.setStatus(PaymentStatus.PENDING);

        BigDecimal total = BigDecimal.ZERO;
        List<SaleItem> items = new ArrayList<>();

        for (SaleItemDTO itemDTO : saleDTO.getItems()) {
            Product product = productRepository.findById(itemDTO.getProductId())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + itemDTO.getProductId()));

            if (product.getStockQuantity() < itemDTO.getQuantity()) {
                throw new InsufficientStockException(
                        "Stock insuficiente para " + product.getName() +
                                ". Disponible: " + product.getStockQuantity()
                );
            }

            // Descontar stock
            product.setStockQuantity(product.getStockQuantity() - itemDTO.getQuantity());
            productRepository.save(product);

            BigDecimal subtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(itemDTO.getQuantity()));

            SaleItem item = SaleItem.builder()
                    .sale(sale)          // ← asigna la venta (aún no guardada, JPA la enlaza al persistir)
                    .product(product)
                    .quantity(itemDTO.getQuantity())
                    .unitPrice(product.getPrice())
                    .subtotal(subtotal)
                    .discount(itemDTO.getDiscount() != null ? itemDTO.getDiscount() : BigDecimal.ZERO)
                    .build();

            items.add(item);
            total = total.add(subtotal);
        }

        // Asignar items a la venta ANTES de guardar
        sale.setItems(items);
        sale.setTotalAmount(total);
        sale.setTaxAmount(total.multiply(BigDecimal.valueOf(0.19))); // 19% IVA

        // Guardar la venta (cascade ALL persiste los items automáticamente)
        Sale savedSale = saleRepository.save(sale);

        // ← CORREGIDO: pasar el Sale guardado, no el BigDecimal
        return mapToDTO(savedSale);
    }

    @Transactional(readOnly = true)
    public SaleDTO getSaleByTicket(String ticketNumber) {
        Sale sale = saleRepository.findByTicketNumber(ticketNumber)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada"));
        return mapToDTO(sale);
    }

    private String generateTicketNumber() {
        return "TKT-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private SaleDTO mapToDTO(Sale sale) {
        SaleDTO dto = new SaleDTO();
        dto.setId(sale.getId());
        dto.setTicketNumber(sale.getTicketNumber());
        dto.setSaleDate(sale.getSaleDate());
        dto.setTotalAmount(sale.getTotalAmount());
        dto.setTaxAmount(sale.getTaxAmount());
        dto.setPaymentMethod(sale.getPaymentMethod());
        dto.setStatus(sale.getStatus());
        dto.setCashierName(sale.getCashierName());
        return dto;
    }

}
