package br.unifei.bolaria.ui;

import br.unifei.bolaria.Contexto;
import br.unifei.bolaria.model.Usuario;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** Tela de login (RF01): nome e senha. */
public class LoginFrame extends JFrame {

    private final JTextField campoNome = new JTextField(18);
    private final JPasswordField campoSenha = new JPasswordField(18);
    private final JLabel mensagem = new JLabel(" ", SwingConstants.CENTER);

    public LoginFrame() {
        super("Bolaria – Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel titulo = new JLabel("Bolaria", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(java.awt.Font.BOLD, 24f));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        painel.add(titulo, g);

        JLabel subtitulo = new JLabel("Gestão de pedidos e clientes", SwingConstants.CENTER);
        g.gridy = 1;
        painel.add(subtitulo, g);

        g.gridwidth = 1;
        g.gridy = 2; g.gridx = 0; painel.add(new JLabel("Nome"), g);
        g.gridx = 1; painel.add(campoNome, g);
        g.gridy = 3; g.gridx = 0; painel.add(new JLabel("Senha"), g);
        g.gridx = 1; painel.add(campoSenha, g);

        mensagem.setForeground(Estilo.VERMELHO);
        g.gridy = 4; g.gridx = 0; g.gridwidth = 2;
        painel.add(mensagem, g);

        JButton entrar = new JButton("Entrar");
        g.gridy = 5;
        painel.add(entrar, g);

        entrar.addActionListener(e -> entrar());
        campoSenha.addActionListener(e -> entrar());
        campoNome.addActionListener(e -> campoSenha.requestFocusInWindow());
        getRootPane().setDefaultButton(entrar);

        setContentPane(painel);
        pack();
        setLocationRelativeTo(null);
    }

    private void entrar() {
        String nome = campoNome.getText();
        String senha = new String(campoSenha.getPassword());
        AtomicReference<Optional<Usuario>> resultado = new AtomicReference<>(Optional.empty());
        boolean ok = Estilo.executar(this, () -> resultado.set(Contexto.AUTENTICACAO.autenticar(nome, senha)));
        if (!ok) {
            return;
        }
        if (resultado.get().isPresent()) {
            new MainFrame(resultado.get().get()).setVisible(true);
            dispose();
        } else {
            mensagem.setText("Nome ou senha inválidos.");
            campoSenha.setText("");
            campoSenha.requestFocusInWindow();
        }
    }
}
