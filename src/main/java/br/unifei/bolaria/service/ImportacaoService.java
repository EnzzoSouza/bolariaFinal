package br.unifei.bolaria.service;

import br.unifei.bolaria.model.Cliente;
import br.unifei.bolaria.repository.ClienteRepositorio;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/**
 * RF10 / RNF11: importa o cadastro de clientes de uma planilha Excel (.xlsx), a mesma
 * que o cliente da bolaria já usa hoje (Laboratório 01). A planilha deve ter, na primeira
 * linha, os cabeçalhos "Nome", "Telefone" e "Endereco" (sem acento ou com acento, em
 * qualquer ordem); as linhas seguintes são os clientes a importar.
 *
 * A importação de pedidos históricos não faz parte desta versão: a entrevista do cliente
 * não detalhou um formato para o histórico de pedidos na planilha, e a tentativa de
 * adivinhar um formato poderia importar dados errados sem o cliente perceber. Fica como
 * melhoria futura (seção "Evolução do Sistema" do documento).
 */
public class ImportacaoService {

    private final ClienteRepositorio clientes;

    public ImportacaoService(ClienteRepositorio clientes) {
        this.clientes = clientes;
    }

    public ResultadoImportacao importarClientes(File arquivo) {
        ResultadoImportacao resultado = new ResultadoImportacao();
        try (InputStream entrada = new FileInputStream(arquivo); Workbook pasta = WorkbookFactory.create(entrada)) {
            Sheet planilha = pasta.getSheetAt(0);
            DataFormatter formatador = new DataFormatter();

            Row cabecalho = planilha.getRow(planilha.getFirstRowNum());
            if (cabecalho == null) {
                throw new RegraNegocioException("A planilha está vazia.");
            }
            Map<String, Integer> colunas = mapearColunas(cabecalho, formatador);
            Integer colNome = colunas.get("nome");
            Integer colTelefone = colunas.get("telefone");
            Integer colEndereco = colunas.get("endereco");
            if (colNome == null || colTelefone == null || colEndereco == null) {
                throw new RegraNegocioException(
                        "A primeira linha da planilha precisa ter as colunas Nome, Telefone e Endereço.");
            }

            for (int numeroLinha = cabecalho.getRowNum() + 1; numeroLinha <= planilha.getLastRowNum(); numeroLinha++) {
                Row linha = planilha.getRow(numeroLinha);
                String nome = valor(linha, colNome, formatador);
                String telefone = valor(linha, colTelefone, formatador);
                String endereco = valor(linha, colEndereco, formatador);

                if (nome.isBlank() && telefone.isBlank() && endereco.isBlank()) {
                    continue; // linha em branco (comum no final da planilha): não conta no relatório
                }
                // numeroLinha é 0-based (POI); some 1 para a numeração que o usuário vê na planilha
                int linhaExibida = numeroLinha + 1;
                if (nome.isBlank() || telefone.isBlank() || endereco.isBlank()) {
                    resultado.registrarRejeicao(linhaExibida, "campo obrigatório vazio (nome, telefone ou endereço)");
                    continue;
                }
                clientes.salvar(new Cliente(null, nome.trim(), telefone.trim(), endereco.trim()));
                resultado.registrarImportado();
            }
        } catch (IOException e) {
            throw new RegraNegocioException("Não foi possível ler o arquivo: " + e.getMessage());
        }
        return resultado;
    }

    private Map<String, Integer> mapearColunas(Row cabecalho, DataFormatter formatador) {
        Map<String, Integer> colunas = new HashMap<>();
        for (Cell celula : cabecalho) {
            String titulo = normalizar(formatador.formatCellValue(celula));
            if (titulo.equals("nome")) {
                colunas.put("nome", celula.getColumnIndex());
            } else if (titulo.equals("telefone")) {
                colunas.put("telefone", celula.getColumnIndex());
            } else if (titulo.equals("endereco")) {
                colunas.put("endereco", celula.getColumnIndex());
            }
        }
        return colunas;
    }

    private String valor(Row linha, int indiceColuna, DataFormatter formatador) {
        if (linha == null) {
            return "";
        }
        Cell celula = linha.getCell(indiceColuna);
        return celula == null ? "" : formatador.formatCellValue(celula).trim();
    }

    /** Remove acentos e caixa alta/baixa, para aceitar "Endereço", "ENDERECO", "endereço" etc. */
    private String normalizar(String texto) {
        String semAcento = java.text.Normalizer.normalize(texto.trim().toLowerCase(), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return semAcento;
    }
}
