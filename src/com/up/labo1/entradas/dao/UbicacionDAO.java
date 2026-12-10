/**
 * Implementa IUbicacionDAO conteniendo todo el código SQL y JDBC específico para H2.
 * Se encarga de hacer los INSERT, UPDATE, DELETE y SELECT directamente en la base de datos.
 * Cada ubicación pertenece a un espectáculo (columna ESPECTACULO_ID).
 */
package com.up.labo1.entradas.dao;

import com.up.labo1.entradas.entidades.Espectaculo;
import com.up.labo1.entradas.entidades.Ubicacion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UbicacionDAO implements IUbicacionDAO {

    private final IEspectaculoDAO espectaculoDAO = new EspectaculoDAO();

    @Override
    public void guardar(Ubicacion ubicacion) throws DAOException {
        String sql = "INSERT INTO UBICACIONES (espectaculo_id, nombre, precio, capacidad_maxima, asientos_disponibles) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            asignarEspectaculo(stmt, 1, ubicacion.getEspectaculo());
            stmt.setString(2, ubicacion.getNombre());
            stmt.setDouble(3, ubicacion.getPrecio());
            stmt.setInt(4, ubicacion.getCapacidadMaxima());
            stmt.setInt(5, ubicacion.getAsientosDisponibles());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    ubicacion.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Error al guardar la ubicación: " + e.getMessage(), e);
        }
    }

    @Override
    public void modificar(Ubicacion ubicacion) throws DAOException {
        String sql = "UPDATE UBICACIONES SET espectaculo_id = ?, nombre = ?, precio = ?, capacidad_maxima = ?, asientos_disponibles = ? WHERE id = ?";
        try (Connection conn = DBManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            asignarEspectaculo(stmt, 1, ubicacion.getEspectaculo());
            stmt.setString(2, ubicacion.getNombre());
            stmt.setDouble(3, ubicacion.getPrecio());
            stmt.setInt(4, ubicacion.getCapacidadMaxima());
            stmt.setInt(5, ubicacion.getAsientosDisponibles());
            stmt.setInt(6, ubicacion.getId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Error al modificar la ubicación: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(Integer id) throws DAOException {
        String sql = "DELETE FROM UBICACIONES WHERE id = ?";
        try (Connection conn = DBManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("No se puede eliminar la ubicación (verifique que no tenga ventas asociadas).", e);
        }
    }

    @Override
    public Ubicacion buscarPorId(Integer id) throws DAOException {
        String sql = "SELECT * FROM UBICACIONES WHERE id = ?";
        try (Connection conn = DBManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSet(rs);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Error al buscar ubicación con id " + id + ": " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<Ubicacion> obtenerTodos() throws DAOException {
        List<Ubicacion> lista = new ArrayList<>();
        String sql = "SELECT * FROM UBICACIONES ORDER BY id";
        try (Connection conn = DBManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                lista.add(mapearResultSet(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Error al listar las ubicaciones: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public List<Ubicacion> obtenerPorEspectaculo(int espectaculoId) throws DAOException {
        List<Ubicacion> lista = new ArrayList<>();
        String sql = "SELECT * FROM UBICACIONES WHERE espectaculo_id = ? ORDER BY id";
        try (Connection conn = DBManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, espectaculoId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearResultSet(rs));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Error al listar las ubicaciones del espectáculo: " + e.getMessage(), e);
        }
        return lista;
    }

    private void asignarEspectaculo(PreparedStatement stmt, int indice, Espectaculo espectaculo) throws SQLException {
        if (espectaculo == null) {
            stmt.setNull(indice, Types.INTEGER);
        } else {
            stmt.setInt(indice, espectaculo.getId());
        }
    }

    private Ubicacion mapearResultSet(ResultSet rs) throws SQLException, DAOException {
        int espectaculoId = rs.getInt("espectaculo_id");
        boolean sinEspectaculo = rs.wasNull();
        Espectaculo espectaculo = sinEspectaculo ? null : espectaculoDAO.buscarPorId(espectaculoId);

        return new Ubicacion(
                rs.getInt("id"),
                espectaculo,
                rs.getString("nombre"),
                rs.getDouble("precio"),
                rs.getInt("capacidad_maxima"),
                rs.getInt("asientos_disponibles")
        );
    }
}