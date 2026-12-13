package br.unifei.bolaria.ui;

import br.unifei.bolaria.Contexto;
import br.unifei.bolaria.model.Cliente;
import br.unifei.bolaria.model.Pedido;
import br.unifei.bolaria.model.StatusPedido;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Histórico do cliente (RF09 / cenário RS3): dados cadastrais e todos os pedidos, do mais recente ao mais antigo. */
public class HistoricoDialog extends JDialog {

    private final List<Pedido> pedidos = new ArrayList<>();

    public HistoricoDialog(Window dono, Cliente cliente) {
        super(dono, "Histórico do cliente", ModalityType.APPLICATION_MODAL);

        JLabel nome = new JLabel(cliente.getNome());
        nome.setFont(nome.getFont().deriveFont(Font.BOLD, 16f));
        JPanel topo = new JPanel(new BorderLayout());
        topo.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
        topo.add(nome, BorderLayout.NORTH);
        topo.add(new JLabel(cliente.getTelefone() + "  ·  " + cliente.getEndereco()), BorderLayout.SOUTH);

        DefaultTableModel modelo = Estilo.modeloSomenteLeitura("Entrega", "Itens", "Total", "Status");
        JTable tabela = Estilo.tabela(modelo);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(120);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(380);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(90);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabela.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(javax.swing.JTable t, Object v, boolean sel,
                                                           boolean foco, int linha, int coluna) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foco, linha, coluna);
                boolean cancelado = linha < pedidos.size() && pedidos.get(linha).getStatus() == StatusPedido.CANCELADO;
                if (!sel) {
                    c.setForeground(cancelado ? Estilo.CINZA : Color.BLACK);
                }
                return c;
            }
        });
        tabela.setPreferredScrollableViewportSize(new Dimension(720, 240));

        boolean ok = Estilo.executar(this, () -> pedidos.addAll(Contexto.PEDIDOS.listarPorCliente(cliente.getId())));
        JLabel rodapeTexto = new JLabel(" ");
        if (ok) {
            for (Pedido p : pedidos) {
                modelo.addRow(new Object[] { p.getDataEntrega().format(Estilo.DATA_HORA), p.getResumoItens(),
                        Estilo.moeda(p.getTotal()), p.getStatus().getRotulo() });
            }
            rodapeTexto.setText(pedidos.isEmpty() ? "Este cliente ainda não possui pedidos."
                    : pedidos.size() + " pedido(s) no histórico (cancelados aparecem em cinza).");
        }

        JButton fechar = new JButton("Fechar");
        fechar.addActionListener(e -> dispose());
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBorder(BorderFactory.createEmptyBorder(6, 12, 10, 12));
        rodape.add(rodapeTexto, BorderLayout.WEST);
        JPanel botao = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        botao.add(fechar);
        rodape.add(botao, BorderLayout.EAST);

        JPanel meio = new JPanel(new BorderLayout());
        meio.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        meio.add(new JScrollPane(tabela), BorderLayout.CENTER);

        getContentPane().add(topo, BorderLayout.NORTH);
        getContentPane().add(meio, BorderLayout.CENTER);
        getContentPane().add(rodape, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(dono);
    }
}
