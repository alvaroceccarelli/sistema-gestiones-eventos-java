package com.up.labo1.entradas.dao;

import com.up.labo1.entradas.entidades.Administrador;
import com.up.labo1.entradas.entidades.Usuario;
import com.up.labo1.entradas.entidades.Vendedor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO implements IUsuarioDAO {

    @Override
    public void guardar(Usuario usuario) throws DAOException {
        String sql = "INSERT INTO USUARIOS (NOMBRE, EMAIL, ROL) VALUES (?, ?, ?)";
        try (Connection conn = DBManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, usuario.getNombre());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getRol());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    usuario.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Error al guardar el usuario.", e);
        }
    }

    @Override
    public void modificar(Usuario usuario) throws DAOException {
        String sql = "UPDATE USUARIOS SET NOMBRE = ?, EMAIL = ?, ROL = ? WHERE ID = ?";
        try (Connection conn = DBManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, usuario.getNombre());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getRol());
            stmt.setInt(4, usuario.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Error al modificar el usuario.", e);
        }
    }

    @Override
    public void eliminar(int id) throws DAOException {
        String sql = "DELETE FROM USUARIOS WHERE ID = ?";
        try (Connection conn = DBManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("No se puede eliminar el usuario (verifique que no tenga ventas asociadas).", e);
        }
    }

    @Override
    public Usuario buscarPorId(int id) throws DAOException {
        String sql = "SELECT ID, NOMBRE, EMAIL, ROL FROM USUARIOS WHERE ID = ?";
        try (Connection conn = DBManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Error al buscar usuario por ID.", e);
        }
        return null;
    }

    @Override
    public List<Usuario> obtenerTodos() throws DAOException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT ID, NOMBRE, EMAIL, ROL FROM USUARIOS";
        try (Connection conn = DBManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapearUsuario(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Error al listar usuarios.", e);
        }
        return lista;
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        int id = rs.getInt("ID");
        String nombre = rs.getString("NOMBRE");
        String email = rs.getString("EMAIL");
        String rol = rs.getString("ROL");

        if ("Administrador".equalsIgnoreCase(rol)) {
            return new Administrador(id, nombre, email);
        }
        return new Vendedor(id, nombre, email);
    }
}