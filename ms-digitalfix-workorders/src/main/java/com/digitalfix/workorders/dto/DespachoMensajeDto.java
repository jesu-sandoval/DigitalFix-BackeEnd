package com.digitalfix.workorders.dto;

public class DespachoMensajeDto {

    private String eventId;
    private Long ordenId;
    private String tecnico;
    private String cuadrilla;
    private String direccion;
    private String descripcion;
    private String fecha;

    public DespachoMensajeDto() {}

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public Long getOrdenId() { return ordenId; }
    public void setOrdenId(Long ordenId) { this.ordenId = ordenId; }

    public String getTecnico() { return tecnico; }
    public void setTecnico(String tecnico) { this.tecnico = tecnico; }

    public String getCuadrilla() { return cuadrilla; }
    public void setCuadrilla(String cuadrilla) { this.cuadrilla = cuadrilla; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
}
