package com.up.labo1.entradas.service;

import com.up.labo1.entradas.dao.DAOException;
import com.up.labo1.entradas.dao.EspectaculoDAO;
import com.up.labo1.entradas.dao.IEspectaculoDAO;
import com.up.labo1.entradas.entidades.Espectaculo;

import java.util.List;

public class EspectaculoService {
    private final IEspectaculoDAO espectaculoDAO = new EspectaculoDAO();

    public void guardar(Espectaculo espectaculo) throws ServiceException {
        validar(espectaculo);
        try {
            espectaculoDAO.guardar(espectaculo);
        } catch (DAOException e) {
            throw new ServiceException(e.getMessage(), e);
        }
    }

    public void modificar(Espectaculo espectaculo) throws ServiceException {
        validar(espectaculo);
        try {
            espectaculoDAO.modificar(espectaculo);
        } catch (DAOException e) {
            throw new ServiceException(e.getMessage(), e);
        }
    }

    public void eliminar(int id) throws ServiceException {
        try {
            espectaculoDAO.eliminar(id);
        } catch (DAOException e) {
            throw new ServiceException("No se puede eliminar el espectáculo: tiene ubicaciones o ventas asociadas.", e);
        }
    }

    public Espectaculo buscarPorId(int id) throws ServiceException {
        try {
            return espectaculoDAO.buscarPorId(id);
        } catch (DAOException e) {
            throw new ServiceException(e.getMessage(), e);
        }
    }

    public List<Espectaculo> obtenerTodos() throws ServiceException {
        try {
            return espectaculoDAO.obtenerTodos();
        } catch (DAOException e) {
            throw new ServiceException(e.getMessage(), e);
        }
    }

    private void validar(Espectaculo esp) throws ServiceException {
        if (esp == null) {
            throw new ServiceException("El espectáculo no puede ser nulo.");
        }
        if (esp.getNombre() == null || esp.getNombre().trim().isEmpty()) {
            throw new ServiceException("El nombre del espectáculo es obligatorio.");
        }
        FechaUtil.parsear(esp.getFecha()); // valida que exista y tenga formato dd/MM/aaaa
        if (esp.getLugar() == null || esp.getLugar().trim().isEmpty()) {
            throw new ServiceException("El lugar/estadio es obligatorio.");
        }
    }
}