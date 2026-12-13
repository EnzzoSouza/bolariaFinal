package br.unifei.bolaria.ui;

import br.unifei.bolaria.Contexto;
import br.unifei.bolaria.model.Cliente;
import br.unifei.bolaria.model.Produto;
import br.unifei.bolaria.service.RegraNegocioException;
import br.unifei.bolaria.repository.ErroBancoException;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;

/** Cadastro de novo pedido (RF04 / cenário RS1). O pedido é salvo com status "Pendente". */
public class PedidoDialog extends JDialog {

    private final JComboBox<Cliente> comboCliente = new JComboBox<>();
    private final JSpinner campoData = criarCampoData(LocalDateTime.now().plusHours(1));
    private final JLabel aviso = new JLabel(" ");
    private final List<Produto> produtos = new ArrayList<>();
    private final DefaultTableModel modeloProdutos = new DefaultTableModel(
            new Object[] { "Produto", "Sabor", "Tamanho", "Preço", "Quantidade" }, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return coluna == 4;
        }

        @Override
        public Class<?> getColumnClass(int coluna) {
            return coluna == 4 ? Integer.class : String.class;
        }
    };
    private final JTable tabelaProdutos = Estilo.tabela(modeloProdutos);
    private final JScrollPane rolagemProdutos = new JScrollPane(tabelaProdutos);

    private final Border bordaCombo = comboCliente.getBorder();
    private final Border bordaData = campoData.getBorder();
    private final Border bordaProdutos = rolagemProdutos.getBorder();
    private boolean salvo;

    public PedidoDialog(Window dono) {
        super(dono, "Novo pedido", ModalityType.APPLICATION_MODAL);

        JButton novoCliente = new JButton("Novo cliente...");
        JPanel topo = new JPanel(new GridBagLayout());
        topo.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridy = 0; g.gridx = 0; topo.add(new JLabel("Cliente"), g);
        g.gridx = 1; g.weightx = 1; topo.add(comboCliente, g);
        g.gridx = 2; g.weightx = 0; topo.add(novoCliente, g);
        g.gridy = 1; g.gridx = 0; topo.add(new JLabel("Retirada/entrega"), g);
        g.gridx = 1; topo.add(campoData, g);

        tabelaProdutos.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        tabelaProdutos.getColumnModel().getColumn(0).setPreferredWidth(170);
        tabelaProdutos.getColumnModel().getColumn(1).setPreferredWidth(190);
        tabelaProdutos.getColumnModel().getColumn(2).setPreferredWidth(80);
        tabelaProdutos.getColumnModel().getColumn(3).setPreferredWidth(90);
        tabelaProdutos.getColumnModel().getColumn(4).setPreferredWidth(90);
        tabelaProdutos.setPreferredScrollableViewportSize(new Dimension(680, 160));
        JPanel meio = new JPanel(new BorderLayout(4, 4));
        meio.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        meio.add(new JLabel("Produtos (informe a quantidade dos que fazem parte do pedido)"), BorderLayout.NORTH);
        meio.add(rolagemProdutos, BorderLayout.CENTER);

        aviso.setForeground(Estilo.VERMELHO);
        JButton salvar = new JButton("Salvar");
        JButton cancelar = new JButton("Cancelar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(salvar);
        botoes.add(cancelar);
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));
        rodape.add(aviso, BorderLayout.NORTH);
        rodape.add(botoes, BorderLayout.SOUTH);

        getContentPane().add(topo, BorderLayout.NORTH);
        getContentPane().add(meio, BorderLayout.CENTER);
        getContentPane().add(rodape, BorderLayout.SOUTH);

        novoCliente.addActionListener(e -> cadastrarCliente());
        salvar.addActionListener(e -> salvar());
        cancelar.addActionListener(e -> dispose());

        carregarClientes(null);
        carregarProdutos();
        pack();
        setLocationRelativeTo(dono);
    }

    static JSpinner criarCampoData(LocalDateTime inicial) {
        Date data = Date.from(inicial.withSecond(0).withNano(0).atZone(ZoneId.systemDefault()).toInstant());
        JSpinner spinner = new JSpinner(new SpinnerDateModel(data, null, null, Calendar.MINUTE));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd/MM/yyyy HH:mm"));
        return spinner;
    }

    static LocalDateTime lerData(JSpinner campo) {
        Date data = (Date) campo.getValue();
        return LocalDateTime.ofInstant(data.toInstant(), ZoneId.systemDefault());
    }

    private void carregarClientes(Cliente selecionar) {
        List<Cliente> clientes = new ArrayList<>();
        if (!Estilo.executar(this, () -> clientes.addAll(Contexto.CLIENTES.listar(null)))) {
            return;
        }
        comboCliente.removeAllItems();
        Cliente escolhido = null;
        for (Cliente c : clientes) {
            comboCliente.addItem(c);
            if (selecionar != null && c.getId().equals(selecionar.getId())) {
                escolhido = c;
            }
        }
        comboCliente.setSelectedItem(escolhido); // sem seleção, se não houver cliente a selecionar
    }

    private void carregarProdutos() {
        produtos.clear();
        Estilo.executar(this, () -> produtos.addAll(Contexto.PRODUTOS.listar()));
        modeloProdutos.setRowCount(0);
        for (Produto p : produtos) {
            modeloProdutos.addRow(new Object[] { p.getNome(), p.getSabor(), p.getTamanho(), Estilo.moeda(p.getPreco()), 0 });
        }
    }

    /** Alternativa do RS1: cliente ainda não cadastrado. */
    private void cadastrarCliente() {
        ClienteDialog dialogo = new ClienteDialog(this, null);
        dialogo.setVisible(true);
        if (dialogo.foiSalvo()) {
            carregarClientes(dialogo.getCliente());
        }
    }

    private void salvar() {
        if (tabelaProdutos.isEditing()) {
            tabelaProdutos.getCellEditor().stopCellEditing();
        }
        comboCliente.setBorder(bordaCombo);
        campoData.setBorder(bordaData);
        rolagemProdutos.setBorder(bordaProdutos);
        aviso.setText(" ");

        Cliente cliente = (Cliente) comboCliente.getSelectedItem();
        Map<Long, Integer> quantidades = new LinkedHashMap<>();
        for (int i = 0; i < produtos.size(); i++) {
            Object valor = modeloProdutos.getValueAt(i, 4);
            int quantidade = (valor instanceof Integer) ? (Integer) valor : 0;
            if (quantidade > 0) {
                quantidades.put(produtos.get(i).getId(), quantidade);
            }
        }
        try {
            Contexto.PEDIDO_SERVICE.criar(cliente == null ? null : cliente.getId(), lerData(campoData), quantidades);
            salvo = true;
            dispose();
        } catch (RegraNegocioException e) {
            aviso.setText(e.getMessage());
            if ("cliente".equals(e.getCampo())) {
                Estilo.marcarErro(comboCliente);
            } else if ("data".equals(e.getCampo())) {
                Estilo.marcarErro(campoData);
            } else if ("produtos".equals(e.getCampo())) {
                Estilo.marcarErro(rolagemProdutos);
            }
        } catch (ErroBancoException e) {
            Estilo.erro(this, "Erro no banco de dados: " + e.getMessage());
        }
    }

    public boolean foiSalvo() {
        return salvo;
    }
}
