package com.up.labo1.entradas.gui;

import com.up.labo1.entradas.entidades.Usuario;
import com.up.labo1.entradas.service.ServiceException;
import com.up.labo1.entradas.service.UsuarioService;

import javax.swing.*;
import java.awt.*;

/**
 * Pantalla de inicio de sesión. El usuario ingresa su email y, según su rol
 * (Administrador o Vendedor), el PanelManager le arma el menú correspondiente.
 */
public class PanelLogin extends JPanel {
    private final PanelManager panelManager;
    private final UsuarioService usuarioService = new UsuarioService();
    private JTextField txtEmail;

    public PanelLogin(PanelManager panelManager) {
        this.panelManager = panelManager;
        armarPanel();
    }

    private void armarPanel() {
        setLayout(new GridBagLayout());

        JPanel caja = new JPanel(new GridLayout(5, 1, 8, 8));
        caja.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel titulo = new JLabel("Iniciar sesión", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        caja.add(titulo);

        caja.add(new JLabel("Email:"));

        txtEmail = new JTextField(24);
        txtEmail.addActionListener(e -> ingresar()); // Enter también ingresa
        caja.add(txtEmail);

        JButton btnIngresar = new JButton("Ingresar");
        btnIngresar.addActionListener(e -> ingresar());
        caja.add(btnIngresar);

        JLabel ayuda = new JLabel("Primer ingreso: " + UsuarioService.EMAIL_ADMIN_INICIAL, SwingConstants.CENTER);
        ayuda.setForeground(Color.GRAY);
        caja.add(ayuda);

        add(caja);
    }

    private void ingresar() {
        try {
            Usuario usuario = usuarioService.autenticar(txtEmail.getText());
            panelManager.iniciarSesion(usuario);
        } catch (ServiceException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo iniciar sesión", JOptionPane.WARNING_MESSAGE);
        }
    }
}