package com.uqu.eventportal.controller;

import com.uqu.eventportal.dto.ReportResponse;
import com.uqu.eventportal.service.ReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;

/** Owner: Mashael — coordinator only. */
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/{workshopId}")
    public ReportResponse summary(@PathVariable Long workshopId) {
        return reportService.summary(workshopId);
    }

    @GetMapping("/{workshopId}/csv")
    public ResponseEntity<String> csv(@PathVariable Long workshopId) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=attendance-" + workshopId + ".csv")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body("\uFEFF" + reportService.attendanceCsv(workshopId));
    }
}
