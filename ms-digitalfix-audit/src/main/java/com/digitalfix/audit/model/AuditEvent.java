package com.digitalfix.audit.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;


@Entity
@Table(name = "audit_events")
@Data
@NoArgsConstructor
public class AuditEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String eventId;


    
    private String tipoEvento;
    private Long ordenId;
    private String estado;
    private String actorEmail;
    private String clienteEmail;
    private String clienteNombre;
    private String tecnicoAsignado;
    private String descripcion;
    private String fechaEvento;
    private String topicoOrigen;
    private Integer particion;
    private Long offsetKafka;
}
