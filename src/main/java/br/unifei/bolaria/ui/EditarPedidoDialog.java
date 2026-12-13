package br.unifei.bolaria.ui;

import br.unifei.bolaria.Contexto;
import br.unifei.bolaria.model.Pedido;
import br.unifei.bolaria.repository.ErroBancoException;
import br.unifei.bolaria.service.RegraNegocioException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.border.Border;

/** Edição de um pedido (RF05). Só é permitida enquanto o pedido está "Pendente" (RNF10). */
public class EditarPedidoDialog extends JDialog {

    private final Pedido pedido;
    private final JSpinner campoData;
    private final Border bordaData;
    private final JLabel aviso = new JLabel(" ");
    private boolean salvo;

    public EditarPedidoDialog(Window dono, Pedido pedido) {
        super(dono, "Editar pedido", ModalityType.APPLICATION_MODAL);
        this.pedido = pedido;
        this.campoData = PedidoDialog.criarCampoData(pedido.getDataEntrega());
        this.bordaData = campoData.getBorder();

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridy = 0; g.gridx = 0; painel.add(new JLabel("Cliente"), g);
        g.gridx = 1; painel.add(new JLabel(pedido.getCliente().getNome()), g);
        g.gridy = 1; g.gridx = 0; painel.add(new JLabel("Itens"), g);
        g.gridx = 1; painel.add(new JLabel("<html>" + pedido.getResumoItens().replace("; ", "<br>") + "</html>"), g);
        g.gridy = 2; g.gridx = 0; painel.add(new JLabel("Status"), g);
        g.gridx = 1; painel.add(new JLabel(pedido.getStatus().getRotulo()), g);
        g.gridy = 3; g.gridx = 0; painel.add(new JLabel("Retirada/entrega"), g);
        g.gridx = 1; painel.add(campoData, g);

        aviso.setForeground(Estilo.VERMELHO);
        JButton salvar = new JButton("Salvar");
        JButton cancelar = new JButton("Cancelar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(salvar);
        botoes.add(cancelar);
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBorder(BorderFactory.createEmptyBorder(0, 16, 8, 16));
        rodape.add(aviso, BorderLayout.NORTH);
        rodape.add(botoes, BorderLayout.SOUTH);

        getContentPane().add(painel, BorderLayout.CENTER);
        getContentPane().add(rodape, BorderLayout.SOUTH);

        salvar.addActionListener(e -> salvar());
        cancelar.addActionListener(e -> dispose());
        pack();
        setLocationRelativeTo(dono);
    }

    private void salvar() {
        campoData.setBorder(bordaData);
        try {
            Contexto.PEDIDO_SERVICE.alterarDataEntrega(pedido.getId(), PedidoDialog.lerData(campoData));
            salvo = true;
            dispose();
        } catch (RegraNegocioException e) {
            aviso.setText(e.getMessage());
            if ("data".equals(e.getCampo())) {
                Estilo.marcarErro(campoData);
            }
        } catch (ErroBancoException e) {
            Estilo.erro(this, "Erro no banco de dados: " + e.getMessage());
        }
    }

    public boolean foiSalvo() {
        return salvo;
    }
}
