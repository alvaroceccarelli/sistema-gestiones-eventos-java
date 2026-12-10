package com.up.labo1.entradas.gui;

import com.up.labo1.entradas.entidades.Ubicacion;
import com.up.labo1.entradas.service.ServiceException;
import com.up.labo1.entradas.service.UbicacionService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelUbicacionLista extends JPanel {
    private final PanelManager panelManager;
    private final UbicacionService ubicacionService = new UbicacionService();
    private JTable tabla;
    private DefaultTableModel modeloTabla;

    public PanelUbicacionLista(PanelManager panelManager) {
        this.panelManager = panelManager;
        armarPanel();
        cargarTabla();
    }

    private void armarPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Ubicaciones de cada Espectáculo");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        add(titulo, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(new Object[]{"ID", "Espectáculo", "Nombre", "Precio ($)", "Capacidad Máx.", "Asientos Disponibles"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnNueva = new JButton("Nueva Ubicación");
        JButton btnModificar = new JButton("Modificar");
        JButton btnEliminar = new JButton("Eliminar");

        btnNueva.addActionListener(e -> panelManager.mostrarPanelUbicacionFormulario(null));

        btnModificar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(this, "Seleccione una ubicación de la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) modeloTabla.getValueAt(fila, 0);
            try {
                Ubicacion u = ubicacionService.buscarPorId(id);
                panelManager.mostrarPanelUbicacionFormulario(u);
            } catch (ServiceException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnEliminar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(this, "Seleccione una ubicación de la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) modeloTabla.getValueAt(fila, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar la ubicación seleccionada?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    ubicacionService.eliminar(id);
                    cargarTabla();
                } catch (ServiceException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al eliminar", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        panelBotones.add(btnNueva);
        panelBotones.add(btnModificar);
        panelBotones.add(btnEliminar);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        try {
            List<Ubicacion> lista = ubicacionService.obtenerTodos();
            for (Ubicacion u : lista) {
                modeloTabla.addRow(new Object[]{
                        u.getId(),
                        u.getEspectaculo() != null ? u.getEspectaculo().getNombre() : "(sin espectáculo)",
                        u.getNombre(),
                        u.getPrecio(),
                        u.getCapacidadMaxima(),
                        u.getAsientosDisponibles()
                });
            }
        } catch (ServiceException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error al cargar ubicaciones", JOptionPane.ERROR_MESSAGE);
        }
    }
}