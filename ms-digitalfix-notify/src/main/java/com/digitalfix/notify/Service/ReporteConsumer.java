package com.digitalfix.notify.Service;

import com.digitalfix.notify.DTO.ReporteMensaje;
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
public class ReporteConsumer {

    private final Set<String> eventosProcesados = ConcurrentHashMap.newKeySet();

    @Value("${app.rabbitmq.retry.max-attempts:3}")
    private int maxIntentos;

    @Value("${app.rabbitmq.retry.delay-ms:1000}")
    private long esperaMs;

    @RabbitListener(queues = "${app.rabbitmq.queues.report}")
    public void recibirReporte(ReporteMensaje reporte,
                               Channel channel,
                               @Header(AmqpHeaders.DELIVERY_TAG) long tag) throws IOException {

        // validacion de datos obligatorios antes de generar el pdf
        try {
            validarReporte(reporte);
        } catch (IllegalArgumentException e) {
            System.err.println("[REPORTE-CONSUMER] Dato invalido (sin reintento -> q.cmd.report.dlq): " + e.getMessage());
            channel.basicNack(tag, false, false);
            return;
        }

        // control de idempotencia para evitar reportes duplicados
        if (reporte.getEventId() != null && eventosProcesados.contains(reporte.getEventId())) {
            System.out.println("[REPORTE-CONSUMER] Evento duplicado (" + reporte.getEventId() + "). Descartando con ACK.");
            channel.basicAck(tag, false);
            return;
        }

        // generacion con reintentos ante errores temporales
        for (int intento = 1; intento <= maxIntentos; intento++) {
            try {
                generarPdf(reporte);

                channel.basicAck(tag, false);
                if (reporte.getEventId() != null) {
                    eventosProcesados.add(reporte.getEventId());
                }
                System.out.println("[REPORTE-CONSUMER] ACK enviado a RabbitMQ. Tarea finalizada.\n");
                return;

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                channel.basicNack(tag, false, false);
                return;

            } catch (Exception e) {
                System.err.println("[REPORTE-CONSUMER] Fallo temporal en intento " + intento + "/" + maxIntentos + ": " + e.getMessage());
                if (intento == maxIntentos) {
                    System.err.println("[REPORTE-CONSUMER] Reintentos agotados -> enviando a q.cmd.report.dlq\n");
                    channel.basicNack(tag, false, false);
                    return;
                }
                pausarAntesDeReintentar(intento);
            }
        }
    }

    private void validarReporte(ReporteMensaje reporte) {
        if (reporte == null) {
            throw new IllegalArgumentException("El cuerpo del reporte llego nulo");
        }
        if (reporte.getOrderId() == null || reporte.getOrderId() <= 0) {
            throw new IllegalArgumentException("El ID de la orden es invalido o viene vacio");
        }
        if (reporte.getClienteNombre() == null || reporte.getClienteNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio para el reporte");
        }
    }

    private void generarPdf(ReporteMensaje reporte) throws InterruptedException {
        System.out.println("\n[REPORTE-CONSUMER] >>> Mensaje recibido para orden #" + reporte.getOrderId());
        System.out.println("[REPORTE-CONSUMER] EventId: " + reporte.getEventId() + " | Cliente: " + reporte.getClienteNombre());
        System.out.println("[REPORTE-CONSUMER] Generando informe PDF...");
        Thread.sleep(2000);
        System.out.println("[REPORTE-CONSUMER] PDF generado con exito para la orden #" + reporte.getOrderId()
                + " por un total de $" + reporte.getTotal());
    }

    private void pausarAntesDeReintentar(int intento) {
        try {
            Thread.sleep(esperaMs * intento);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
