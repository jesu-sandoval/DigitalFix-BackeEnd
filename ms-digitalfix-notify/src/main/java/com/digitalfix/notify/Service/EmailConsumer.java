package com.digitalfix.notify.Service;

import com.digitalfix.notify.DTO.EmailMensaje;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EmailConsumer {

    private final Set<String> eventosProcesados = ConcurrentHashMap.newKeySet();

    @Value("${app.rabbitmq.retry.max-attempts:3}")
    private int maxIntentos;

    @Value("${app.rabbitmq.retry.delay-ms:1000}")
    private long esperaMs;

    @RabbitListener(queues = "${app.rabbitmq.queues.email}")
    public void recibirEmail(EmailMensaje email,
                             Channel channel,
                             @Header(AmqpHeaders.DELIVERY_TAG) long tag) throws IOException {

        // validacion de datos obligatorios antes de procesar
        try {
            validarEmail(email);
        } catch (IllegalArgumentException e) {
            System.err.println("[EMAIL-CONSUMER] Dato invalido (sin reintento -> q.cmd.email.dlq): " + e.getMessage());
            channel.basicNack(tag, false, false);
            return;
        }

        // control de idempotencia para evitar envios duplicados
        if (email.getEventId() != null && eventosProcesados.contains(email.getEventId())) {
            System.out.println("[EMAIL-CONSUMER] Evento duplicado (" + email.getEventId() + "). Confirmando sin reenviar.");
            channel.basicAck(tag, false);
            return;
        }

        // ejecucion con reintentos acotados ante errores temporales
        for (int intento = 1; intento <= maxIntentos; intento++) {
            try {
                procesarEnvioCorreo(email);

                channel.basicAck(tag, false);
                if (email.getEventId() != null) {
                    eventosProcesados.add(email.getEventId());
                }
                System.out.println("[EMAIL-CONSUMER] ACK enviado. Orden #" + email.getOrdenId() + " notificada.\n");
                return;

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("[EMAIL-CONSUMER] Hilo interrumpido -> enviando a q.cmd.email.dlq");
                channel.basicNack(tag, false, false);
                return;

            } catch (Exception e) {
                System.err.println("[EMAIL-CONSUMER] Fallo temporal en intento " + intento + "/" + maxIntentos + ": " + e.getMessage());
                if (intento == maxIntentos) {
                    System.err.println("[EMAIL-CONSUMER] Reintentos agotados -> enviando a q.cmd.email.dlq\n");
                    channel.basicNack(tag, false, false);
                    return;
                }
                pausarAntesDeReintentar(intento);
            }
        }
    }

    private void validarEmail(EmailMensaje email) {
        if (email == null) {
            throw new IllegalArgumentException("El mensaje de correo llego vacio");
        }
        if (email.getOrdenId() == null || email.getOrdenId() <= 0) {
            throw new IllegalArgumentException("El ID de la orden es obligatorio y debe ser mayor a 0");
        }
        if (email.getClienteEmail() == null || !email.getClienteEmail().contains("@")) {
            throw new IllegalArgumentException("El correo del cliente falta o no tiene formato valido");
        }
    }

    private void procesarEnvioCorreo(EmailMensaje email) throws InterruptedException {
        System.out.println("==================================================");
        System.out.println(">>> CORREO EN PROCESO <<<");
        System.out.println("Destinatario: " + email.getClienteEmail() + " (" + email.getClienteNombre() + ")");
        System.out.println("Orden ID:     #" + email.getOrdenId());
        System.out.println("Estado:       " + email.getEstado());
        System.out.println("Cuerpo:       " + email.getMensaje());
        System.out.println("Fecha-Hora:   " + email.getFecha());
        System.out.println("==================================================");
        Thread.sleep(500);
    }

    private void pausarAntesDeReintentar(int intento) {
        try {
            Thread.sleep(esperaMs * intento);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
