package com.up.labo1.entradas.dao;

import com.up.labo1.entradas.entidades.Venta;
import java.util.List;

public interface IVentaDAO {
    void guardar(Venta venta) throws DAOException;
    void modificar(Venta venta) throws DAOException;
    void eliminar(int id) throws DAOException;
    Venta buscarPorId(int id) throws DAOException;
    List<Venta> obtenerTodos() throws DAOException;
}