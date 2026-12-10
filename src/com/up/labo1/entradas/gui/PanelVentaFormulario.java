package com.up.labo1.entradas.gui;

import com.up.labo1.entradas.entidades.Espectaculo;
import com.up.labo1.entradas.entidades.Ubicacion;
import com.up.labo1.entradas.entidades.Usuario;
import com.up.labo1.entradas.entidades.Venta;
import com.up.labo1.entradas.service.*;

import javax.swing.*;
import java.awt.*;

public class PanelVentaFormulario extends JPanel {
    private final PanelManager panelManager;
    private final VentaService ventaService = new VentaService();
    private final EspectaculoService espectaculoService = new EspectaculoService();
    private final UbicacionService ubicacionService = new UbicacionService();
    private final Venta ventaEnEdicion;
    private final Usuario vendedor; // quien registra la venta (usuario logueado, o el original si se edita)

    private JComboBox<Espectaculo> cmbEspectaculo;
    private JComboBox<Ubicacion> cmbUbicacion;
    private JTextField txtCantidad;
    private JTextField txtFecha;

    public PanelVentaFormulario(PanelManager panelManager, Venta ventaEnEdicion) {
        this.panelManager = panelManager;
        this.ventaEnEdicion = ventaEnEdicion;
        this.vendedor = (ventaEnEdicion != null) ? ventaEnEdicion.getVendedor() : panelManager.getUsuarioActual();
        armarPanel();
        cargarEspectaculos();
        if (ventaEnEdicion != null) {
            seleccionarEspectaculo(ventaEnEdicion.getEspectaculo().getId());
        }
        cargarUbicaciones();
        if (ventaEnEdicion != null) {
            seleccionarUbicacion(ventaEnEdicion.getUbicacion().getId());
            txtCantidad.setText(String.valueOf(ventaEnEdicion.getCantidad()));
            txtFecha.setText(ventaEnEdicion.getFecha());
        }
        // El listener se agrega al final para que no se dispare mientras se cargan los datos iniciales.
        // Cada vez que cambia el espectáculo, se muestran solo SUS ubicaciones.
        cmbEspectaculo.addActionListener(e -> cargarUbicaciones());
    }

    private void armarPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titulo = new JLabel(ventaEnEdicion == null ? "Registrar Nueva Venta" : "Modificar Venta");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        form.add(new JLabel("Espectáculo:"));
        cmbEspectaculo = new JComboBox<>();
        form.add(cmbEspectaculo);

        form.add(new JLabel("Ubicación / Sector:"));
        cmbUbicacion = new JComboBox<>();
        form.add(cmbUbicacion);

        form.add(new JLabel("Vendedor:"));
        form.add(new JLabel(vendedor != null ? vendedor.toString() : "-"));

        form.add(new JLabel("Cantidad de Entradas:"));
        txtCantidad = new JTextField();
        form.add(txtCantidad);

        form.add(new JLabel("Fecha de Venta (dd/MM/aaaa):"));
        txtFecha = new JTextField(FechaUtil.hoy());
        form.add(txtFecha);

        add(form, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnGuardar = new JButton("Confirmar Venta");
        JButton btnCancelar = new JButton("Cancelar");

        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> panelManager.mostrarPanelVentaLista());

        botones.add(btnGuardar);
        botones.add(btnCancelar);
        add(botones, BorderLayout.SOUTH);
    }

    private void cargarEspectaculos() {
        try {
            for (Espectaculo esp : espectaculoService.obtenerTodos()) {
                cmbEspectaculo.addItem(esp);
            }
        } catch (ServiceException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar espectáculos: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarUbicaciones() {
        cmbUbicacion.removeAllItems();
        Espectaculo esp = (Espectaculo) cmbEspectaculo.getSelectedItem();
        if (esp == null) {
            return;
        }
        try {
            for (Ubicacion ubi : ubicacionService.obtenerPorEspectaculo(esp.getId())) {
                cmbUbicacion.addItem(ubi);
            }
        } catch (ServiceException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar ubicaciones: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void seleccionarEspectaculo(int id) {
        for (int i = 0; i < cmbEspectaculo.getItemCount(); i++) {
            if (cmbEspectaculo.getItemAt(i).getId() == id) {
                cmbEspectaculo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void seleccionarUbicacion(int id) {
        for (int i = 0; i < cmbUbicacion.getItemCount(); i++) {
            if (cmbUbicacion.getItemAt(i).getId() == id) {
                cmbUbicacion.setSelectedIndex(i);
                return;
            }
        }
    }

    private void guardar() {
        try {
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            Espectaculo esp = (Espectaculo) cmbEspectaculo.getSelectedItem();
            Ubicacion ubi = (Ubicacion) cmbUbicacion.getSelectedItem();
            String fecha = txtFecha.getText().trim();

            Venta venta = new Venta(esp, ubi, vendedor, cantidad, 0.0, fecha);

            if (ventaEnEdicion == null) {
                ventaService.guardar(venta);
            } else {
                venta.setId(ventaEnEdicion.getId());
                ventaService.modificar(venta);
            }
            panelManager.mostrarPanelVentaLista();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser un número entero válido.", "Dato Inválido", JOptionPane.WARNING_MESSAGE);
        } catch (CapacidadExcedidaException | ServiceException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Operación Rechazada", JOptionPane.ERROR_MESSAGE);
        }
    }
}