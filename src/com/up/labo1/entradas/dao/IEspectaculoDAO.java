package com.up.labo1.entradas.dao;

import com.up.labo1.entradas.entidades.Espectaculo;
import java.util.List;

public interface IEspectaculoDAO {
    void guardar(Espectaculo espectaculo) throws DAOException;
    void modificar(Espectaculo espectaculo) throws DAOException;
    void eliminar(int id) throws DAOException;
    Espectaculo buscarPorId(int id) throws DAOException;
    List<Espectaculo> obtenerTodos() throws DAOException;
}