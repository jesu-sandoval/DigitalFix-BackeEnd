package com.digitalfix.notify.Service;

import com.digitalfix.notify.DTO.ReporteMensaje;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ReporteProducer {

    private final RabbitTemplate rabbitTemplate;

    //exchange y routing key cargados desde configuracion
    @Value("${app.rabbitmq.exchanges.direct}")
    private String exchangeName;

    @Value("${app.rabbitmq.routing-keys.report-direct}")
    private String routingKey;

    public ReporteProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

//publica la solicitud de reporte pdf en rabbitmq
    public void publicarReporte(ReporteMensaje reporte) {
        rabbitTemplate.convertAndSend(exchangeName, routingKey, reporte);
        System.out.println("[REPORTE-PRODUCER] Solicitud enviada para orden #" + reporte.getOrderId()
                + " | EventId: " + reporte.getEventId()
                + " | RoutingKey: " + routingKey);
    }
}
