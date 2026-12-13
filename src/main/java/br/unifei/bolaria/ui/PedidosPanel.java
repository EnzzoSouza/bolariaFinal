package br.unifei.bolaria.ui;

import br.unifei.bolaria.Contexto;
import br.unifei.bolaria.model.Pedido;
import br.unifei.bolaria.model.StatusPedido;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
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
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Lista de pedidos com cadastro, edição e cancelamento (RF04, RF05, RF06). Somente Administrador. */
public class PedidosPanel extends JPanel implements Recarregavel {

    private final DefaultTableModel modelo = Estilo.modeloSomenteLeitura("Entrega", "Cliente", "Itens", "Total", "Status");
    private final JTable tabela = Estilo.tabela(modelo);
    private final JLabel vazio = new JLabel(" ");
    private final List<Pedido> pedidos = new ArrayList<>();

    public PedidosPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tabela.getColumnModel().getColumn(0).setPreferredWidth(120);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(150);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(340);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(90);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(100);
        tabela.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco,
                                                           int linha, int coluna) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foco, linha, coluna);
                boolean cancelado = linha < pedidos.size() && pedidos.get(linha).getStatus() == StatusPedido.CANCELADO;
                if (!sel) {
                    c.setForeground(cancelado ? Estilo.CINZA : Color.BLACK);
                }
                return c;
            }
        });

        JButton novo = new JButton("Novo pedido");
        JButton editar = new JButton("Editar");
        JButton cancelar = new JButton("Cancelar pedido");
        JButton atualizar = new JButton("Atualizar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        botoes.add(novo);
        botoes.add(editar);
        botoes.add(cancelar);
        botoes.add(atualizar);
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.add(botoes, BorderLayout.WEST);
        rodape.add(vazio, BorderLayout.EAST);

        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);

        novo.addActionListener(e -> novoPedido());
        editar.addActionListener(e -> editarPedido());
        cancelar.addActionListener(e -> cancelarPedido());
        atualizar.addActionListener(e -> recarregar());
        recarregar();
    }

    @Override
    public void recarregar() {
        List<Pedido> carregados = new ArrayList<>();
        if (!Estilo.executar(this, () -> carregados.addAll(Contexto.PEDIDOS.listarTodos()))) {
            return;
        }
        pedidos.clear();
        pedidos.addAll(carregados);
        modelo.setRowCount(0);
        for (Pedido p : pedidos) {
            modelo.addRow(new Object[] { p.getDataEntrega().format(Estilo.DATA_HORA), p.getCliente().getNome(),
                    p.getResumoItens(), Estilo.moeda(p.getTotal()), p.getStatus().getRotulo() });
        }
        vazio.setText(pedidos.isEmpty() ? "Nenhum pedido cadastrado." : " ");
    }

    private Pedido selecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0 || linha >= pedidos.size()) {
            Estilo.info(this, "Selecione um pedido na lista.");
            return null;
        }
        return pedidos.get(linha);
    }

    private void novoPedido() {
        PedidoDialog dialogo = new PedidoDialog(SwingUtilities.getWindowAncestor(this));
        dialogo.setVisible(true);
        if (dialogo.foiSalvo()) {
            recarregar();
            Estilo.info(this, "Pedido cadastrado com status Pendente.");
        }
    }

    private void editarPedido() {
        Pedido pedido = selecionado();
        if (pedido == null) {
            return;
        }
        EditarPedidoDialog dialogo = new EditarPedidoDialog(SwingUtilities.getWindowAncestor(this), pedido);
        dialogo.setVisible(true);
        if (dialogo.foiSalvo()) {
            recarregar();
        }
    }

    /** RNF04: pede confirmação antes de cancelar. RN01: somente pedidos Pendente (validado no serviço). */
    private void cancelarPedido() {
        Pedido pedido = selecionado();
        if (pedido == null) {
            return;
        }
        if (!Estilo.confirmar(this, "Tem certeza que deseja cancelar o pedido de " + pedido.getCliente().getNome() + "?")) {
            return;
        }
        if (Estilo.executar(this, () -> Contexto.PEDIDO_SERVICE.cancelar(pedido.getId()))) {
            recarregar();
            Estilo.info(this, "Pedido cancelado. Ele continua registrado no histórico do cliente.");
        }
    }
}
