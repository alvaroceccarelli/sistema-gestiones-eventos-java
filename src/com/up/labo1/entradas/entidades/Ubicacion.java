package com.up.labo1.entradas.entidades;

import com.up.labo1.entradas.service.CapacidadExcedidaException;

public class Ubicacion {
    private Integer id;
    private Espectaculo espectaculo; // Espectáculo (estadio) al que pertenece esta ubicación
    private String nombre;
    private double precio;
    private int capacidadMaxima;
    private int asientosDisponibles;

    public Ubicacion() {
    }

    // Constructor sin ID (usado al crear una nueva ubicación desde la interfaz)
    public Ubicacion(Espectaculo espectaculo, String nombre, double precio, int capacidadMaxima) {
        this.espectaculo = espectaculo;
        this.nombre = nombre;
        this.precio = precio;
        this.capacidadMaxima = capacidadMaxima;
        this.asientosDisponibles = capacidadMaxima;
    }

    // Constructor completo con ID (usado por el DAO para reconstruir datos de H2)
    public Ubicacion(Integer id, Espectaculo espectaculo, String nombre, double precio, int capacidadMaxima, int asientosDisponibles) {
        this.id = id;
        this.espectaculo = espectaculo;
        this.nombre = nombre;
        this.precio = precio;
        this.capacidadMaxima = capacidadMaxima;
        this.asientosDisponibles = asientosDisponibles;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Espectaculo getEspectaculo() {
        return espectaculo;
    }

    public void setEspectaculo(Espectaculo espectaculo) {
        this.espectaculo = espectaculo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getCapacidadMaxima() {
        return capacidadMaxima;
    }

    public void setCapacidadMaxima(int capacidadMaxima) {
        this.capacidadMaxima = capacidadMaxima;
    }

    public int getAsientosDisponibles() {
        return asientosDisponibles;
    }

    public void setAsientosDisponibles(int asientosDisponibles) {
        this.asientosDisponibles = asientosDisponibles;
    }

    public int getEntradasVendidas() {
        return capacidadMaxima - asientosDisponibles;
    }

    /**
     * Cambia la capacidad máxima conservando las entradas ya vendidas.
     * No permite una capacidad menor a lo que ya se vendió.
     */
    public void redefinirCapacidad(int nuevaCapacidad) {
        int vendidas = getEntradasVendidas();
        if (nuevaCapacidad < vendidas) {
            throw new IllegalArgumentException("La capacidad no puede ser menor a las entradas ya vendidas (" + vendidas + ").");
        }
        this.capacidadMaxima = nuevaCapacidad;
        this.asientosDisponibles = nuevaCapacidad - vendidas;
    }

    public void ocuparAsientos(int cantidad) throws CapacidadExcedidaException {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad de asientos a vender debe ser mayor a cero.");
        }
        if (cantidad > this.asientosDisponibles) {
            throw new CapacidadExcedidaException("Operación rechazada: Solo quedan " + this.asientosDisponibles + " lugares en " + this.nombre);
        }
        this.asientosDisponibles -= cantidad;
    }

    public void liberarAsientos(int cantidad) {
        if (cantidad > 0) {
            this.asientosDisponibles = Math.min(this.capacidadMaxima, this.asientosDisponibles + cantidad);
        }
    }

    @Override
    public String toString() {
        return nombre + " - $" + precio + " (Disp: " + asientosDisponibles + "/" + capacidadMaxima + ")";
    }
}