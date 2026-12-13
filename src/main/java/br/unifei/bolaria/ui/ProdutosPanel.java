package br.unifei.bolaria.ui;

import br.unifei.bolaria.Contexto;
import br.unifei.bolaria.model.Produto;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/** Cadastro dos produtos disponíveis (RF03). Somente Administrador. */
public class ProdutosPanel extends JPanel implements Recarregavel {

    private final DefaultTableModel modelo = Estilo.modeloSomenteLeitura("Nome", "Sabor", "Tamanho", "Preço");
    private final JTable tabela = Estilo.tabela(modelo);
    private final JLabel vazio = new JLabel(" ");
    private final List<Produto> produtos = new ArrayList<>();

    public ProdutosPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton novo = new JButton("Novo produto");
        JButton editar = new JButton("Editar");
        JButton excluir = new JButton("Excluir");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        botoes.add(novo);
        botoes.add(editar);
        botoes.add(excluir);
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.add(botoes, BorderLayout.WEST);
        rodape.add(vazio, BorderLayout.EAST);

        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);

        novo.addActionListener(e -> novoProduto());
        editar.addActionListener(e -> editarProduto());
        excluir.addActionListener(e -> excluirProduto());
        recarregar();
    }

    @Override
    public void recarregar() {
        List<Produto> carregados = new ArrayList<>();
        if (!Estilo.executar(this, () -> carregados.addAll(Contexto.PRODUTOS.listar()))) {
            return;
        }
        produtos.clear();
        produtos.addAll(carregados);
        modelo.setRowCount(0);
        for (Produto p : produtos) {
            modelo.addRow(new Object[] { p.getNome(), p.getSabor(), p.getTamanho(), Estilo.moeda(p.getPreco()) });
        }
        vazio.setText(produtos.isEmpty() ? "Nenhum produto cadastrado." : " ");
    }

    private Produto selecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0 || linha >= produtos.size()) {
            Estilo.info(this, "Selecione um produto na lista.");
            return null;
        }
        return produtos.get(linha);
    }

    private void novoProduto() {
        ProdutoDialog dialogo = new ProdutoDialog(SwingUtilities.getWindowAncestor(this), null);
        dialogo.setVisible(true);
        if (dialogo.foiSalvo()) {
            recarregar();
        }
    }

    private void editarProduto() {
        Produto produto = selecionado();
        if (produto == null) {
            return;
        }
        ProdutoDialog dialogo = new ProdutoDialog(SwingUtilities.getWindowAncestor(this), produto);
        dialogo.setVisible(true);
        if (dialogo.foiSalvo()) {
            recarregar();
        }
    }

    private void excluirProduto() {
        Produto produto = selecionado();
        if (produto == null || !Estilo.confirmar(this, "Excluir o produto " + produto.getNome() + " (" + produto.getSabor() + ")?")) {
            return;
        }
        if (Estilo.executar(this, () -> Contexto.PRODUTOS.excluir(produto.getId()))) {
            recarregar();
        }
    }
}
