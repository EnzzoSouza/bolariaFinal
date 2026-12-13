package br.unifei.bolaria.ui;

import br.unifei.bolaria.Contexto;
import br.unifei.bolaria.model.Produto;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.math.BigDecimal;
import java.math.RoundingMode;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.Border;

/** Cadastro e edição de produto (RF03). */
public class ProdutoDialog extends JDialog {

    private final JTextField nome = new JTextField(26);
    private final JTextField sabor = new JTextField(26);
    private final JTextField tamanho = new JTextField(26);
    private final JTextField preco = new JTextField(26);
    private final JLabel aviso = new JLabel(" ");
    private final Border bordaPadrao = nome.getBorder();
    private final Produto produto;
    private boolean salvo;

    public ProdutoDialog(Window dono, Produto existente) {
        super(dono, existente == null ? "Novo produto" : "Editar produto", ModalityType.APPLICATION_MODAL);
        this.produto = (existente != null) ? existente : new Produto();
        nome.setText(produto.getNome());
        sabor.setText(produto.getSabor());
        tamanho.setText(produto.getTamanho());
        if (produto.getPreco() != null) {
            preco.setText(produto.getPreco().toPlainString().replace('.', ','));
        }

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.fill = GridBagConstraints.HORIZONTAL;

        String[] rotulos = { "Nome", "Sabor", "Tamanho", "Preço (R$)" };
        JTextField[] campos = { nome, sabor, tamanho, preco };
        for (int i = 0; i < campos.length; i++) {
            g.gridy = i; g.gridx = 0; g.gridwidth = 1; painel.add(new JLabel(rotulos[i]), g);
            g.gridx = 1; painel.add(campos[i], g);
        }

        aviso.setForeground(Estilo.VERMELHO);
        g.gridy = 4; g.gridx = 0; g.gridwidth = 2; painel.add(aviso, g);

        JButton salvar = new JButton("Salvar");
        JButton cancelar = new JButton("Cancelar");
        JPanel botoes = new JPanel();
        botoes.add(salvar);
        botoes.add(cancelar);
        g.gridy = 5; painel.add(botoes, g);

        salvar.addActionListener(e -> salvar());
        cancelar.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(salvar);

        setContentPane(painel);
        pack();
        setLocationRelativeTo(dono);
    }

    private void salvar() {
        if (!Estilo.obrigatorios(bordaPadrao, nome, sabor, tamanho, preco)) {
            aviso.setText("Preencha todos os campos obrigatórios.");
            return;
        }
        BigDecimal valor;
        try {
            valor = new BigDecimal(preco.getText().trim().replace(',', '.')).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            valor = BigDecimal.ZERO;
        }
        if (valor.signum() <= 0) {
            Estilo.marcarErro(preco);
            aviso.setText("Informe um preço válido, maior que zero (ex.: 65,00).");
            return;
        }
        produto.setNome(nome.getText().trim());
        produto.setSabor(sabor.getText().trim());
        produto.setTamanho(tamanho.getText().trim());
        produto.setPreco(valor);
        if (Estilo.executar(this, () -> Contexto.PRODUTOS.salvar(produto))) {
            salvo = true;
            dispose();
        }
    }

    public boolean foiSalvo() {
        return salvo;
    }
}
