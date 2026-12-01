package com.digitalfix.report.service;

import com.digitalfix.report.dto.OrdenEventoDto;
import com.digitalfix.report.model.ReportEvent;
import com.digitalfix.report.repository.ReportEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ReportConsumer {

    private final ReportEventRepository repository;

    @KafkaListener(topics = "${app.kafka.topic.workorders}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumirEvento(OrdenEventoDto evento) {
//validacion 
        if (evento == null || evento.getEventId() == null || evento.getOrdenId() == null) {
            throw new IllegalArgumentException("Evento de reporteria invalido: falta eventId u ordenId");
        }

//control de idempotencia para ignorar eventos ya registrados
        if (repository.existsByEventId(evento.getEventId())) {
            System.out.println("[REPORT-CONSUMER] Evento duplicado ignorado: " + evento.getEventId());
            return;
        }

// mapeo y guardado del evento 
        ReportEvent registro = new ReportEvent();
        registro.setEventId(evento.getEventId());
        registro.setTipoEvento(evento.getTipoEvento());
        registro.setOrdenId(evento.getOrdenId());
        registro.setEstado(evento.getEstado());
        registro.setDescripcion(evento.getDescripcion());
        registro.setTecnicoAsignado(evento.getTecnicoAsignado());
        registro.setTotal(evento.getTotal());
        registro.setFechaEvento(parsearFecha(evento.getFecha()));

        repository.save(registro);
        System.out.println("REPORT-CONSUMER guardado orden #" + registro.getOrdenId()+ "- estado: " + registro.getEstado());
    }

    private LocalDateTime parsearFecha(String fechaTexto) {
        if (fechaTexto == null || fechaTexto.isBlank()) {
            return LocalDateTime.now();
        }
        try {
            return LocalDateTime.parse(fechaTexto);
        } catch (Exception e) {
            return LocalDateTime.now();
        }
    }
}
