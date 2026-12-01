package com.digitalfix.notify.Service;

import com.digitalfix.notify.DTO.EmailMensaje;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EmailProducer {

    private final RabbitTemplate rabbitTemplate;

    // exchange y routing key cargados desde configuracion
    @Value("${app.rabbitmq.exchanges.direct}")
    private String exchangeName;

    @Value("${app.rabbitmq.routing-keys.email-direct}")
    private String routingKey;

    public EmailProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    //publica el mensaje de correo en el exchange configurado
    public void enviarNotificacionEmail(EmailMensaje email) {
        rabbitTemplate.convertAndSend(exchangeName, routingKey, email);
        System.out.println("[EMAIL-PRODUCER] Enviado a " + exchangeName + " (" + routingKey + ") para orden #" + email.getOrdenId());
    }
}
