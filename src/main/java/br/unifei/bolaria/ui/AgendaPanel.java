package br.unifei.bolaria.ui;

import br.unifei.bolaria.Contexto;
import br.unifei.bolaria.model.Pedido;
import br.unifei.bolaria.model.StatusPedido;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Agenda do dia (RF07) com atualização de status (RF08).
 * Pedidos em produção com entrega em até 2h aparecem em vermelho, com aviso (RNF05).
 * A tela é recarregada sozinha a cada 60 segundos (RNF12).
 */
public class AgendaPanel extends JPanel implements Recarregavel {

    private final DefaultTableModel modelo = Estilo.modeloSomenteLeitura("Horário", "Cliente", "Itens", "Status");
    private final JTable tabela = Estilo.tabela(modelo);
    private final JLabel titulo = new JLabel();
    private final JLabel vazio = new JLabel(" ");
    private final JButton avancar = new JButton("Avançar status");
    private final List<Pedido> pedidos = new ArrayList<>();
    private LocalDate dia = LocalDate.now();

    public AgendaPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 16f));
        JButton anterior = new JButton("« Dia anterior");
        JButton hoje = new JButton("Hoje");
        JButton proximo = new JButton("Próximo dia »");
        JPanel navegacao = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        navegacao.add(anterior);
        navegacao.add(hoje);
        navegacao.add(proximo);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(titulo, BorderLayout.WEST);
        topo.add(navegacao, BorderLayout.EAST);

        tabela.getColumnModel().getColumn(0).setMaxWidth(80);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(160);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(360);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(240);
        tabela.setDefaultRenderer(Object.class, new RenderizadorAgenda());

        JButton atualizar = new JButton("Atualizar");
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rodape.add(vazio);
        rodape.add(atualizar);
        rodape.add(avancar);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);

        anterior.addActionListener(e -> { dia = dia.minusDays(1); recarregar(); });
        proximo.addActionListener(e -> { dia = dia.plusDays(1); recarregar(); });
        hoje.addActionListener(e -> { dia = LocalDate.now(); recarregar(); });
        atualizar.addActionListener(e -> recarregar());
        avancar.addActionListener(e -> avancarStatus());
        tabela.getSelectionModel().addListSelectionListener(e -> atualizarBotao());

        recarregar();
        Timer timer = new Timer(60_000, e -> recarregar());
        timer.start();
    }

    @Override
    public void recarregar() {
        int selecionado = tabela.getSelectedRow();
        Long idSelecionado = (selecionado >= 0 && selecionado < pedidos.size()) ? pedidos.get(selecionado).getId() : null;

        List<Pedido> carregados = new ArrayList<>();
        boolean ok = Estilo.executar(this, () -> carregados.addAll(
                Contexto.PEDIDOS.listarPorPeriodo(dia.atStartOfDay(), dia.plusDays(1).atStartOfDay())));
        if (!ok) {
            return;
        }
        pedidos.clear();
        pedidos.addAll(carregados);
        modelo.setRowCount(0);
        for (Pedido p : pedidos) {
            String status = p.getStatus().getRotulo() + (p.isUrgente() ? "  ⚠ URGENTE (até 2h)" : "");
            modelo.addRow(new Object[] { p.getDataEntrega().format(Estilo.HORA), p.getCliente().getNome(),
                    p.getResumoItens(), status });
            if (idSelecionado != null && idSelecionado.equals(p.getId())) {
                int linha = modelo.getRowCount() - 1;
                tabela.setRowSelectionInterval(linha, linha);
            }
        }
        titulo.setText("Agenda de " + dia.format(Estilo.DATA));
        vazio.setText(pedidos.isEmpty() ? "Nenhum pedido para este dia." : " ");
        atualizarBotao();
    }

    private Pedido pedidoSelecionado() {
        int linha = tabela.getSelectedRow();
        return (linha >= 0 && linha < pedidos.size()) ? pedidos.get(linha) : null;
    }

    private void atualizarBotao() {
        Pedido p = pedidoSelecionado();
        String acao = (p == null) ? null : p.getStatus().getAcaoAvancar();
        avancar.setEnabled(acao != null);
        avancar.setText(acao != null ? acao : "Avançar status");
    }

    private void avancarStatus() {
        Pedido p = pedidoSelecionado();
        if (p == null || p.getStatus().proximo() == null) {
            return;
        }
        StatusPedido destino = p.getStatus().proximo();
        if (Estilo.executar(this, () -> Contexto.PEDIDO_SERVICE.atualizarStatus(p.getId(), destino))) {
            recarregar();
        }
    }

    /** Pinta de vermelho os pedidos urgentes e de cinza os cancelados. */
    private class RenderizadorAgenda extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean selecionado,
                                                       boolean foco, int linha, int coluna) {
            Component c = super.getTableCellRendererComponent(t, valor, selecionado, foco, linha, coluna);
            Pedido p = (linha < pedidos.size()) ? pedidos.get(linha) : null;
            if (p != null && !selecionado) {
                if (p.isUrgente()) {
                    c.setForeground(Estilo.VERMELHO);
                    c.setBackground(Estilo.FUNDO_URGENTE);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                } else if (p.getStatus() == StatusPedido.CANCELADO) {
                    c.setForeground(Estilo.CINZA);
                    c.setBackground(Color.WHITE);
                } else {
                    c.setForeground(Color.BLACK);
                    c.setBackground(Color.WHITE);
                }
            }
            return c;
        }
    }
}
