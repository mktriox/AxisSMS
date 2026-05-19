package com.mktriox.axissms.sales.controller;


import com.mktriox.axissms.sales.dto.SaleDTO;
import com.mktriox.axissms.transfer.service.SaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class SalesController {
    private final SaleService saleService;

    @PostMapping
    public ResponseEntity<SaleDTO> createSale(@RequestBody SaleDTO dto) {
        return ResponseEntity.ok(saleService.createSale(dto));
    }

    @GetMapping("/ticket/{ticketNumber}")
    public ResponseEntity<SaleDTO> getByTicket(@PathVariable String ticketNumber) {
        return ResponseEntity.ok(saleService.getSaleByTicket(ticketNumber));
    }
}
