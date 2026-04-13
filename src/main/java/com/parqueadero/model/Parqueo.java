package com.parqueadero.model;

import java.time.LocalDateTime;

public class Parqueo {
    private int id;
    private String placa;
    private String tipoVehiculo;
    private LocalDateTime horaEntrada;
    private LocalDateTime horaSalida;
    private double valorCobrado;
    private String estado;          // ACTIVO | FINALIZADO | ANULADO
    private String zona;
    private String observaciones;
    private int idUsuarioEntrada;
    private int idUsuarioSalida;
    private String motivoAnulacion;

    public Parqueo() {}

    // Getters y Setters
    public int getId()                      { return id; }
    public void setId(int id)               { this.id = id; }
    public String getPlaca()                { return placa; }
    public void setPlaca(String p)          { this.placa = p; }
    public String getTipoVehiculo()         { return tipoVehiculo; }
    public void setTipoVehiculo(String t)   { this.tipoVehiculo = t; }
    public LocalDateTime getHoraEntrada()   { return horaEntrada; }
    public void setHoraEntrada(LocalDateTime h) { this.horaEntrada = h; }
    public LocalDateTime getHoraSalida()    { return horaSalida; }
    public void setHoraSalida(LocalDateTime h) { this.horaSalida = h; }
    public double getValorCobrado()         { return valorCobrado; }
    public void setValorCobrado(double v)   { this.valorCobrado = v; }
    public String getEstado()               { return estado; }
    public void setEstado(String e)         { this.estado = e; }
    public String getZona()                 { return zona; }
    public void setZona(String z)           { this.zona = z; }
    public String getObservaciones()        { return observaciones; }
    public void setObservaciones(String o)  { this.observaciones = o; }
    public int getIdUsuarioEntrada()        { return idUsuarioEntrada; }
    public void setIdUsuarioEntrada(int i)  { this.idUsuarioEntrada = i; }
    public int getIdUsuarioSalida()         { return idUsuarioSalida; }
    public void setIdUsuarioSalida(int i)   { this.idUsuarioSalida = i; }
    public String getMotivoAnulacion()      { return motivoAnulacion; }
    public void setMotivoAnulacion(String m){ this.motivoAnulacion = m; }
}
