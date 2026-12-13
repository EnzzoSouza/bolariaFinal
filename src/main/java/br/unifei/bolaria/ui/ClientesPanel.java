package br.unifei.bolaria.ui;

import br.unifei.bolaria.Contexto;
import br.unifei.bolaria.model.Cliente;
import br.unifei.bolaria.service.ResultadoImportacao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/** Cadastro de clientes (RF02), busca por nome e histórico de pedidos (RF09). Somente Administrador. */
public class ClientesPanel extends JPanel implements Recarregavel {

    private final DefaultTableModel modelo = Estilo.modeloSomenteLeitura("Nome", "Telefone", "Endereço");
    private final JTable tabela = Estilo.tabela(modelo);
    private final JTextField campoBusca = new JTextField(20);
    private final JLabel vazio = new JLabel(" ");
    private final List<Cliente> clientes = new ArrayList<>();

    public ClientesPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton buscar = new JButton("Buscar");
        JButton limpar = new JButton("Limpar");
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        topo.add(new JLabel("Buscar por nome:"));
        topo.add(campoBusca);
        topo.add(buscar);
        topo.add(limpar);

        tabela.getColumnModel().getColumn(0).setPreferredWidth(220);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(130);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(380);

        JButton novo = new JButton("Novo cliente");
        JButton editar = new JButton("Editar");
        JButton excluir = new JButton("Excluir");
        JButton historico = new JButton("Histórico de pedidos");
        JButton importar = new JButton("Importar planilha...");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        botoes.add(novo);
        botoes.add(editar);
        botoes.add(excluir);
        botoes.add(historico);
        botoes.add(importar);
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.add(botoes, BorderLayout.WEST);
        rodape.add(vazio, BorderLayout.EAST);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);

        buscar.addActionListener(e -> recarregar());
        campoBusca.addActionListener(e -> recarregar());
        limpar.addActionListener(e -> { campoBusca.setText(""); recarregar(); });
        novo.addActionListener(e -> novoCliente());
        editar.addActionListener(e -> editarCliente());
        excluir.addActionListener(e -> excluirCliente());
        historico.addActionListener(e -> verHistorico());
        importar.addActionListener(e -> importarPlanilha());
        recarregar();
    }

    @Override
    public void recarregar() {
        List<Cliente> carregados = new ArrayList<>();
        if (!Estilo.executar(this, () -> carregados.addAll(Contexto.CLIENTES.listar(campoBusca.getText())))) {
            return;
        }
        clientes.clear();
        clientes.addAll(carregados);
        modelo.setRowCount(0);
        for (Cliente c : clientes) {
            modelo.addRow(new Object[] { c.getNome(), c.getTelefone(), c.getEndereco() });
        }
        vazio.setText(clientes.isEmpty() ? "Nenhum cliente encontrado." : " ");
    }

    private Cliente selecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0 || linha >= clientes.size()) {
            Estilo.info(this, "Selecione um cliente na lista.");
            return null;
        }
        return clientes.get(linha);
    }

    private void novoCliente() {
        ClienteDialog dialogo = new ClienteDialog(SwingUtilities.getWindowAncestor(this), null);
        dialogo.setVisible(true);
        if (dialogo.foiSalvo()) {
            recarregar();
        }
    }

    private void editarCliente() {
        Cliente cliente = selecionado();
        if (cliente == null) {
            return;
        }
        ClienteDialog dialogo = new ClienteDialog(SwingUtilities.getWindowAncestor(this), cliente);
        dialogo.setVisible(true);
        if (dialogo.foiSalvo()) {
            recarregar();
        }
    }

    private void excluirCliente() {
        Cliente cliente = selecionado();
        if (cliente == null || !Estilo.confirmar(this, "Excluir o cliente " + cliente.getNome() + "?")) {
            return;
        }
        if (Estilo.executar(this, () -> Contexto.CLIENTES.excluir(cliente.getId()))) {
            recarregar();
        }
    }

    private void verHistorico() {
        Cliente cliente = selecionado();
        if (cliente != null) {
            new HistoricoDialog(SwingUtilities.getWindowAncestor(this), cliente).setVisible(true);
        }
    }

    /** RF10 / RNF11: importa clientes de uma planilha Excel e mostra quantas linhas entraram e quantas foram rejeitadas. */
    private void importarPlanilha() {
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Selecione a planilha de clientes (.xlsx)");
        seletor.setFileFilter(new FileNameExtensionFilter("Planilha Excel (*.xlsx)", "xlsx"));
        if (seletor.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File arquivo = seletor.getSelectedFile();

        ResultadoImportacao[] resultadoObtido = new ResultadoImportacao[1];
        boolean ok = Estilo.executar(this, () -> resultadoObtido[0] = Contexto.IMPORTACAO_SERVICE.importarClientes(arquivo));
        if (!ok) {
            return;
        }
        ResultadoImportacao resultado = resultadoObtido[0];

        StringBuilder mensagem = new StringBuilder();
        mensagem.append(resultado.getTotal()).append(" linha(s) lida(s): ")
                .append(resultado.getImportados()).append(" importada(s), ")
                .append(resultado.getRejeitados()).append(" rejeitada(s).");
        if (!resultado.getRejeicoes().isEmpty()) {
            mensagem.append("\n\nMotivos:");
            for (String rejeicao : resultado.getRejeicoes()) {
                mensagem.append("\n - ").append(rejeicao);
            }
        }
        Estilo.info(this, mensagem.toString());
        recarregar();
    }
}
