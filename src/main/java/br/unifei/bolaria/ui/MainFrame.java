package br.unifei.bolaria.ui;

import br.unifei.bolaria.model.Usuario;
import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/**
 * Janela principal. O Administrador vê todas as abas; o Padeiro vê apenas a Agenda (RNF06).
 */
public class MainFrame extends JFrame {

    public MainFrame(Usuario usuario) {
        super("Bolaria – Gestão de pedidos");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Agenda", new AgendaPanel());
        if (usuario.isAdministrador()) {
            abas.addTab("Pedidos", new PedidosPanel());
            abas.addTab("Clientes", new ClientesPanel());
            abas.addTab("Produtos", new ProdutosPanel());
        }

        // Ao trocar de aba, os dados são recarregados do banco
        abas.addChangeListener(e -> {
            if (abas.getSelectedComponent() instanceof Recarregavel) {
                ((Recarregavel) abas.getSelectedComponent()).recarregar();
            }
        });

        JPanel topo = new JPanel(new BorderLayout());
        topo.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        topo.add(new JLabel("Usuário: " + usuario.getNome() + " (" + usuario.getPerfil().getRotulo() + ")"),
                BorderLayout.WEST);
        JButton sair = new JButton("Sair");
        sair.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        topo.add(sair, BorderLayout.EAST);

        getContentPane().add(topo, BorderLayout.NORTH);
        getContentPane().add(abas, BorderLayout.CENTER);

        setMinimumSize(new Dimension(900, 560));
        pack();
        setSize(1000, 620);
        setLocationRelativeTo(null);
    }
}
