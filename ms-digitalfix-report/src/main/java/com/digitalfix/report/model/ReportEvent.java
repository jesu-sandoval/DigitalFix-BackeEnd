package com.digitalfix.report.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Entity
@Table(name = "report_events")
@Data
@NoArgsConstructor
public class ReportEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String eventId;

    private String tipoEvento;
    private Long ordenId;
    private String estado;
    private String descripcion;
    private String tecnicoAsignado;
    private Double total;
    private LocalDateTime fechaEvento;
}
