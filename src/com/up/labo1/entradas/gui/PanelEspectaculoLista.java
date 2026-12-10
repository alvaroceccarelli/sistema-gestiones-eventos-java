package com.up.labo1.entradas.gui;

import com.up.labo1.entradas.entidades.Espectaculo;
import com.up.labo1.entradas.service.EspectaculoService;
import com.up.labo1.entradas.service.ServiceException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelEspectaculoLista extends JPanel {
    private final PanelManager panelManager;
    private final EspectaculoService espectaculoService = new EspectaculoService();
    private JTable tabla;
    private DefaultTableModel modeloTabla;

    public PanelEspectaculoLista(PanelManager panelManager) {
        this.panelManager = panelManager;
        armarPanel();
        cargarTabla();
    }

    private void armarPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Gestión de Espectáculos");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        add(titulo, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(new Object[]{"ID", "Nombre", "Fecha", "Lugar / Estadio"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnNuevo = new JButton("Nuevo Espectáculo");
        JButton btnModificar = new JButton("Modificar");
        JButton btnEliminar = new JButton("Eliminar");

        btnNuevo.addActionListener(e -> panelManager.mostrarPanelEspectaculoFormulario(null));

        btnModificar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(this, "Seleccione un espectáculo de la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) modeloTabla.getValueAt(fila, 0);
            try {
                Espectaculo esp = espectaculoService.buscarPorId(id);
                panelManager.mostrarPanelEspectaculoFormulario(esp);
            } catch (ServiceException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnEliminar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(this, "Seleccione un espectáculo de la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) modeloTabla.getValueAt(fila, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar el espectáculo seleccionado?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    espectaculoService.eliminar(id);
                    cargarTabla();
                } catch (ServiceException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al eliminar", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        panelBotones.add(btnNuevo);
        panelBotones.add(btnModificar);
        panelBotones.add(btnEliminar);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        try {
            List<Espectaculo> lista = espectaculoService.obtenerTodos();
            for (Espectaculo esp : lista) {
                modeloTabla.addRow(new Object[]{
                        esp.getId(),
                        esp.getNombre(),
                        esp.getFecha(),
                        esp.getLugar()
                });
            }
        } catch (ServiceException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error al cargar espectáculos", JOptionPane.ERROR_MESSAGE);
        }
    }
}