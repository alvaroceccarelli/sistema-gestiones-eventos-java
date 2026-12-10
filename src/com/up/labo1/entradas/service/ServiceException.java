/**
 * Excepciones de Negocio: ServiceException y CapacidadExcedidaException.
 * 'ServiceException' ataja los errores del DAO para enviarlos a la vista.
 * 'CapacidadExcedidaException' es una regla de negocio pura para impedir ventas sin asientos disponibles.
 */
package com.up.labo1.entradas.service;

public class ServiceException extends Exception {
    public ServiceException(String mensaje) {
        super(mensaje);
    }

    public ServiceException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}