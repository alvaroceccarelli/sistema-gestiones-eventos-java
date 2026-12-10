package com.up.labo1.entradas.entidades;

import java.util.ArrayList;
import java.util.List;

public class Espectaculo {
    private int id;
    private String nombre;
    private String fecha;
    private String lugar;
    private List<Ubicacion> ubicaciones;

    public Espectaculo(int id, String nombre, String fecha, String lugar) {
        this.id = id;
        this.nombre = nombre;
        this.fecha = fecha;
        this.lugar = lugar;
        this.ubicaciones = new ArrayList<>();
    }

    public Espectaculo(String nombre, String fecha, String lugar) {
        this(0, nombre, fecha, lugar);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getLugar() { return lugar; }
    public void setLugar(String lugar) { this.lugar = lugar; }

    public List<Ubicacion> getUbicaciones() { return ubicaciones; }

    public void agregarUbicacion(Ubicacion ubicacion) {
        this.ubicaciones.add(ubicacion);
    }

    @Override
    public String toString() {
        return nombre + " (" + fecha + " - " + lugar + ")";
    }
}