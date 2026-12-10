/**
 * Actúa como intermediario entre la vista (GUI) y el acceso a datos (DAO).
 * Recibe peticiones de las pantallas, aplica las reglas de negocio y luego delega la persistencia al DAO.
 */
package com.up.labo1.entradas.service;

import com.up.labo1.entradas.dao.DAOException;
import com.up.labo1.entradas.dao.IUbicacionDAO;
import com.up.labo1.entradas.dao.UbicacionDAO;
import com.up.labo1.entradas.entidades.Ubicacion;

import java.util.List;

public class UbicacionService {
    private final IUbicacionDAO ubicacionDAO = new UbicacionDAO();

    public void guardar(Ubicacion ubicacion) throws ServiceException {
        validar(ubicacion);
        try {
            if (ubicacion.getId() == null) {
                ubicacionDAO.guardar(ubicacion);
            } else {
                ubicacionDAO.modificar(ubicacion);
            }
        } catch (DAOException e) {
            throw new ServiceException("Error al guardar o modificar la ubicación: " + e.getMessage(), e);
        }
    }

    public void modificar(Ubicacion ubicacion) throws ServiceException {
        validar(ubicacion);
        try {
            ubicacionDAO.modificar(ubicacion);
        } catch (DAOException e) {
            throw new ServiceException("Error al modificar la ubicación: " + e.getMessage(), e);
        }
    }

    public void eliminar(Integer id) throws ServiceException {
        try {
            ubicacionDAO.eliminar(id);
        } catch (DAOException e) {
            throw new ServiceException(e.getMessage(), e);
        }
    }

    public Ubicacion buscarPorId(Integer id) throws ServiceException {
        try {
            return ubicacionDAO.buscarPorId(id);
        } catch (DAOException e) {
            throw new ServiceException("Error al buscar la ubicación: " + e.getMessage(), e);
        }
    }

    public List<Ubicacion> obtenerTodos() throws ServiceException {
        try {
            return ubicacionDAO.obtenerTodos();
        } catch (DAOException e) {
            throw new ServiceException("Error al obtener las ubicaciones: " + e.getMessage(), e);
        }
    }

    public List<Ubicacion> obtenerPorEspectaculo(int espectaculoId) throws ServiceException {
        try {
            return ubicacionDAO.obtenerPorEspectaculo(espectaculoId);
        } catch (DAOException e) {
            throw new ServiceException("Error al obtener las ubicaciones del espectáculo: " + e.getMessage(), e);
        }
    }

    private void validar(Ubicacion u) throws ServiceException {
        if (u == null) {
            throw new ServiceException("La ubicación no puede ser nula.");
        }
        if (u.getEspectaculo() == null) {
            throw new ServiceException("Debe seleccionar el espectáculo al que pertenece la ubicación (cree uno primero si no hay ninguno).");
        }
        if (u.getNombre() == null || u.getNombre().trim().isEmpty()) {
            throw new ServiceException("El nombre de la ubicación es obligatorio.");
        }
        if (u.getPrecio() < 0) {
            throw new ServiceException("El precio no puede ser negativo.");
        }
        if (u.getCapacidadMaxima() <= 0) {
            throw new ServiceException("La capacidad máxima debe ser mayor a cero.");
        }
        if (u.getAsientosDisponibles() < 0 || u.getAsientosDisponibles() > u.getCapacidadMaxima()) {
            throw new ServiceException("Los asientos disponibles deben estar entre 0 y la capacidad máxima.");
        }
    }
}