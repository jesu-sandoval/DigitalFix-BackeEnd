package com.digitalfix.audit.controller;

import com.digitalfix.audit.model.AuditEvent;
import com.digitalfix.audit.repository.AuditEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditoriaController {
//rutas de consulta de solo lectura para el historial de auditoria
    private final AuditEventRepository repository;

    @GetMapping
    public List<AuditEvent> listarTodos() {
        return repository.findAllByOrderByIdDesc();
    }

    @GetMapping("/order/{ordenId}")
    public List<AuditEvent> listarPorOrden(@PathVariable Long ordenId) {
        return repository.findByOrdenIdOrderByIdDesc(ordenId);
    }

    @GetMapping("/actor")
    public List<AuditEvent> listarPorActor(@RequestParam String email) {
        return repository.findByActorEmailOrderByIdDesc(email);
    }
}
