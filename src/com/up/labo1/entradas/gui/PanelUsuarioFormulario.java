package com.up.labo1.entradas.gui;

import com.up.labo1.entradas.entidades.Administrador;
import com.up.labo1.entradas.entidades.Usuario;
import com.up.labo1.entradas.entidades.Vendedor;
import com.up.labo1.entradas.service.ServiceException;
import com.up.labo1.entradas.service.UsuarioService;

import javax.swing.*;
import java.awt.*;

public class PanelUsuarioFormulario extends JPanel {
    private final PanelManager panelManager;
    private final UsuarioService usuarioService = new UsuarioService();
    private final Usuario usuarioEnEdicion;

    private JTextField txtNombre;
    private JTextField txtEmail;
    private JComboBox<String> cmbRol;

    public PanelUsuarioFormulario(PanelManager panelManager, Usuario usuarioEnEdicion) {
        this.panelManager = panelManager;
        this.usuarioEnEdicion = usuarioEnEdicion;
        armarPanel();
        if (usuarioEnEdicion != null) {
            cargarDatos();
        }
    }

    private void armarPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titulo = new JLabel(usuarioEnEdicion == null ? "Nuevo Usuario" : "Modificar Usuario");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        form.add(txtNombre);

        form.add(new JLabel("Email:"));
        txtEmail = new JTextField();
        form.add(txtEmail);

        form.add(new JLabel("Rol:"));
        cmbRol = new JComboBox<>(new String[]{"Vendedor", "Administrador"});
        form.add(cmbRol);

        add(form, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnGuardar = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");

        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> panelManager.mostrarPanelUsuarioLista());

        botones.add(btnGuardar);
        botones.add(btnCancelar);
        add(botones, BorderLayout.SOUTH);
    }

    private void cargarDatos() {
        txtNombre.setText(usuarioEnEdicion.getNombre());
        txtEmail.setText(usuarioEnEdicion.getEmail());
        cmbRol.setSelectedItem(usuarioEnEdicion.getRol());
    }

    private void guardar() {
        String nombre = txtNombre.getText();
        String email = txtEmail.getText();
        String rol = (String) cmbRol.getSelectedItem();

        Usuario usuario = "Administrador".equals(rol)
                ? new Administrador(nombre, email)
                : new Vendedor(nombre, email);

        try {
            if (usuarioEnEdicion == null) {
                usuarioService.guardar(usuario);
            } else {
                usuario.setId(usuarioEnEdicion.getId());
                usuarioService.modificar(usuario);
            }
            panelManager.mostrarPanelUsuarioLista();
        } catch (ServiceException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Validación", JOptionPane.ERROR_MESSAGE);
        }
    }
}