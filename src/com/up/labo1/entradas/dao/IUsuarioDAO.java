package com.up.labo1.entradas.dao;

import com.up.labo1.entradas.entidades.Usuario;
import java.util.List;

public interface IUsuarioDAO {
    void guardar(Usuario usuario) throws DAOException;
    void modificar(Usuario usuario) throws DAOException;
    void eliminar(int id) throws DAOException;
    Usuario buscarPorId(int id) throws DAOException;
    List<Usuario> obtenerTodos() throws DAOException;
}