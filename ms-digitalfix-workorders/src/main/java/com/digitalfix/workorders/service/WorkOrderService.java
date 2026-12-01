package com.digitalfix.workorders.service;

import com.digitalfix.workorders.model.WorkOrder;
import com.digitalfix.workorders.model.WorkOrderStatus;
import com.digitalfix.workorders.repository.WorkOrderRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class WorkOrderService {

    private final WorkOrderRepository repositorio;
    private final OrderNotificationPublisher notificationPublisher;

    public WorkOrderService(WorkOrderRepository repositorio, OrderNotificationPublisher notificationPublisher) {
        this.repositorio = repositorio;
        this.notificationPublisher = notificationPublisher;
    }

    public List<WorkOrder> listarTodas() {
        return repositorio.findAll();
    }

    public WorkOrder buscarPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Orden de trabajo no encontrada con ID: " + id));
    }

    public WorkOrder crear(WorkOrder orden) {
        orden.setEstado(WorkOrderStatus.CREADA);
        return repositorio.save(orden);
    }

    public WorkOrder actualizarEstado(Long id, WorkOrderStatus nuevoEstado, String tecnico) {
        WorkOrder orden = buscarPorId(id);

//valida de transicion de estado y asignacion de tecnico
        if (nuevoEstado == WorkOrderStatus.EN_EJECUCION && orden.getEstado() == WorkOrderStatus.CREADA) {
            throw new RuntimeException("Regla de negocio violada: No se puede pasar a EN_EJECUCION sin asignar");
        }
        if (nuevoEstado == WorkOrderStatus.ASIGNADA && tecnico != null && !tecnico.isBlank()) {
            orden.setTecnicoAsignado(tecnico);
        }

        orden.setEstado(nuevoEstado);
        WorkOrder ordenGuardada = repositorio.save(orden);

 // envio de eventos a rabbitmq 
        try {
            String emailDestino = null;
            if (ordenGuardada.getClienteEmail() != null && !ordenGuardada.getClienteEmail().isBlank()) {
                emailDestino = ordenGuardada.getClienteEmail();
            } else if (ordenGuardada.getClienteId() != null && ordenGuardada.getClienteId().contains("@")) {
                emailDestino = ordenGuardada.getClienteId();
            }

            String nombreEstado = nuevoEstado != null ? nuevoEstado.name() : null;

            notificationPublisher.notificarClientePorEmail(
                    ordenGuardada.getId(),
                    emailDestino,
                    ordenGuardada.getClienteNombre(),
                    nombreEstado,
                    "Su orden ha cambiado de estado a: " + nombreEstado
            );

            if (WorkOrderStatus.ASIGNADA.equals(nuevoEstado)) {
                String tecnicoReal = (tecnico != null && !tecnico.isBlank())
                        ? tecnico
                        : ordenGuardada.getTecnicoAsignado();

                notificationPublisher.despacharTecnicoTerreno(
                        ordenGuardada.getId(),
                        tecnicoReal,
                        "Cuadrilla Central",
                        ordenGuardada.getDireccion(),
                        ordenGuardada.getDescripcion()
                );
            }
        } catch (Exception e) {
            System.err.println("Advertencia: No se pudo enviar evento a RabbitMQ: " + e.getMessage());
        }

        return ordenGuardada;
    }
}
