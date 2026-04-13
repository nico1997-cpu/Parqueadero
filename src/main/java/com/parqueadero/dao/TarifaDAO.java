package com.parqueadero.dao;

import com.parqueadero.connection.Conexion;
import com.parqueadero.model.Tarifa;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TarifaDAO {

    public List<Tarifa> listarTodas() {
        List<Tarifa> lista = new ArrayList<>();
        String sql = "SELECT * FROM tarifas ORDER BY tipo_vehiculo";
        Connection con = Conexion.getConexion();
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            System.err.println("Error listar tarifas: " + e.getMessage());
        } finally { Conexion.cerrar(con); }
        return lista;
    }

    public Tarifa obtenerPorTipo(String tipo) {
        String sql = "SELECT * FROM tarifas WHERE tipo_vehiculo=? AND activa=1";
        Connection con = Conexion.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tipo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            System.err.println("Error obtener tarifa: " + e.getMessage());
        } finally { Conexion.cerrar(con); }
        return null;
    }

    public boolean insertar(Tarifa t) {
        String sql = "INSERT INTO tarifas (tipo_vehiculo, valor_hora, valor_fraccion, activa) VALUES (?,?,?,?)";
        Connection con = Conexion.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.getTipoVehiculo());
            ps.setDouble(2, t.getValorHora());
            ps.setDouble(3, t.getValorFraccion());
            ps.setBoolean(4, t.isActiva());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error insertar tarifa: " + e.getMessage());
            return false;
        } finally { Conexion.cerrar(con); }
    }

    public boolean actualizar(Tarifa t) {
        String sql = "UPDATE tarifas SET tipo_vehiculo=?, valor_hora=?, valor_fraccion=?, activa=? WHERE id=?";
        Connection con = Conexion.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.getTipoVehiculo());
            ps.setDouble(2, t.getValorHora());
            ps.setDouble(3, t.getValorFraccion());
            ps.setBoolean(4, t.isActiva());
            ps.setInt(5, t.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error actualizar tarifa: " + e.getMessage());
            return false;
        } finally { Conexion.cerrar(con); }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM tarifas WHERE id=?";
        Connection con = Conexion.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error eliminar tarifa: " + e.getMessage());
            return false;
        } finally { Conexion.cerrar(con); }
    }

    private Tarifa mapear(ResultSet rs) throws SQLException {
        return new Tarifa(
            rs.getInt("id"),
            rs.getString("tipo_vehiculo"),
            rs.getDouble("valor_hora"),
            rs.getDouble("valor_fraccion"),
            rs.getBoolean("activa")
        );
    }
}
