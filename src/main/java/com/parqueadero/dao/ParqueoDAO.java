package com.parqueadero.dao;

import com.parqueadero.connection.Conexion;
import com.parqueadero.model.Parqueo;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ParqueoDAO {

    // ── REGISTRAR INGRESO ─────────────────────────────────────
    public boolean registrarIngreso(Parqueo p) {
        String sql = "INSERT INTO parqueos (placa, tipo_vehiculo, hora_entrada, estado, zona, observaciones, id_usuario_entrada) VALUES (?,?,?,?,?,?,?)";
        Connection con = Conexion.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getPlaca().toUpperCase().trim());
            ps.setString(2, p.getTipoVehiculo());
            ps.setTimestamp(3, Timestamp.valueOf(p.getHoraEntrada()));
            ps.setString(4, "ACTIVO");
            ps.setString(5, p.getZona());
            ps.setString(6, p.getObservaciones());
            ps.setInt(7, p.getIdUsuarioEntrada());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registrar ingreso: " + e.getMessage());
            return false;
        } finally { Conexion.cerrar(con); }
    }

    // ── REGISTRAR SALIDA ──────────────────────────────────────
    public boolean registrarSalida(Parqueo p) {
        String sql = "UPDATE parqueos SET hora_salida=?, valor_cobrado=?, estado='FINALIZADO', id_usuario_salida=? WHERE id=?";
        Connection con = Conexion.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(p.getHoraSalida()));
            ps.setDouble(2, p.getValorCobrado());
            ps.setInt(3, p.getIdUsuarioSalida());
            ps.setInt(4, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registrar salida: " + e.getMessage());
            return false;
        } finally { Conexion.cerrar(con); }
    }

    // ── ANULAR REGISTRO ───────────────────────────────────────
    public boolean anular(int id, String motivo, int idUsuario) {
        String sql = "UPDATE parqueos SET estado='ANULADO', motivo_anulacion=?, id_usuario_salida=? WHERE id=?";
        Connection con = Conexion.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, motivo);
            ps.setInt(2, idUsuario);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error anular parqueo: " + e.getMessage());
            return false;
        } finally { Conexion.cerrar(con); }
    }

    // ── VEHÍCULO ACTIVO POR PLACA ─────────────────────────────
    public Parqueo obtenerActivoPorPlaca(String placa) {
        String sql = "SELECT * FROM parqueos WHERE placa=? AND estado='ACTIVO'";
        Connection con = Conexion.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, placa.toUpperCase().trim());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            System.err.println("Error buscar activo: " + e.getMessage());
        } finally { Conexion.cerrar(con); }
        return null;
    }

    // ── VEHÍCULO ACTIVO POR ZONA ──────────────────────────────
    public Parqueo obtenerActivoPorZona(String zona) {
        String sql = "SELECT * FROM parqueos WHERE zona=? AND estado='ACTIVO'";
        Connection con = Conexion.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, zona.trim());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            System.err.println("Error buscar activo zona: " + e.getMessage());
        } finally { Conexion.cerrar(con); }
        return null;
    }

    // ── LISTAR ACTIVOS ────────────────────────────────────────
    public List<Parqueo> listarActivos() {
        List<Parqueo> lista = new ArrayList<>();
        String sql = "SELECT * FROM parqueos WHERE estado='ACTIVO' ORDER BY hora_entrada DESC";
        Connection con = Conexion.getConexion();
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            System.err.println("Error listar activos: " + e.getMessage());
        } finally { Conexion.cerrar(con); }
        return lista;
    }

    // ── CONTAR ACTIVOS ────────────────────────────────────────
    public int contarActivos() {
        String sql = "SELECT COUNT(*) FROM parqueos WHERE estado='ACTIVO'";
        Connection con = Conexion.getConexion();
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Error contar activos: " + e.getMessage());
        } finally { Conexion.cerrar(con); }
        return 0;
    }

    // ── BUSCAR POR PLACA (HISTORIAL) ──────────────────────────
    public List<Parqueo> buscarPorPlaca(String placa) {
        List<Parqueo> lista = new ArrayList<>();
        String sql = "SELECT * FROM parqueos WHERE placa LIKE ? ORDER BY hora_entrada DESC";
        Connection con = Conexion.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + placa.toUpperCase().trim() + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            System.err.println("Error buscar por placa: " + e.getMessage());
        } finally { Conexion.cerrar(con); }
        return lista;
    }

    // ── HISTORIAL CON FILTROS ─────────────────────────────────
    public List<Parqueo> buscarHistorial(String placa, String tipo, String fechaDesde, String fechaHasta) {
        List<Parqueo> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM parqueos WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (placa != null && !placa.isBlank()) {
            sql.append(" AND placa LIKE ?");
            params.add("%" + placa.toUpperCase().trim() + "%");
        }
        if (tipo != null && !tipo.isBlank() && !tipo.equals("TODOS")) {
            sql.append(" AND tipo_vehiculo=?");
            params.add(tipo);
        }
        if (fechaDesde != null && !fechaDesde.isBlank()) {
            sql.append(" AND DATE(hora_entrada) >= ?");
            params.add(fechaDesde);
        }
        if (fechaHasta != null && !fechaHasta.isBlank()) {
            sql.append(" AND DATE(hora_entrada) <= ?");
            params.add(fechaHasta);
        }
        sql.append(" ORDER BY hora_entrada DESC");

        Connection con = Conexion.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            System.err.println("Error historial: " + e.getMessage());
        } finally { Conexion.cerrar(con); }
        return lista;
    }

    // ── REPORTE DIARIO ────────────────────────────────────────
    public Object[] reporteDiario(String fecha) {
        String sql = "SELECT COUNT(*) total, SUM(valor_cobrado) recaudo FROM parqueos " +
                     "WHERE DATE(hora_entrada)=? AND estado='FINALIZADO'";
        Connection con = Conexion.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, fecha);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return new Object[]{rs.getInt(1), rs.getDouble(2)};
        } catch (SQLException e) {
            System.err.println("Error reporte diario: " + e.getMessage());
        } finally { Conexion.cerrar(con); }
        return new Object[]{0, 0.0};
    }

    // ── OBTENER POR ID ────────────────────────────────────────
    public Parqueo obtenerPorId(int id) {
        String sql = "SELECT * FROM parqueos WHERE id=?";
        Connection con = Conexion.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            System.err.println("Error obtener parqueo: " + e.getMessage());
        } finally { Conexion.cerrar(con); }
        return null;
    }

    // ── MAPEO ─────────────────────────────────────────────────
    private Parqueo mapear(ResultSet rs) throws SQLException {
        Parqueo p = new Parqueo();
        p.setId(rs.getInt("id"));
        p.setPlaca(rs.getString("placa"));
        p.setTipoVehiculo(rs.getString("tipo_vehiculo"));
        Timestamp te = rs.getTimestamp("hora_entrada");
        if (te != null) p.setHoraEntrada(te.toLocalDateTime());
        Timestamp ts = rs.getTimestamp("hora_salida");
        if (ts != null) p.setHoraSalida(ts.toLocalDateTime());
        p.setValorCobrado(rs.getDouble("valor_cobrado"));
        p.setEstado(rs.getString("estado"));
        p.setZona(rs.getString("zona"));
        p.setObservaciones(rs.getString("observaciones"));
        p.setIdUsuarioEntrada(rs.getInt("id_usuario_entrada"));
        p.setIdUsuarioSalida(rs.getInt("id_usuario_salida"));
        p.setMotivoAnulacion(rs.getString("motivo_anulacion"));
        return p;
    }
}
