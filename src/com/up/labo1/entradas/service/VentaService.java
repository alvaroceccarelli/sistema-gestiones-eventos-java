package com.up.labo1.entradas.service;

import com.up.labo1.entradas.dao.*;
import com.up.labo1.entradas.entidades.Espectaculo;
import com.up.labo1.entradas.entidades.Ubicacion;
import com.up.labo1.entradas.entidades.Venta;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VentaService {
    private final IVentaDAO ventaDAO = new VentaDAO();
    private final IUbicacionDAO ubicacionDAO = new UbicacionDAO();

    public void guardar(Venta venta) throws ServiceException, CapacidadExcedidaException {
        validar(venta);
        try {
            Ubicacion ubicacionActual = ubicacionDAO.buscarPorId(venta.getUbicacion().getId());
            verificarUbicacion(ubicacionActual, venta.getEspectaculo());

            // Regla de negocio: ocupa asientos y lanza CapacidadExcedidaException si no hay stock
            ubicacionActual.ocuparAsientos(venta.getCantidad());
            venta.setTotal(venta.getCantidad() * ubicacionActual.getPrecio());

            ventaDAO.guardar(venta);
            ubicacionDAO.modificar(ubicacionActual);
        } catch (DAOException e) {
            throw new ServiceException(e.getMessage(), e);
        }
    }

    public void modificar(Venta ventaEditada) throws ServiceException, CapacidadExcedidaException {
        validar(ventaEditada);
        try {
            Venta ventaAnterior = ventaDAO.buscarPorId(ventaEditada.getId());
            if (ventaAnterior == null) {
                throw new ServiceException("No se encontró la venta a modificar.");
            }

            Ubicacion ubiAnterior = ubicacionDAO.buscarPorId(ventaAnterior.getUbicacion().getId());
            if (ubiAnterior == null) {
                throw new ServiceException("La ubicación original de la venta ya no existe.");
            }
            boolean mismaUbicacion = ubiAnterior.getId().equals(ventaEditada.getUbicacion().getId());
            Ubicacion ubiNueva = mismaUbicacion ? ubiAnterior : ubicacionDAO.buscarPorId(ventaEditada.getUbicacion().getId());
            verificarUbicacion(ubiNueva, ventaEditada.getEspectaculo());

            // Primero se calcula TODO en memoria: si no hay capacidad, se lanza la excepción
            // antes de haber tocado la base de datos (así no quedan asientos inconsistentes).
            ubiAnterior.liberarAsientos(ventaAnterior.getCantidad());
            ubiNueva.ocuparAsientos(ventaEditada.getCantidad());
            ventaEditada.setTotal(ventaEditada.getCantidad() * ubiNueva.getPrecio());

            // Recién ahora se persiste.
            ventaDAO.modificar(ventaEditada);
            ubicacionDAO.modificar(ubiAnterior);
            if (!mismaUbicacion) {
                ubicacionDAO.modificar(ubiNueva);
            }
        } catch (DAOException e) {
            throw new ServiceException(e.getMessage(), e);
        }
    }

    public void eliminar(int id) throws ServiceException {
        try {
            Venta venta = ventaDAO.buscarPorId(id);
            if (venta != null && venta.getUbicacion() != null) {
                Ubicacion ubi = ubicacionDAO.buscarPorId(venta.getUbicacion().getId());
                if (ubi != null) {
                    ubi.liberarAsientos(venta.getCantidad());
                    ubicacionDAO.modificar(ubi);
                }
            }
            ventaDAO.eliminar(id);
        } catch (DAOException e) {
            throw new ServiceException(e.getMessage(), e);
        }
    }

    public Venta buscarPorId(int id) throws ServiceException {
        try {
            return ventaDAO.buscarPorId(id);
        } catch (DAOException e) {
            throw new ServiceException(e.getMessage(), e);
        }
    }

    public List<Venta> obtenerTodos() throws ServiceException {
        try {
            return ventaDAO.obtenerTodos();
        } catch (DAOException e) {
            throw new ServiceException(e.getMessage(), e);
        }
    }

    /**
     * Reporte: cuánto se vendió por espectáculo entre dos fechas (ambas inclusive).
     */
    public List<ResumenVentaEspectaculo> reporteVentasPorEspectaculo(LocalDate desde, LocalDate hasta) throws ServiceException {
        if (desde == null || hasta == null) {
            throw new ServiceException("Debe indicar la fecha desde y la fecha hasta.");
        }
        if (hasta.isBefore(desde)) {
            throw new ServiceException("La fecha 'hasta' no puede ser anterior a la fecha 'desde'.");
        }

        Map<Integer, ResumenVentaEspectaculo> resumenes = new LinkedHashMap<>();
        for (Venta v : obtenerTodos()) {
            LocalDate fechaVenta;
            try {
                fechaVenta = FechaUtil.parsear(v.getFecha());
            } catch (ServiceException e) {
                continue; // ventas viejas con fecha mal cargada no entran en el reporte
            }
            if (fechaVenta.isBefore(desde) || fechaVenta.isAfter(hasta)) {
                continue;
            }
            Espectaculo esp = v.getEspectaculo();
            resumenes.computeIfAbsent(esp.getId(), id -> new ResumenVentaEspectaculo(esp))
                    .agregar(v.getCantidad(), v.getTotal());
        }
        return new ArrayList<>(resumenes.values());
    }

    // La ubicación elegida tiene que existir y pertenecer al espectáculo de la venta.
    private void verificarUbicacion(Ubicacion ubicacion, Espectaculo espectaculo) throws ServiceException {
        if (ubicacion == null) {
            throw new ServiceException("La ubicación seleccionada no existe.");
        }
        if (ubicacion.getEspectaculo() == null || ubicacion.getEspectaculo().getId() != espectaculo.getId()) {
            throw new ServiceException("La ubicación '" + ubicacion.getNombre() + "' no pertenece al espectáculo seleccionado.");
        }
    }

    private void validar(Venta v) throws ServiceException {
        if (v == null) {
            throw new ServiceException("La venta no puede ser nula.");
        }
        if (v.getEspectaculo() == null) {
            throw new ServiceException("Debe seleccionar un espectáculo.");
        }
        if (v.getUbicacion() == null) {
            throw new ServiceException("Debe seleccionar una ubicación (el espectáculo debe tener al menos una).");
        }
        if (v.getVendedor() == null) {
            throw new ServiceException("Debe haber un usuario vendedor asociado a la venta.");
        }
        if (v.getCantidad() <= 0) {
            throw new ServiceException("La cantidad de entradas debe ser mayor a 0.");
        }
        FechaUtil.parsear(v.getFecha()); // valida que exista y tenga formato dd/MM/aaaa
    }
}