package com.mktriox.axissms.sales.controller;

import com.mktriox.axissms.sales.dto.ReportDTO;
import com.mktriox.axissms.transfer.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ReportController {
    private final ReportService reportService;

    @GetMapping("/daily")
    public ResponseEntity<ReportDTO> getDailyReport(@RequestParam String date) {
        LocalDate localDate = LocalDate.parse(date);   // yyyy-MM-dd
        return ResponseEntity.ok(reportService.generateDailyReport(localDate));
    }
}
