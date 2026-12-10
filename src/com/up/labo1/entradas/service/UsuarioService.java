package com.up.labo1.entradas.service;

import com.up.labo1.entradas.dao.DAOException;
import com.up.labo1.entradas.dao.IUsuarioDAO;
import com.up.labo1.entradas.dao.UsuarioDAO;
import com.up.labo1.entradas.entidades.Administrador;
import com.up.labo1.entradas.entidades.Usuario;

import java.util.List;

public class UsuarioService {
    public static final String EMAIL_ADMIN_INICIAL = "admin@entradas.com";

    private final IUsuarioDAO usuarioDAO = new UsuarioDAO();

    public void guardar(Usuario usuario) throws ServiceException {
        validar(usuario);
        try {
            usuarioDAO.guardar(usuario);
        } catch (DAOException e) {
            throw new ServiceException(e.getMessage(), e);
        }
    }

    public void modificar(Usuario usuario) throws ServiceException {
        validar(usuario);
        try {
            usuarioDAO.modificar(usuario);
        } catch (DAOException e) {
            throw new ServiceException(e.getMessage(), e);
        }
    }

    public void eliminar(int id) throws ServiceException {
        try {
            usuarioDAO.eliminar(id);
        } catch (DAOException e) {
            throw new ServiceException(e.getMessage(), e);
        }
    }

    public Usuario buscarPorId(int id) throws ServiceException {
        try {
            return usuarioDAO.buscarPorId(id);
        } catch (DAOException e) {
            throw new ServiceException(e.getMessage(), e);
        }
    }

    public List<Usuario> obtenerTodos() throws ServiceException {
        try {
            return usuarioDAO.obtenerTodos();
        } catch (DAOException e) {
            throw new ServiceException(e.getMessage(), e);
        }
    }

    /**
     * Inicio de sesión: busca el usuario por su email.
     */
    public Usuario autenticar(String email) throws ServiceException {
        if (email == null || email.trim().isEmpty()) {
            throw new ServiceException("Ingrese su email para iniciar sesión.");
        }
        for (Usuario u : obtenerTodos()) {
            if (u.getEmail().trim().equalsIgnoreCase(email.trim())) {
                return u;
            }
        }
        throw new ServiceException("No existe un usuario con el email '" + email.trim() + "'.");
    }

    /**
     * Si el sistema no tiene ningún administrador (primer uso), crea uno inicial
     * para poder ingresar y empezar a cargar datos.
     */
    public void crearAdministradorInicialSiNoExiste() throws ServiceException {
        for (Usuario u : obtenerTodos()) {
            if (u.puedeGestionarEventos()) {
                return;
            }
        }
        guardar(new Administrador("Administrador", EMAIL_ADMIN_INICIAL));
    }

    private void validar(Usuario u) throws ServiceException {
        if (u == null) {
            throw new ServiceException("El usuario no puede ser nulo.");
        }
        if (u.getNombre() == null || u.getNombre().trim().isEmpty()) {
            throw new ServiceException("El nombre del usuario es obligatorio.");
        }
        if (u.getEmail() == null || !u.getEmail().contains("@")) {
            throw new ServiceException("Ingrese un email válido (debe contener '@').");
        }
        // El email se usa para iniciar sesión, por eso no puede repetirse.
        for (Usuario otro : obtenerTodos()) {
            if (otro.getId() != u.getId() && otro.getEmail().trim().equalsIgnoreCase(u.getEmail().trim())) {
                throw new ServiceException("Ya existe un usuario con ese email.");
            }
        }
    }
}