package com.parqueadero.model;

public class Tarifa {
    private int id;
    private String tipoVehiculo;   // CARRO | MOTO | BICICLETA
    private double valorHora;
    private double valorFraccion;  // fracción mínima cobrable (minutos)
    private boolean activa;

    public Tarifa() {}
    public Tarifa(int id, String tipoVehiculo, double valorHora, double valorFraccion, boolean activa) {
        this.id = id; this.tipoVehiculo = tipoVehiculo;
        this.valorHora = valorHora; this.valorFraccion = valorFraccion; this.activa = activa;
    }

    public int getId()                  { return id; }
    public void setId(int id)           { this.id = id; }
    public String getTipoVehiculo()     { return tipoVehiculo; }
    public void setTipoVehiculo(String t) { this.tipoVehiculo = t; }
    public double getValorHora()        { return valorHora; }
    public void setValorHora(double v)  { this.valorHora = v; }
    public double getValorFraccion()    { return valorFraccion; }
    public void setValorFraccion(double v) { this.valorFraccion = v; }
    public boolean isActiva()           { return activa; }
    public void setActiva(boolean a)    { this.activa = a; }

    @Override public String toString()  { return tipoVehiculo + " - $" + valorHora + "/hora"; }
}
