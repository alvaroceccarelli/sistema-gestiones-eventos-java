package com.up.labo1.entradas.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Centraliza el manejo de fechas del sistema (formato dd/MM/aaaa) para no repetir
 * la lógica de validación en cada servicio y cada pantalla.
 */
public final class FechaUtil {

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private FechaUtil() {
    }

    public static LocalDate parsear(String texto) throws ServiceException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ServiceException("La fecha es obligatoria (formato dd/MM/aaaa).");
        }
        try {
            return LocalDate.parse(texto.trim(), FORMATO);
        } catch (DateTimeParseException e) {
            throw new ServiceException("Fecha inválida: '" + texto.trim() + "'. Use el formato dd/MM/aaaa (ej. 15/12/2026).", e);
        }
    }

    public static String formatear(LocalDate fecha) {
        return fecha.format(FORMATO);
    }

    public static String hoy() {
        return formatear(LocalDate.now());
    }
}