/**
 * Maneja el JFrame principal y se encarga de instanciar y alternar entre los distintos paneles (pantallas).
 * Permite que las pantallas no se conozcan entre sí, pidiéndole al Manager que navegue de una a otra.
 * También guarda el usuario que inició sesión y arma el menú según su rol:
 * el administrador accede a todo y el vendedor solo registra ventas.
 */
package com.up.labo1.entradas.gui;

import com.up.labo1.entradas.entidades.*;

import javax.swing.*;

public class PanelManager {
    private JFrame frame;
    private Usuario usuarioActual;

    public void armarManager() {
        frame = new JFrame("Sistema de Gestión de Entradas");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 500);
        frame.setLocationRelativeTo(null);

        mostrarPanelLogin();
        frame.setVisible(true);
    }

    // --- Sesión ---
    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public boolean esAdministrador() {
        return usuarioActual != null && usuarioActual.puedeGestionarEventos();
    }

    public void iniciarSesion(Usuario usuario) {
        this.usuarioActual = usuario;
        frame.setTitle("Sistema de Gestión de Entradas - " + usuario.getNombre() + " [" + usuario.getRol() + "]");
        frame.setJMenuBar(crearBarraMenu());
        if (esAdministrador()) {
            mostrarPanelEspectaculoLista();
        } else {
            mostrarPanelVentaLista();
        }
    }

    public void cerrarSesion() {
        this.usuarioActual = null;
        frame.setTitle("Sistema de Gestión de Entradas");
        frame.setJMenuBar(null);
        mostrarPanelLogin();
    }

    public void mostrarPanelLogin() {
        cambiarPanel(new PanelLogin(this));
    }

    // --- Menú según el rol ---
    private JMenuBar crearBarraMenu() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menuModulos = new JMenu("Módulos del Sistema");

        if (esAdministrador()) {
            JMenuItem itemEspectaculos = new JMenuItem("1. Espectáculos");
            JMenuItem itemUbicaciones = new JMenuItem("2. Ubicaciones");
            JMenuItem itemUsuarios = new JMenuItem("3. Usuarios (Admin / Vendedor)");
            itemEspectaculos.addActionListener(e -> mostrarPanelEspectaculoLista());
            itemUbicaciones.addActionListener(e -> mostrarPanelUbicacionLista());
            itemUsuarios.addActionListener(e -> mostrarPanelUsuarioLista());
            menuModulos.add(itemEspectaculos);
            menuModulos.add(itemUbicaciones);
            menuModulos.add(itemUsuarios);
            menuModulos.addSeparator();
        }

        JMenuItem itemVentas = new JMenuItem("Ventas de Entradas");
        itemVentas.addActionListener(e -> mostrarPanelVentaLista());
        menuModulos.add(itemVentas);

        if (esAdministrador()) {
            JMenuItem itemReporte = new JMenuItem("Reporte de Ventas");
            itemReporte.addActionListener(e -> mostrarPanelReporteVentas());
            menuModulos.add(itemReporte);
        }
        menuBar.add(menuModulos);

        JMenu menuSesion = new JMenu("Sesión");
        JMenuItem itemCerrar = new JMenuItem("Cerrar sesión (" + usuarioActual.getNombre() + ")");
        itemCerrar.addActionListener(e -> cerrarSesion());
        menuSesion.add(itemCerrar);
        menuBar.add(menuSesion);

        return menuBar;
    }

    private void cambiarPanel(JPanel nuevoPanel) {
        frame.getContentPane().removeAll();
        frame.getContentPane().add(nuevoPanel);
        frame.revalidate();
        frame.repaint();
    }

    // Defensa extra: aunque el menú ya oculta las opciones, se vuelve a verificar el permiso al navegar.
    private boolean requiereAdministrador() {
        if (!esAdministrador()) {
            JOptionPane.showMessageDialog(frame, "Esta sección es solo para administradores.", "Acceso denegado", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    // --- Navegación Espectáculos ---
    public void mostrarPanelEspectaculoLista() {
        if (!requiereAdministrador()) return;
        cambiarPanel(new PanelEspectaculoLista(this));
    }

    public void mostrarPanelEspectaculoFormulario(Espectaculo espectaculo) {
        if (!requiereAdministrador()) return;
        cambiarPanel(new PanelEspectaculoFormulario(this, espectaculo));
    }

    // --- Navegación Ubicaciones ---
    public void mostrarPanelUbicacionLista() {
        if (!requiereAdministrador()) return;
        cambiarPanel(new PanelUbicacionLista(this));
    }

    public void mostrarPanelUbicacionFormulario(Ubicacion ubicacion) {
        if (!requiereAdministrador()) return;
        cambiarPanel(new PanelUbicacionFormulario(this, ubicacion));
    }

    // --- Navegación Usuarios ---
    public void mostrarPanelUsuarioLista() {
        if (!requiereAdministrador()) return;
        cambiarPanel(new PanelUsuarioLista(this));
    }

    public void mostrarPanelUsuarioFormulario(Usuario usuario) {
        if (!requiereAdministrador()) return;
        cambiarPanel(new PanelUsuarioFormulario(this, usuario));
    }

    // --- Navegación Ventas (administradores y vendedores) ---
    public void mostrarPanelVentaLista() {
        cambiarPanel(new PanelVentaLista(this));
    }

    public void mostrarPanelVentaFormulario(Venta venta) {
        cambiarPanel(new PanelVentaFormulario(this, venta));
    }

    // --- Reporte ---
    public void mostrarPanelReporteVentas() {
        if (!requiereAdministrador()) return;
        cambiarPanel(new PanelReporteVentas());
    }
}