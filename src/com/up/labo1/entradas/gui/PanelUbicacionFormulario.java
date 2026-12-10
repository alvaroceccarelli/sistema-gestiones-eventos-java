/**
 * Pantalla (JPanel) que contiene las cajas de texto y botones.
 * Permite al administrador dar de alta o modificar una ubicación de un espectáculo y enviarla al Service.
 */
package com.up.labo1.entradas.gui;

import com.up.labo1.entradas.entidades.Espectaculo;
import com.up.labo1.entradas.entidades.Ubicacion;
import com.up.labo1.entradas.service.EspectaculoService;
import com.up.labo1.entradas.service.ServiceException;
import com.up.labo1.entradas.service.UbicacionService;

import javax.swing.*;
import java.awt.*;

public class PanelUbicacionFormulario extends JPanel {
    private final PanelManager panelManager;
    private final UbicacionService ubicacionService = new UbicacionService();
    private final EspectaculoService espectaculoService = new EspectaculoService();
    private final Ubicacion ubicacionEnEdicion;

    private JComboBox<Espectaculo> cmbEspectaculo;
    private JTextField txtNombre;
    private JTextField txtPrecio;
    private JTextField txtCapacidad;

    public PanelUbicacionFormulario(PanelManager panelManager, Ubicacion ubicacionEnEdicion) {
        this.panelManager = panelManager;
        this.ubicacionEnEdicion = ubicacionEnEdicion;
        armarPanel();
        cargarEspectaculos();
        if (ubicacionEnEdicion != null) {
            cargarDatos();
        }
    }

    private void armarPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titulo = new JLabel(ubicacionEnEdicion == null ? "Nueva Ubicación" : "Modificar Ubicación");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.add(new JLabel("Espectáculo / Estadio:"));
        cmbEspectaculo = new JComboBox<>();
        form.add(cmbEspectaculo);

        form.add(new JLabel("Nombre (ej. Platea, Campo, Palco):"));
        txtNombre = new JTextField();
        form.add(txtNombre);

        form.add(new JLabel("Precio por entrada ($):"));
        txtPrecio = new JTextField();
        form.add(txtPrecio);

        form.add(new JLabel("Capacidad máxima:"));
        txtCapacidad = new JTextField();
        form.add(txtCapacidad);

        add(form, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnGuardar = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");

        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> panelManager.mostrarPanelUbicacionLista());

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

    private void cargarDatos() {
        txtNombre.setText(ubicacionEnEdicion.getNombre());
        txtPrecio.setText(String.valueOf(ubicacionEnEdicion.getPrecio()));
        txtCapacidad.setText(String.valueOf(ubicacionEnEdicion.getCapacidadMaxima()));

        // Si es una ubicación vieja sin espectáculo, se deja sin seleccionar para obligar a elegir uno.
        cmbEspectaculo.setSelectedIndex(-1);
        if (ubicacionEnEdicion.getEspectaculo() != null) {
            for (int i = 0; i < cmbEspectaculo.getItemCount(); i++) {
                if (cmbEspectaculo.getItemAt(i).getId() == ubicacionEnEdicion.getEspectaculo().getId()) {
                    cmbEspectaculo.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void guardar() {
        try {
            Espectaculo espectaculo = (Espectaculo) cmbEspectaculo.getSelectedItem();
            String nombre = txtNombre.getText();
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            int capacidad = Integer.parseInt(txtCapacidad.getText().trim());

            if (ubicacionEnEdicion == null) {
                // Al crear, los asientos disponibles arrancan iguales a la capacidad.
                ubicacionService.guardar(new Ubicacion(espectaculo, nombre, precio, capacidad));
            } else {
                ubicacionEnEdicion.setEspectaculo(espectaculo);
                ubicacionEnEdicion.setNombre(nombre);
                ubicacionEnEdicion.setPrecio(precio);
                ubicacionEnEdicion.redefinirCapacidad(capacidad); // conserva las entradas ya vendidas
                ubicacionService.modificar(ubicacionEnEdicion);
            }
            panelManager.mostrarPanelUbicacionLista();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El precio y la capacidad deben ser números válidos.", "Error de formato", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException | ServiceException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Validación", JOptionPane.ERROR_MESSAGE);
        }
    }
}