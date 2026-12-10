/**
 * Define el contrato de persistencia para la entidad Ubicacion.
 * Desacopla QUÉ operaciones se hacen (guardar, modificar, listar, eliminar)
 * de CÓMO se hacen, permitiendo cambiar la base de datos sin afectar al resto del sistema.
 */
package com.up.labo1.entradas.dao;

import com.up.labo1.entradas.entidades.Ubicacion;
import java.util.List;

public interface IUbicacionDAO {
    void guardar(Ubicacion ubicacion) throws DAOException;
    void modificar(Ubicacion ubicacion) throws DAOException;
    void eliminar(Integer id) throws DAOException;
    Ubicacion buscarPorId(Integer id) throws DAOException;
    List<Ubicacion> obtenerTodos() throws DAOException;
    List<Ubicacion> obtenerPorEspectaculo(int espectaculoId) throws DAOException;
}