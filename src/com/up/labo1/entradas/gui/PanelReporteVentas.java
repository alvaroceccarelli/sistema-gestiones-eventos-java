package com.up.labo1.entradas.gui;

import com.up.labo1.entradas.service.FechaUtil;
import com.up.labo1.entradas.service.ResumenVentaEspectaculo;
import com.up.labo1.entradas.service.ServiceException;
import com.up.labo1.entradas.service.VentaService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Reporte (solo administradores): cuánto se vendió por espectáculo en un rango de fechas.
 */
public class PanelReporteVentas extends JPanel {
    private final VentaService ventaService = new VentaService();
    private JTextField txtDesde;
    private JTextField txtHasta;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JLabel lblTotales;

    public PanelReporteVentas() {
        armarPanel();
        generarReporte();
    }

    private void armarPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel panelNorte = new JPanel(new BorderLayout(5, 5));
        JLabel titulo = new JLabel("Reporte de Ventas por Espectáculo");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        panelNorte.add(titulo, BorderLayout.NORTH);

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        LocalDate hoy = LocalDate.now();
        txtDesde = new JTextField(FechaUtil.formatear(hoy.withDayOfMonth(1)), 10);
        txtHasta = new JTextField(FechaUtil.formatear(hoy), 10);
        JButton btnGenerar = new JButton("Generar reporte");
        btnGenerar.addActionListener(e -> generarReporte());

        filtros.add(new JLabel("Desde (dd/MM/aaaa):"));
        filtros.add(txtDesde);
        filtros.add(new JLabel("Hasta (dd/MM/aaaa):"));
        filtros.add(txtHasta);
        filtros.add(btnGenerar);
        panelNorte.add(filtros, BorderLayout.CENTER);
        add(panelNorte, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(new Object[]{"Espectáculo", "Entradas vendidas", "Total recaudado ($)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        lblTotales = new JLabel(" ");
        lblTotales.setFont(new Font("SansSerif", Font.BOLD, 13));
        add(lblTotales, BorderLayout.SOUTH);
    }

    private void generarReporte() {
        try {
            LocalDate desde = FechaUtil.parsear(txtDesde.getText());
            LocalDate hasta = FechaUtil.parsear(txtHasta.getText());
            List<ResumenVentaEspectaculo> resumenes = ventaService.reporteVentasPorEspectaculo(desde, hasta);

            modeloTabla.setRowCount(0);
            int totalEntradas = 0;
            double totalDinero = 0;
            for (ResumenVentaEspectaculo r : resumenes) {
                modeloTabla.addRow(new Object[]{
                        r.getEspectaculo().getNombre(),
                        r.getEntradasVendidas(),
                        String.format("%.2f", r.getTotalRecaudado())
                });
                totalEntradas += r.getEntradasVendidas();
                totalDinero += r.getTotalRecaudado();
            }
            if (resumenes.isEmpty()) {
                lblTotales.setText("No hay ventas en el rango de fechas seleccionado.");
            } else {
                lblTotales.setText(String.format("TOTAL: %d entradas vendidas - $%.2f recaudados", totalEntradas, totalDinero));
            }
        } catch (ServiceException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error en el reporte", JOptionPane.WARNING_MESSAGE);
        }
    }
}