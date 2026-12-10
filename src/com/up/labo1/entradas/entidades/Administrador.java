package com.up.labo1.entradas.entidades;

public class Administrador extends Usuario {
    public Administrador(int id, String nombre, String email) {
        super(id, nombre, email);
    }

    public Administrador(String nombre, String email) {
        super(nombre, email);
    }

    @Override
    public String getRol() {
        return "Administrador";
    }

    @Override
    public boolean puedeGestionarEventos() {
        return true;
    }
}