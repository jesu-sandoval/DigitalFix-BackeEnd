package com.digitalfix.workorders.service;

import com.digitalfix.workorders.dto.OrdenEventoDto;
import com.digitalfix.workorders.model.WorkOrder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class OrderKafkaProducer {

    private final KafkaTemplate<String, OrdenEventoDto> kafkaTemplate;

 //nombres de topicos 
    @Value("${app.kafka.topic.workorders}")
    private String workordersTopic;

    @Value("${app.kafka.topic.audit}")
    private String auditTopic;

    public OrderKafkaProducer(KafkaTemplate<String, OrdenEventoDto> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

//publica el evento en los topicos usando el id de la orden 
    public void publicarEventoOrden(WorkOrder orden, String tipoEvento) {
        OrdenEventoDto evento = new OrdenEventoDto();
        evento.setEventId(UUID.randomUUID().toString());
        evento.setTipoEvento(tipoEvento);
        evento.setOrdenId(orden.getId());
        evento.setEstado(orden.getEstado() != null ? orden.getEstado().name() : null);
        evento.setClienteEmail(orden.getClienteEmail());
        evento.setClienteNombre(orden.getClienteNombre());

        String actor = orden.getClienteEmail();
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            String headerActor = attrs.getRequest().getHeader("X-Actor");
            if (headerActor != null && !headerActor.isBlank()) {
                actor = headerActor;
            }
        }
        evento.setActorEmail(actor != null ? actor : "sistema");

        evento.setTecnicoAsignado(orden.getTecnicoAsignado());
        evento.setDescripcion(orden.getDescripcion());
        evento.setTotal(orden.getTotal() != null ? orden.getTotal().doubleValue() : null);
        evento.setFecha(LocalDateTime.now().toString());

        String key = String.valueOf(orden.getId());

        kafkaTemplate.send(workordersTopic, key, evento);
        kafkaTemplate.send(auditTopic, key, evento);



    }
}
