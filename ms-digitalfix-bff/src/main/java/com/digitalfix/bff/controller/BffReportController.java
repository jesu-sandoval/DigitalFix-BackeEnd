package com.digitalfix.bff.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;


@RestController
@RequestMapping({"/api/report", "/report"})
public class BffReportController {
//para consultar metricas y servicios mas pedidos
    private final RestClient restClient;
    private final String reportServiceUrl;

    public BffReportController(RestClient restClient, @Value("${services.report.url}") String reportServiceUrl) {
        this.restClient = restClient;
        this.reportServiceUrl = reportServiceUrl;
    }

    @GetMapping("/kpis")
    @PreAuthorize("hasAnyRole('Admin', 'Supervisor', 'Auditor')")
    public ResponseEntity<String> obtenerKpis(@RequestParam(defaultValue = "last24h") String range) {
        return consultarGet(reportServiceUrl + "/api/report/kpis?range={range}", range);
    }

    @GetMapping("/top-services")
    @PreAuthorize("hasAnyRole('Admin', 'Supervisor', 'Auditor')")
    public ResponseEntity<String> obtenerTopServicios(@RequestParam(defaultValue = "last7d") String range) {
        return consultarGet(reportServiceUrl + "/api/report/top-services?range={range}", range);
    }

    private ResponseEntity<String> consultarGet(String url, Object... uriVariables) {
        try {
            String resultado = restClient.get()
                    .uri(url, uriVariables)
                    .retrieve()
                    .body(String.class);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(resultado);
        } catch (Exception e) {
            return ResponseEntity.status(503)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"error\":\"Servicio de reporteria no disponible temporalmente\"}");
        }
    }
}
