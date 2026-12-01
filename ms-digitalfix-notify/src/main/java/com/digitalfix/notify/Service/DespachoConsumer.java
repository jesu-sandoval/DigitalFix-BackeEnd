package com.digitalfix.notify.Service;

import com.digitalfix.notify.DTO.DespachoMensaje;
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
public class DespachoConsumer {

    private final Set<String> eventosProcesados = ConcurrentHashMap.newKeySet();

    @Value("${app.rabbitmq.retry.max-attempts:3}")
    private int maxIntentos;

    @Value("${app.rabbitmq.retry.delay-ms:1000}")
    private long esperaMs;

    @RabbitListener(queues = "${app.rabbitmq.queues.dispatch}")
    public void recibirDespacho(DespachoMensaje despacho,
                                Channel channel,
                                @Header(AmqpHeaders.DELIVERY_TAG) long tag) throws IOException {

        //validacion de datos obligatorios antes de procesar
        try {
            validarDespacho(despacho);
        } catch (IllegalArgumentException e) {
            System.err.println("[DESPACHO-CONSUMER] Dato invalido (sin reintento -> q.cmd.dispatch.dlq): " + e.getMessage());
            channel.basicNack(tag, false, false);
            return;
        }

        // control de idempotencia para evitar repetir tickets
        if (despacho.getEventId() != null && eventosProcesados.contains(despacho.getEventId())) {
            System.out.println("[DESPACHO-CONSUMER] Ticket duplicado (" + despacho.getEventId() + "). Confirmando sin repetir.");
            channel.basicAck(tag, false);
            return;
        }

    //procesamiento con reintentos para fallos temporales
        for (int intento = 1; intento <= maxIntentos; intento++) {
            try {
                procesarTicket(despacho);

                channel.basicAck(tag, false);
                if (despacho.getEventId() != null) {
                    eventosProcesados.add(despacho.getEventId());
                }
                System.out.println("[DESPACHO-CONSUMER] ACK enviado. Ticket #" + despacho.getOrdenId() + " confirmado.\n");
                return;

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                channel.basicNack(tag, false, false);
                return;

            } catch (Exception e) {
                System.err.println("[DESPACHO-CONSUMER] Fallo temporal en intento " + intento + "/" + maxIntentos + ": " + e.getMessage());
                if (intento == maxIntentos) {
                    System.err.println("[DESPACHO-CONSUMER] Reintentos agotados -> enviando a q.cmd.dispatch.dlq\n");
                    channel.basicNack(tag, false, false);
                    return;
                }
                pausarAntesDeReintentar(intento);
            }
        }
    }

    private void validarDespacho(DespachoMensaje despacho) {
        if (despacho == null) {
            throw new IllegalArgumentException("El ticket de despacho llego vacio");
        }
        if (despacho.getOrdenId() == null || despacho.getOrdenId() <= 0) {
            throw new IllegalArgumentException("El ID de orden es obligatorio y mayor a 0");
        }
        if (despacho.getTecnico() == null || despacho.getTecnico().isBlank()) {
            throw new IllegalArgumentException("El nombre del tecnico asignado es obligatorio");
        }
        if (despacho.getDireccion() == null || despacho.getDireccion().isBlank()) {
            throw new IllegalArgumentException("La direccion de terreno es obligatoria");
        }
    }

    private void procesarTicket(DespachoMensaje despacho) throws InterruptedException {
        System.out.println("--------------------------------------------------");
        System.out.println(">>> TICKET DE DESPACHO <<<");
        System.out.println("Orden ID:   #" + despacho.getOrdenId());
        System.out.println("Tecnico:    " + despacho.getTecnico());
        System.out.println("Cuadrilla:  " + despacho.getCuadrilla());
        System.out.println("Direccion:  " + despacho.getDireccion());
        System.out.println("Trabajo:    " + despacho.getDescripcion());
        System.out.println("Fecha/Hora: " + despacho.getFecha());
        System.out.println("Accion:     Ruta trazada y orden entregada a terreno.");
        System.out.println("--------------------------------------------------");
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
