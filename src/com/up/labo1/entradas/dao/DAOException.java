/**
 * Captura los errores nativos de la base de datos (como SQLException) y los envuelve.
 * Esto evita que las capas superiores se enteren de que estamos usando SQL, respetando el diseño en capas.
 */
package com.up.labo1.entradas.dao;

public class DAOException extends Exception {
    public DAOException(String mensaje) {
        super(mensaje);
    }

    public DAOException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}