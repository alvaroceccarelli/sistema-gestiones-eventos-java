package com.up.labo1.entradas.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBManager {
    private static final String URL = "jdbc:h2:~/test_entradas;AUTO_SERVER=TRUE";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Crea todas las tablas del sistema (si no existen) en el orden correcto de dependencias:
     * USUARIOS -> ESPECTACULOS -> UBICACIONES (pertenece a un espectáculo) -> VENTAS.
     * Se llama UNA sola vez al iniciar la aplicación.
     */
    public static void crearTablas() throws DAOException {
        String sqlUsuarios = "CREATE TABLE IF NOT EXISTS USUARIOS (" +
                "ID INT AUTO_INCREMENT PRIMARY KEY, " +
                "NOMBRE VARCHAR(255) NOT NULL, " +
                "EMAIL VARCHAR(255) NOT NULL, " +
                "ROL VARCHAR(50) NOT NULL)";

        String sqlEspectaculos = "CREATE TABLE IF NOT EXISTS ESPECTACULOS (" +
                "ID INT AUTO_INCREMENT PRIMARY KEY, " +
                "NOMBRE VARCHAR(255) NOT NULL, " +
                "FECHA VARCHAR(50) NOT NULL, " +
                "LUGAR VARCHAR(255) NOT NULL)";

        String sqlUbicaciones = "CREATE TABLE IF NOT EXISTS UBICACIONES (" +
                "ID INT AUTO_INCREMENT PRIMARY KEY, " +
                "ESPECTACULO_ID INT, " +
                "NOMBRE VARCHAR(255) NOT NULL, " +
                "PRECIO DOUBLE NOT NULL, " +
                "CAPACIDAD_MAXIMA INT NOT NULL, " +
                "ASIENTOS_DISPONIBLES INT NOT NULL)";

        // Migración: si la tabla UBICACIONES ya existía de una versión anterior (sin espectáculo), se le agrega la columna.
        String sqlMigrarColumna = "ALTER TABLE UBICACIONES ADD COLUMN IF NOT EXISTS ESPECTACULO_ID INT";
        String sqlMigrarFK = "ALTER TABLE UBICACIONES ADD CONSTRAINT IF NOT EXISTS FK_UBICACION_ESPECTACULO " +
                "FOREIGN KEY (ESPECTACULO_ID) REFERENCES ESPECTACULOS(ID)";

        String sqlVentas = "CREATE TABLE IF NOT EXISTS VENTAS (" +
                "ID INT AUTO_INCREMENT PRIMARY KEY, " +
                "ESPECTACULO_ID INT NOT NULL, " +
                "UBICACION_ID INT NOT NULL, " +
                "USUARIO_ID INT NOT NULL, " +
                "CANTIDAD INT NOT NULL, " +
                "TOTAL DOUBLE NOT NULL, " +
                "FECHA VARCHAR(50) NOT NULL, " +
                "FOREIGN KEY (ESPECTACULO_ID) REFERENCES ESPECTACULOS(ID), " +
                "FOREIGN KEY (UBICACION_ID) REFERENCES UBICACIONES(ID), " +
                "FOREIGN KEY (USUARIO_ID) REFERENCES USUARIOS(ID))";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sqlUsuarios);
            stmt.execute(sqlEspectaculos);
            stmt.execute(sqlUbicaciones);
            stmt.execute(sqlMigrarColumna);
            stmt.execute(sqlMigrarFK);
            stmt.execute(sqlVentas);
        } catch (SQLException e) {
            throw new DAOException("Error al crear las tablas en H2: " + e.getMessage(), e);
        }
    }
}