package com.parqueadero.dao;

import com.parqueadero.connection.Conexion;
import com.parqueadero.model.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    // ── LOGIN ─────────────────────────────────────────────────
    public Usuario login(String username, String password) {
        String sql = "SELECT * FROM usuarios WHERE username=? AND password=? AND activo=1";
        Connection con = Conexion.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            System.err.println("Error login: " + e.getMessage());
        } finally { Conexion.cerrar(con); }
        return null;
    }

    // ── LISTAR TODOS ──────────────────────────────────────────
    public List<Usuario> listarTodos() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios ORDER BY nombre";
        Connection con = Conexion.getConexion();
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            System.err.println("Error listar usuarios: " + e.getMessage());
        } finally { Conexion.cerrar(con); }
        return lista;
    }

    // ── INSERTAR ──────────────────────────────────────────────
    public boolean insertar(Usuario u) {
        String sql = "INSERT INTO usuarios (username, password, nombre, rol, activo) VALUES (?,?,?,?,?)";
        Connection con = Conexion.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getNombre());
            ps.setString(4, u.getRol());
            ps.setBoolean(5, u.isActivo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error insertar usuario: " + e.getMessage());
            return false;
        } finally { Conexion.cerrar(con); }
    }

    // ── ACTUALIZAR ────────────────────────────────────────────
    public boolean actualizar(Usuario u) {
        String sql = "UPDATE usuarios SET username=?, password=?, nombre=?, rol=?, activo=? WHERE id=?";
        Connection con = Conexion.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getNombre());
            ps.setString(4, u.getRol());
            ps.setBoolean(5, u.isActivo());
            ps.setInt(6, u.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error actualizar usuario: " + e.getMessage());
            return false;
        } finally { Conexion.cerrar(con); }
    }

    // ── ELIMINAR (desactivar) ─────────────────────────────────
    public boolean desactivar(int id) {
        String sql = "UPDATE usuarios SET activo=0 WHERE id=?";
        Connection con = Conexion.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error desactivar usuario: " + e.getMessage());
            return false;
        } finally { Conexion.cerrar(con); }
    }

    // ── VERIFICAR USERNAME ÚNICO ──────────────────────────────
    public boolean existeUsername(String username, int idExcluir) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE username=? AND id<>?";
        Connection con = Conexion.getConexion();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, idExcluir);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println("Error verificar username: " + e.getMessage());
        } finally { Conexion.cerrar(con); }
        return false;
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
            rs.getInt("id"),
            rs.getString("username"),
            rs.getString("password"),
            rs.getString("nombre"),
            rs.getString("rol"),
            rs.getBoolean("activo")
        );
    }
}
