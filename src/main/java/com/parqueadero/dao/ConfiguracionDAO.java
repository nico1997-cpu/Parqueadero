package com.parqueadero.dao;

import com.parqueadero.connection.Conexion;

import java.sql.*;

public class ConfiguracionDAO {

    public String obtenerValor(String clave) {
        String sql = "SELECT valor FROM configuracion WHERE clave=?";
        Connection con = Conexion.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, clave);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("valor");
        } catch (SQLException e) {
            System.err.println("Error obtener config: " + e.getMessage());
        } finally { Conexion.cerrar(con); }
        return null;
    }

    public boolean actualizarValor(String clave, String valor) {
        String sql = "UPDATE configuracion SET valor=? WHERE clave=?";
        Connection con = Conexion.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, valor);
            ps.setString(2, clave);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error actualizar config: " + e.getMessage());
            return false;
        } finally { Conexion.cerrar(con); }
    }

    public int getCapacidadTotal() {
        String val = obtenerValor("CAPACIDAD_TOTAL");
        return (val != null) ? Integer.parseInt(val) : 50;
    }

    public String getNombreParqueadero() {
        String val = obtenerValor("NOMBRE_PARQUEADERO");
        return (val != null) ? val : "Mi Parqueadero";
    }
}
