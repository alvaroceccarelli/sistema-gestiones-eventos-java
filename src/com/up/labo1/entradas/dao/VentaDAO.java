package com.up.labo1.entradas.dao;

import com.up.labo1.entradas.entidades.Espectaculo;
import com.up.labo1.entradas.entidades.Ubicacion;
import com.up.labo1.entradas.entidades.Usuario;
import com.up.labo1.entradas.entidades.Venta;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO implements IVentaDAO {
    private final IEspectaculoDAO espectaculoDAO = new EspectaculoDAO();
    private final IUbicacionDAO ubicacionDAO = new UbicacionDAO();
    private final IUsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    public void guardar(Venta venta) throws DAOException {
        String sql = "INSERT INTO VENTAS (ESPECTACULO_ID, UBICACION_ID, USUARIO_ID, CANTIDAD, TOTAL, FECHA) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, venta.getEspectaculo().getId());
            stmt.setInt(2, venta.getUbicacion().getId());
            stmt.setInt(3, venta.getVendedor().getId());
            stmt.setInt(4, venta.getCantidad());
            stmt.setDouble(5, venta.getTotal());
            stmt.setString(6, venta.getFecha());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    venta.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Error al registrar la venta.", e);
        }
    }

    @Override
    public void modificar(Venta venta) throws DAOException {
        String sql = "UPDATE VENTAS SET ESPECTACULO_ID = ?, UBICACION_ID = ?, USUARIO_ID = ?, CANTIDAD = ?, TOTAL = ?, FECHA = ? WHERE ID = ?";
        try (Connection conn = DBManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, venta.getEspectaculo().getId());
            stmt.setInt(2, venta.getUbicacion().getId());
            stmt.setInt(3, venta.getVendedor().getId());
            stmt.setInt(4, venta.getCantidad());
            stmt.setDouble(5, venta.getTotal());
            stmt.setString(6, venta.getFecha());
            stmt.setInt(7, venta.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Error al modificar la venta.", e);
        }
    }

    @Override
    public void eliminar(int id) throws DAOException {
        String sql = "DELETE FROM VENTAS WHERE ID = ?";
        try (Connection conn = DBManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Error al eliminar la venta.", e);
        }
    }

    @Override
    public Venta buscarPorId(int id) throws DAOException {
        String sql = "SELECT ID, ESPECTACULO_ID, UBICACION_ID, USUARIO_ID, CANTIDAD, TOTAL, FECHA FROM VENTAS WHERE ID = ?";
        try (Connection conn = DBManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearVenta(rs);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Error al buscar venta por ID.", e);
        }
        return null;
    }

    @Override
    public List<Venta> obtenerTodos() throws DAOException {
        List<Venta> lista = new ArrayList<>();
        String sql = "SELECT ID, ESPECTACULO_ID, UBICACION_ID, USUARIO_ID, CANTIDAD, TOTAL, FECHA FROM VENTAS ORDER BY ID";
        try (Connection conn = DBManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapearVenta(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Error al listar ventas.", e);
        }
        return lista;
    }

    private Venta mapearVenta(ResultSet rs) throws SQLException, DAOException {
        Espectaculo esp = espectaculoDAO.buscarPorId(rs.getInt("ESPECTACULO_ID"));
        Ubicacion ubi = ubicacionDAO.buscarPorId(rs.getInt("UBICACION_ID"));
        Usuario usr = usuarioDAO.buscarPorId(rs.getInt("USUARIO_ID"));

        return new Venta(
                rs.getInt("ID"),
                esp,
                ubi,
                usr,
                rs.getInt("CANTIDAD"),
                rs.getDouble("TOTAL"),
                rs.getString("FECHA")
        );
    }
}