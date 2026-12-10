package com.up.labo1.entradas.entidades;

public class Venta {
    private int id;
    private Espectaculo espectaculo;
    private Ubicacion ubicacion;
    private Usuario vendedor;
    private int cantidad;
    private double total;
    private String fecha;

    public Venta(int id, Espectaculo espectaculo, Ubicacion ubicacion, Usuario vendedor, int cantidad, double total, String fecha) {
        this.id = id;
        this.espectaculo = espectaculo;
        this.ubicacion = ubicacion;
        this.vendedor = vendedor;
        this.cantidad = cantidad;
        this.total = total;
        this.fecha = fecha;
    }

    public Venta(Espectaculo espectaculo, Ubicacion ubicacion, Usuario vendedor, int cantidad, double total, String fecha) {
        this(0, espectaculo, ubicacion, vendedor, cantidad, total, fecha);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Espectaculo getEspectaculo() { return espectaculo; }
    public void setEspectaculo(Espectaculo espectaculo) { this.espectaculo = espectaculo; }

    public Ubicacion getUbicacion() { return ubicacion; }
    public void setUbicacion(Ubicacion ubicacion) { this.ubicacion = ubicacion; }

    public Usuario getVendedor() { return vendedor; }
    public void setVendedor(Usuario vendedor) { this.vendedor = vendedor; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
}