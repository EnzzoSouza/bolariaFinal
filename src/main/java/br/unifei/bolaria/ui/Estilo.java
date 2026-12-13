package br.unifei.bolaria.ui;

import br.unifei.bolaria.repository.ErroBancoException;
import br.unifei.bolaria.service.RegraNegocioException;
import java.awt.Color;
import java.awt.Component;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;

/** Funções de apoio usadas por todas as telas: formatos, tabelas, mensagens e destaque de campos. */
public final class Estilo {

    public static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    public static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    public static final Color VERMELHO = new Color(200, 30, 30);
    public static final Color FUNDO_URGENTE = new Color(255, 225, 225);
    public static final Color CINZA = new Color(130, 130, 130);

    private static final Border BORDA_ERRO = BorderFactory.createLineBorder(VERMELHO, 2);

    private Estilo() {
    }

    public static String moeda(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(valor).replace('\u00A0', ' ');
    }

    /** Tabela de dados somente leitura. */
    public static DefaultTableModel modeloSomenteLeitura(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    public static JTable tabela(DefaultTableModel modelo) {
        JTable tabela = new JTable(modelo);
        tabela.setRowHeight(26);
        tabela.setFillsViewportHeight(true);
        tabela.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);
        return tabela;
    }

    // ------------------------------------------------------------ mensagens
    public static void erro(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Atenção", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Bolaria", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component pai, String mensagem) {
        return JOptionPane.showConfirmDialog(pai, mensagem, "Confirmação",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /**
     * Executa uma ação da tela mostrando, em uma janela, os erros de regra de negócio
     * e de banco de dados. Retorna true se a ação terminou sem erro.
     */
    public static boolean executar(Component pai, Runnable acao) {
        try {
            acao.run();
            return true;
        } catch (RegraNegocioException e) {
            erro(pai, e.getMessage());
        } catch (ErroBancoException e) {
            erro(pai, "Erro no banco de dados: " + e.getMessage());
        }
        return false;
    }

    // ------------------------------------------------------------ destaque de campos (RNF09)
    public static void marcarErro(javax.swing.JComponent campo) {
        campo.setBorder(BORDA_ERRO);
    }

    /**
     * Confere se todos os campos de texto foram preenchidos. Os vazios ficam com a borda vermelha
     * e os demais voltam à borda padrão. Retorna true se todos estão preenchidos.
     */
    public static boolean obrigatorios(Border bordaPadrao, javax.swing.text.JTextComponent... campos) {
        boolean todosPreenchidos = true;
        for (javax.swing.text.JTextComponent campo : campos) {
            if (campo.getText() == null || campo.getText().isBlank()) {
                marcarErro(campo);
                todosPreenchidos = false;
            } else {
                campo.setBorder(bordaPadrao);
            }
        }
        return todosPreenchidos;
    }
}
