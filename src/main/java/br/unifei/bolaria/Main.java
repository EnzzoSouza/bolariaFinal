package br.unifei.bolaria;

import br.unifei.bolaria.ui.LoginFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Ponto de entrada do sistema. */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // se não for possível, o Swing usa o visual padrão
        }
        try {
            Contexto.inicializarBanco();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(null,
                    e.getMessage() + "\n\nVerifique se o PostgreSQL está no ar (docker compose up -d).",
                    "Bolaria – erro ao iniciar", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
