package com.up.labo1.entradas.service;

import com.up.labo1.entradas.entidades.Espectaculo;

/**
 * Fila del reporte de ventas: cuántas entradas y cuánto dinero se vendió de un espectáculo.
 */
public class ResumenVentaEspectaculo {
    private final Espectaculo espectaculo;
    private int entradasVendidas;
    private double totalRecaudado;

    public ResumenVentaEspectaculo(Espectaculo espectaculo) {
        this.espectaculo = espectaculo;
    }

    public void agregar(int cantidad, double total) {
        this.entradasVendidas += cantidad;
        this.totalRecaudado += total;
    }

    public Espectaculo getEspectaculo() {
        return espectaculo;
    }

    public int getEntradasVendidas() {
        return entradasVendidas;
    }

    public double getTotalRecaudado() {
        return totalRecaudado;
    }
}