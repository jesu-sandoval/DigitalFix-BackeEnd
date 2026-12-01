package com.digitalfix.audit.service;

import com.digitalfix.audit.dto.OrdenEventoDto;
import com.digitalfix.audit.model.AuditEvent;
import com.digitalfix.audit.repository.AuditEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditConsumer {

    private final AuditEventRepository repository;

    @KafkaListener(topics = "${app.kafka.topic.audit}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumirEvento(
            OrdenEventoDto evento,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topico,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int particion,
            @Header(KafkaHeaders.OFFSET) long offset) {

        //validacion para enviar eventos invalidos al topico dlt
        if (evento == null || evento.getEventId() == null || evento.getOrdenId() == null) {
            throw new IllegalArgumentException("Evento de auditoria invalido: falta eventId u ordenId");
        }

//ignorar eventos ya registrados
        if (repository.existsByEventId(evento.getEventId())) {
            System.out.println("AUDIT-CONSUMER evento duplicado q se ignora: " + evento.getEventId());
            return;
        }

    //guarrdar del evento en base de datos
        AuditEvent registro = new AuditEvent();
        registro.setEventId(evento.getEventId());
        registro.setTipoEvento(evento.getTipoEvento());
        registro.setOrdenId(evento.getOrdenId());
        registro.setEstado(evento.getEstado());
        registro.setActorEmail(evento.getActorEmail() != null ? evento.getActorEmail() : evento.getClienteEmail());
        registro.setClienteEmail(evento.getClienteEmail());
        registro.setClienteNombre(evento.getClienteNombre());
        registro.setTecnicoAsignado(evento.getTecnicoAsignado());
        registro.setDescripcion(evento.getDescripcion());
        registro.setFechaEvento(evento.getFecha());
        registro.setTopicoOrigen(topico);
        registro.setParticion(particion);
        registro.setOffsetKafka(offset);

        repository.save(registro);




        
        System.out.println("AUDIT-CONSUMER guardado | Orden #" + registro.getOrdenId()+ " | Accion: " + registro.getTipoEvento() + " | Actor: " + registro.getActorEmail()+ " | Particion: " + particion + " | Offset: " + offset);
    }
}
