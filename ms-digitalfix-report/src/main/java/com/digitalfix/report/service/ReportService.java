package com.digitalfix.report.service;

import com.digitalfix.report.model.ReportEvent;
import com.digitalfix.report.repository.ReportEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportEventRepository repository;
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:00");

    public Map<String, Object> calcularKpis(String range) {
        LocalDateTime desde = calcularFechaInicio(range, 24);
        List<ReportEvent> eventos = repository.findByFechaEventoAfterOrderByFechaEventoAsc(desde);

        Map<String, Long> ordenesPorHora = new LinkedHashMap<>();
        Map<Long, LocalDateTime> inicioPorOrden = new HashMap<>();
        Map<Long, LocalDateTime> cierrePorOrden = new HashMap<>();
        Map<Long, String> estadoActualPorOrden = new HashMap<>();

        long totalCreadas = 0;

//calcular creadas terminadas y ultimo 
        for (ReportEvent ev : eventos) {
            Long ordenId = ev.getOrdenId();
            if (ordenId == null) continue;

            if (ev.getEstado() != null) {
                estadoActualPorOrden.put(ordenId, ev.getEstado());
            }

            inicioPorOrden.putIfAbsent(ordenId, ev.getFechaEvento());

            if ("ORDEN_CREADA".equalsIgnoreCase(ev.getTipoEvento())) {
                totalCreadas++;
                String hora = ev.getFechaEvento().format(FORMATO_HORA);
                ordenesPorHora.put(hora, ordenesPorHora.getOrDefault(hora, 0L) + 1);
            }

            if ("CERRADA".equalsIgnoreCase(ev.getEstado())) {
                cierrePorOrden.put(ordenId, ev.getFechaEvento());
            }
        }

//conteo de laordenes segun el estado 
        Map<String, Long> estadosActivos = new LinkedHashMap<>();
        for (String estado : estadoActualPorOrden.values()) {
            estadosActivos.put(estado, estadosActivos.getOrDefault(estado, 0L) + 1);
        }


        if (!cierrePorOrden.isEmpty()) {
            List<ReportEvent> historialCerradas = repository.findByOrdenIdInOrderByFechaEventoAsc(cierrePorOrden.keySet());
            for (ReportEvent ev : historialCerradas) {
                if (ev.getOrdenId() != null && ev.getFechaEvento() != null) {
                    inicioPorOrden.merge(ev.getOrdenId(), ev.getFechaEvento(),
                            (actual, nuevo) -> nuevo.isBefore(actual) ? nuevo : actual);
                }
            }
        }

    //calculo del tiempo 
        double sumaMinutos = 0;
        long cerradasConInicio = 0;
        List<Map<String, Object>> tiemposPorOrden = new ArrayList<>();
        for (Map.Entry<Long, LocalDateTime> cierre : cierrePorOrden.entrySet()) {
            LocalDateTime inicio = inicioPorOrden.get(cierre.getKey());
            if (inicio != null && !cierre.getValue().isBefore(inicio)) {
                double minutos = Duration.between(inicio, cierre.getValue()).toSeconds() / 60.0;
                double redondeado = Math.round(minutos * 100.0) / 100.0;
                sumaMinutos += minutos;
                cerradasConInicio++;

                Map<String, Object> itemTiempo = new LinkedHashMap<>();
                itemTiempo.put("ordenId", cierre.getKey());
                itemTiempo.put("minutos", redondeado);
                tiemposPorOrden.add(itemTiempo);
            }
        }
        double promedioMinutos = cerradasConInicio > 0
                ? Math.round((sumaMinutos / cerradasConInicio) * 100.0) / 100.0
                : 0.0;

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("range", range);
        respuesta.put("totalEventos", eventos.size());
        respuesta.put("totalOrdenesCreadas", totalCreadas);
        respuesta.put("totalOrdenesCerradas", cierrePorOrden.size());
        respuesta.put("tiempoPromedioResolucionMinutos", promedioMinutos);
        respuesta.put("tiemposPorOrden", tiemposPorOrden);
        respuesta.put("estadosActivos", estadosActivos);
        respuesta.put("ordenesPorHora", ordenesPorHora);

        return respuesta;
    }

    public List<Map<String, Object>> calcularTopServicios(String range) {
        LocalDateTime desde = calcularFechaInicio(range, 24 * 7);
        List<ReportEvent> eventos = repository.findByFechaEventoAfterOrderByFechaEventoAsc(desde);

//agrupa por orden para contar cada servicio una  vez
        Map<Long, String> servicioPorOrden = new HashMap<>();
        for (ReportEvent ev : eventos) {
            if (ev.getOrdenId() == null) continue;
            if (ev.getDescripcion() != null && !ev.getDescripcion().isBlank()) {
                servicioPorOrden.putIfAbsent(ev.getOrdenId(), ev.getDescripcion().trim());
            }
        }

        Map<String, Long> conteo = new HashMap<>();
        for (String servicio : servicioPorOrden.values()) {
            conteo.put(servicio, conteo.getOrDefault(servicio, 0L) + 1);
        }

//ordena de mayor a menor y limita a los diez primeros
        List<Map<String, Object>> ranking = new ArrayList<>();
        conteo.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .forEach(entry -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("servicio", entry.getKey());
                    item.put("cantidad", entry.getValue());
                    ranking.add(item);
                });

        return ranking;
    }

    private LocalDateTime calcularFechaInicio(String range, long horasPorDefecto) {
        LocalDateTime ahora = LocalDateTime.now();
        if ("last24h".equalsIgnoreCase(range)) return ahora.minusHours(24);
        if ("last7d".equalsIgnoreCase(range)) return ahora.minusDays(7);
        if ("last30d".equalsIgnoreCase(range)) return ahora.minusDays(30);
        return ahora.minusHours(horasPorDefecto);
    }
}
