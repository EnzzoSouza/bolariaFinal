package br.unifei.bolaria.ui;

import br.unifei.bolaria.Contexto;
import br.unifei.bolaria.model.Cliente;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.Border;

/** Cadastro e edição de cliente (RF02). Todos os campos são obrigatórios (RNF09). */
public class ClienteDialog extends JDialog {

    private final JTextField nome = new JTextField(26);
    private final JTextField telefone = new JTextField(26);
    private final JTextField endereco = new JTextField(26);
    private final JLabel aviso = new JLabel(" ");
    private final Border bordaPadrao = nome.getBorder();
    private final Cliente cliente;
    private boolean salvo;

    public ClienteDialog(Window dono, Cliente existente) {
        super(dono, existente == null ? "Novo cliente" : "Editar cliente", ModalityType.APPLICATION_MODAL);
        this.cliente = (existente != null) ? existente : new Cliente();
        nome.setText(cliente.getNome());
        telefone.setText(cliente.getTelefone());
        endereco.setText(cliente.getEndereco());

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridy = 0; g.gridx = 0; painel.add(new JLabel("Nome"), g);
        g.gridx = 1; painel.add(nome, g);
        g.gridy = 1; g.gridx = 0; painel.add(new JLabel("Telefone"), g);
        g.gridx = 1; painel.add(telefone, g);
        g.gridy = 2; g.gridx = 0; painel.add(new JLabel("Endereço"), g);
        g.gridx = 1; painel.add(endereco, g);

        aviso.setForeground(Estilo.VERMELHO);
        g.gridy = 3; g.gridx = 0; g.gridwidth = 2; painel.add(aviso, g);

        JButton salvar = new JButton("Salvar");
        JButton cancelar = new JButton("Cancelar");
        JPanel botoes = new JPanel();
        botoes.add(salvar);
        botoes.add(cancelar);
        g.gridy = 4; painel.add(botoes, g);

        salvar.addActionListener(e -> salvar());
        cancelar.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(salvar);

        setContentPane(painel);
        pack();
        setLocationRelativeTo(dono);
    }

    private void salvar() {
        if (!Estilo.obrigatorios(bordaPadrao, nome, telefone, endereco)) {
            aviso.setText("Preencha todos os campos obrigatórios.");
            return;
        }
        cliente.setNome(nome.getText().trim());
        cliente.setTelefone(telefone.getText().trim());
        cliente.setEndereco(endereco.getText().trim());
        if (Estilo.executar(this, () -> Contexto.CLIENTES.salvar(cliente))) {
            salvo = true;
            dispose();
        }
    }

    public boolean foiSalvo() {
        return salvo;
    }

    public Cliente getCliente() {
        return cliente;
    }
}
