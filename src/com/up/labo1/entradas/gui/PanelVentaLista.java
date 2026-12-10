package com.up.labo1.entradas.gui;

import com.up.labo1.entradas.entidades.Venta;
import com.up.labo1.entradas.service.ServiceException;
import com.up.labo1.entradas.service.VentaService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelVentaLista extends JPanel {
    private final PanelManager panelManager;
    private final VentaService ventaService = new VentaService();
    private JTable tabla;
    private DefaultTableModel modeloTabla;

    public PanelVentaLista(PanelManager panelManager) {
        this.panelManager = panelManager;
        armarPanel();
        cargarTabla();
    }

    private void armarPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Registro de Ventas de Entradas");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        add(titulo, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(new Object[]{"ID", "Espectáculo", "Ubicación", "Vendedor", "Cant.", "Total ($)", "Fecha"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnNueva = new JButton("Nueva Venta");
        JButton btnModificar = new JButton("Modificar");
        JButton btnEliminar = new JButton("Anular / Eliminar");

        btnNueva.addActionListener(e -> panelManager.mostrarPanelVentaFormulario(null));

        btnModificar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(this, "Seleccione una venta.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) modeloTabla.getValueAt(fila, 0);
            try {
                Venta v = ventaService.buscarPorId(id);
                panelManager.mostrarPanelVentaFormulario(v);
            } catch (ServiceException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnEliminar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(this, "Seleccione una venta.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) modeloTabla.getValueAt(fila, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "¿Anular la venta y liberar los asientos?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    ventaService.eliminar(id);
                    cargarTabla();
                } catch (ServiceException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
            List<Venta> lista = ventaService.obtenerTodos();
            for (Venta v : lista) {
                modeloTabla.addRow(new Object[]{
                        v.getId(),
                        v.getEspectaculo() != null ? v.getEspectaculo().getNombre() : "-",
                        v.getUbicacion() != null ? v.getUbicacion().getNombre() : "-",
                        v.getVendedor() != null ? v.getVendedor().getNombre() : "-",
                        v.getCantidad(),
                        v.getTotal(),
                        v.getFecha()
                });
            }
        } catch (ServiceException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error al cargar ventas", JOptionPane.ERROR_MESSAGE);
        }
    }
}