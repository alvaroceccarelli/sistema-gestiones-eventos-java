package com.up.labo1.entradas.entidades;

public class Vendedor extends Usuario {
    public Vendedor(int id, String nombre, String email) {
        super(id, nombre, email);
    }

    public Vendedor(String nombre, String email) {
        super(nombre, email);
    }

    @Override
    public String getRol() {
        return "Vendedor";
    }

    @Override
    public boolean puedeGestionarEventos() {
        return false;
    }
}