package com.digitalfix.notify.Service;

import com.digitalfix.notify.DTO.DespachoMensaje;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class DespachoProducer {

    private final RabbitTemplate rabbitTemplate;

    // exchange y routing key cargados desde configuracion
    @Value("${app.rabbitmq.exchanges.direct}")
    private String exchangeName;

    @Value("${app.rabbitmq.routing-keys.dispatch-direct}")
    private String routingKey;

    public DespachoProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

        //  publica el ticket de despacho hacia rabbitmq
    public void enviarTicketDespacho(DespachoMensaje despacho) {
        rabbitTemplate.convertAndSend(exchangeName, routingKey, despacho);
        System.out.println("[DESPACHO-PRODUCER] Enviado a " + exchangeName + " (" + routingKey + ") para orden #" + despacho.getOrdenId());
    }
}
