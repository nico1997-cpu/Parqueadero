package com.parqueadero.model;

public class Usuario {
    private int id;
    private String username;
    private String password;
    private String nombre;
    private String rol;      // ADMINISTRADOR | CAJERO
    private boolean activo;

    public Usuario() {}
    public Usuario(int id, String username, String password, String nombre, String rol, boolean activo) {
        this.id = id; this.username = username; this.password = password;
        this.nombre = nombre; this.rol = rol; this.activo = activo;
    }

    public int getId()            { return id; }
    public void setId(int id)     { this.id = id; }
    public String getUsername()   { return username; }
    public void setUsername(String u) { this.username = u; }
    public String getPassword()   { return password; }
    public void setPassword(String p) { this.password = p; }
    public String getNombre()     { return nombre; }
    public void setNombre(String n) { this.nombre = n; }
    public String getRol()        { return rol; }
    public void setRol(String r)  { this.rol = r; }
    public boolean isActivo()     { return activo; }
    public void setActivo(boolean a) { this.activo = a; }

    @Override public String toString() { return nombre + " (" + rol + ")"; }
}
