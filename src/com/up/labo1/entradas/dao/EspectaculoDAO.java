package com.up.labo1.entradas.dao;

import com.up.labo1.entradas.entidades.Espectaculo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EspectaculoDAO implements IEspectaculoDAO {

    @Override
    public void guardar(Espectaculo espectaculo) throws DAOException {
        String sql = "INSERT INTO ESPECTACULOS (NOMBRE, FECHA, LUGAR) VALUES (?, ?, ?)";
        try (Connection conn = DBManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, espectaculo.getNombre());
            stmt.setString(2, espectaculo.getFecha());
            stmt.setString(3, espectaculo.getLugar());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    espectaculo.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Error al guardar el espectáculo.", e);
        }
    }

    @Override
    public void modificar(Espectaculo espectaculo) throws DAOException {
        String sql = "UPDATE ESPECTACULOS SET NOMBRE = ?, FECHA = ?, LUGAR = ? WHERE ID = ?";
        try (Connection conn = DBManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, espectaculo.getNombre());
            stmt.setString(2, espectaculo.getFecha());
            stmt.setString(3, espectaculo.getLugar());
            stmt.setInt(4, espectaculo.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Error al modificar el espectáculo.", e);
        }
    }

    @Override
    public void eliminar(int id) throws DAOException {
        String sql = "DELETE FROM ESPECTACULOS WHERE ID = ?";
        try (Connection conn = DBManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("No se puede eliminar el espectáculo (verifique que no tenga ventas asociadas).", e);
        }
    }

    @Override
    public Espectaculo buscarPorId(int id) throws DAOException {
        String sql = "SELECT ID, NOMBRE, FECHA, LUGAR FROM ESPECTACULOS WHERE ID = ?";
        try (Connection conn = DBManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Espectaculo(
                            rs.getInt("ID"),
                            rs.getString("NOMBRE"),
                            rs.getString("FECHA"),
                            rs.getString("LUGAR")
                    );
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Error al buscar espectáculo por ID.", e);
        }
        return null;
    }

    @Override
    public List<Espectaculo> obtenerTodos() throws DAOException {
        List<Espectaculo> lista = new ArrayList<>();
        String sql = "SELECT ID, NOMBRE, FECHA, LUGAR FROM ESPECTACULOS";
        try (Connection conn = DBManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Espectaculo(
                        rs.getInt("ID"),
                        rs.getString("NOMBRE"),
                        rs.getString("FECHA"),
                        rs.getString("LUGAR")
                ));
            }
        } catch (SQLException e) {
            throw new DAOException("Error al listar espectáculos.", e);
        }
        return lista;
    }
}