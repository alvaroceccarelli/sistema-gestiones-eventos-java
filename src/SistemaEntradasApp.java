import com.up.labo1.entradas.dao.DBManager;
import com.up.labo1.entradas.gui.PanelManager;
import com.up.labo1.entradas.service.UsuarioService;

import javax.swing.*;

public class SistemaEntradasApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                DBManager.crearTablas();                                   // Crea (o migra) todas las tablas
                new UsuarioService().crearAdministradorInicialSiNoExiste(); // Garantiza un admin para el primer ingreso

                PanelManager manager = new PanelManager();
                manager.armarManager();
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Error al iniciar la aplicación: " + e.getMessage(),
                        "Error Crítico",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}