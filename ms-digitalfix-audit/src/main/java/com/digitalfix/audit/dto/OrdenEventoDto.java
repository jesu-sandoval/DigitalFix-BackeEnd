package com.digitalfix.audit.dto;

import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
public class OrdenEventoDto {




    
    private String eventId;
    private String tipoEvento;
    private Long ordenId;
    private String estado;
    private String clienteEmail;
    private String clienteNombre;
    private String actorEmail;
    private String tecnicoAsignado;
    private String descripcion;
    private Double total;
    private String fecha;
}
