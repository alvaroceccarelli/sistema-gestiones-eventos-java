package com.up.labo1.entradas.gui;

import com.up.labo1.entradas.entidades.Espectaculo;
import com.up.labo1.entradas.service.EspectaculoService;
import com.up.labo1.entradas.service.ServiceException;

import javax.swing.*;
import java.awt.*;

public class PanelEspectaculoFormulario extends JPanel {
    private final PanelManager panelManager;
    private final EspectaculoService espectaculoService = new EspectaculoService();
    private final Espectaculo espectaculoEnEdicion;

    private JTextField txtNombre;
    private JTextField txtFecha;
    private JTextField txtLugar;

    public PanelEspectaculoFormulario(PanelManager panelManager, Espectaculo espectaculoEnEdicion) {
        this.panelManager = panelManager;
        this.espectaculoEnEdicion = espectaculoEnEdicion;
        armarPanel();
        if (espectaculoEnEdicion != null) {
            cargarDatos();
        }
    }

    private void armarPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titulo = new JLabel(espectaculoEnEdicion == null ? "Nuevo Espectáculo" : "Modificar Espectáculo");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.add(new JLabel("Nombre del Evento:"));
        txtNombre = new JTextField();
        form.add(txtNombre);

        form.add(new JLabel("Fecha (ej. 15/12/2026):"));
        txtFecha = new JTextField();
        form.add(txtFecha);

        form.add(new JLabel("Lugar / Estadio:"));
        txtLugar = new JTextField();
        form.add(txtLugar);

        add(form, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnGuardar = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");

        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> panelManager.mostrarPanelEspectaculoLista());

        botones.add(btnGuardar);
        botones.add(btnCancelar);
        add(botones, BorderLayout.SOUTH);
    }

    private void cargarDatos() {
        txtNombre.setText(espectaculoEnEdicion.getNombre());
        txtFecha.setText(espectaculoEnEdicion.getFecha());
        txtLugar.setText(espectaculoEnEdicion.getLugar());
    }

    private void guardar() {
        Espectaculo esp = new Espectaculo(txtNombre.getText(), txtFecha.getText(), txtLugar.getText());
        try {
            if (espectaculoEnEdicion == null) {
                espectaculoService.guardar(esp);
            } else {
                esp.setId(espectaculoEnEdicion.getId());
                espectaculoService.modificar(esp);
            }
            panelManager.mostrarPanelEspectaculoLista();
        } catch (ServiceException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Validación", JOptionPane.ERROR_MESSAGE);
        }
    }
}