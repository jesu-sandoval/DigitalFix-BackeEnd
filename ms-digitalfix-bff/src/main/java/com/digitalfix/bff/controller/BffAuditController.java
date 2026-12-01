package com.digitalfix.bff.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;


@RestController
@RequestMapping({"/api/audit", "/audit"})
public class BffAuditController {
//eventos de auditoria segun rol
    private final RestClient restClient;
    private final String auditServiceUrl;

    public BffAuditController(RestClient restClient, @Value("${services.audit.url}") String auditServiceUrl) {
        this.restClient = restClient;
        this.auditServiceUrl = auditServiceUrl;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('Admin', 'Auditor')")
    public ResponseEntity<String> listarTodos() {
        return consultarGet(auditServiceUrl + "/api/audit");
    }

    @GetMapping("/order/{ordenId}")
    @PreAuthorize("hasAnyRole('Admin', 'Auditor')")
    public ResponseEntity<String> listarPorOrden(@PathVariable Long ordenId) {
        return consultarGet(auditServiceUrl + "/api/audit/order/" + ordenId);
    }

    @GetMapping("/actor")
    @PreAuthorize("hasAnyRole('Admin', 'Auditor')")
    public ResponseEntity<String> listarPorActor(@RequestParam String email) {
        return consultarGet(auditServiceUrl + "/api/audit/actor?email={email}", email);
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
                    .body("{\"error\":\"Servicio de auditoria no disponible temporalmente\"}");
        }
    }
}
