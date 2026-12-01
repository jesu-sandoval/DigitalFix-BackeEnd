package com.digitalfix.report.controller;

import com.digitalfix.report.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;



@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/kpis")
    public Map<String, Object> obtenerKpis(@RequestParam(defaultValue = "last24h") String range) {
        return reportService.calcularKpis(range);
    }

    @GetMapping("/top-services")
    public List<Map<String, Object>> obtenerTopServicios(@RequestParam(defaultValue = "last7d") String range) {
        return reportService.calcularTopServicios(range);
    }
}
