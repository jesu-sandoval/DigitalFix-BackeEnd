package com.digitalfix.workorders.service;

import com.digitalfix.workorders.dto.DespachoMensajeDto;
import com.digitalfix.workorders.dto.EmailMensajeDto;
import com.digitalfix.workorders.dto.ReporteMensajeDto;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class OrderNotificationPublisher {

    private final RabbitTemplate rabbitTemplate;
    @Value("${app.rabbitmq.exchanges.direct}")
    private String directExchange;
    @Value("${app.rabbitmq.routing-keys.email-direct}")
    private String emailRoutingKey;


    @Value("${app.rabbitmq.routing-keys.dispatch-direct}")
    private String dispatchRoutingKey;
    @Value("${app.rabbitmq.routing-keys.report-direct}")
    private String reportRoutingKey;



    public OrderNotificationPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    //envia aviso de correo 
    public void notificarClientePorEmail(Long ordenId, String clienteEmail, String clienteNombre, String estado, String detalle) {
        EmailMensajeDto mensajeEmail = new EmailMensajeDto();
        mensajeEmail.setEventId(UUID.randomUUID().toString());
        mensajeEmail.setOrdenId(ordenId);
        mensajeEmail.setClienteEmail(clienteEmail);
        mensajeEmail.setClienteNombre(clienteNombre);
        mensajeEmail.setEstado(estado);
        mensajeEmail.setMensaje(detalle);
        mensajeEmail.setFecha(LocalDateTime.now().toString());

        rabbitTemplate.convertAndSend(directExchange, emailRoutingKey, mensajeEmail);
        System.out.println(">>> Evento de correo publicado para orden #" + ordenId + " | EventId: " + mensajeEmail.getEventId());
    }

//envia ticket 
    public void despacharTecnicoTerreno(Long ordenId, String tecnico, String cuadrilla, String direccion, String descripcion) {
        DespachoMensajeDto mensajeDespacho = new DespachoMensajeDto();
        mensajeDespacho.setEventId(UUID.randomUUID().toString());
        mensajeDespacho.setOrdenId(ordenId);
        mensajeDespacho.setTecnico(tecnico);
        mensajeDespacho.setCuadrilla(cuadrilla);
        mensajeDespacho.setDireccion(direccion);
        mensajeDespacho.setDescripcion(descripcion);
        mensajeDespacho.setFecha(LocalDateTime.now().toString());

        rabbitTemplate.convertAndSend(directExchange, dispatchRoutingKey, mensajeDespacho);
        System.out.println(">>> Evento de despacho publicado para orden #" + ordenId + " | EventId: " + mensajeDespacho.getEventId());
    }

    //emite la solicitud de reporte pdf 
    public void solicitarReporteOrden(Long orderId, String clienteNombre, String tecnicoAsignado, String descripcion, Double total) {
        ReporteMensajeDto reporte = new ReporteMensajeDto();
        reporte.setEventId(UUID.randomUUID().toString());
        reporte.setTraceId(UUID.randomUUID().toString());
        reporte.setTipo("GENERAR_REPORTE_PDF");
        reporte.setOrderId(orderId);
        reporte.setClienteNombre(clienteNombre);
        reporte.setTecnicoAsignado(tecnicoAsignado);
        reporte.setDescripcion(descripcion);
        reporte.setTotal(total);

        rabbitTemplate.convertAndSend(directExchange, reportRoutingKey, reporte);
        System.out.println(">>> Solicitud de PDF emitida a RabbitMQ para la orden #" + orderId + " | EventId: " + reporte.getEventId());
    }


    public void solicitarReporteOrden(Long orderId, String clienteNombre, String tecnicoAsignado, String descripcion, BigDecimal total) {
        solicitarReporteOrden(orderId, clienteNombre, tecnicoAsignado, descripcion, total != null ? total.doubleValue() : null);
    }
}
