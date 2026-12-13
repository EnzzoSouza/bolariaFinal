package br.unifei.bolaria.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifei.bolaria.model.Cliente;
import java.io.File;
import java.io.FileOutputStream;
import java.util.List;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * RF10 / RNF11: importação de clientes a partir de uma planilha Excel.
 *
 * Os arquivos de teste aqui são gravados no formato .xls (HSSFWorkbook) em vez do .xlsx usado
 * de verdade pela aplicação: {@link ImportacaoService} lê com {@code WorkbookFactory.create},
 * que reconhece os dois formatos pelo mesmo código e pelas mesmas interfaces (Sheet, Row, Cell),
 * então o comportamento testado é o mesmo. A troca evita depender, só nos testes, de bibliotecas
 * adicionais específicas do formato .xlsx (OOXML/XML) além do núcleo do Apache POI.
 */
class ImportacaoServiceTest {

    @TempDir
    File pasta;

    private File planilhaDeTeste(String[] cabecalho, String[][] linhas) throws Exception {
        File arquivo = new File(pasta, "clientes.xls");
        try (HSSFWorkbook pastaExcel = new HSSFWorkbook(); FileOutputStream saida = new FileOutputStream(arquivo)) {
            Sheet planilha = pastaExcel.createSheet("Clientes");
            Row linhaCabecalho = planilha.createRow(0);
            for (int i = 0; i < cabecalho.length; i++) {
                linhaCabecalho.createCell(i).setCellValue(cabecalho[i]);
            }
            for (int l = 0; l < linhas.length; l++) {
                Row linha = planilha.createRow(l + 1);
                for (int c = 0; c < linhas[l].length; c++) {
                    if (linhas[l][c] != null) {
                        linha.createCell(c).setCellValue(linhas[l][c]);
                    }
                }
            }
            pastaExcel.write(saida);
        }
        return arquivo;
    }

    @Test
    void importaLinhasValidasERejeitaLinhasComCampoVazio() throws Exception {
        File arquivo = planilhaDeTeste(
                new String[] { "Nome", "Telefone", "Endereço" },
                new String[][] {
                        { "Maria Silva", "35 99999-0000", "Rua A, 10" },
                        { "João Souza", "", "Rua B, 20" }, // telefone vazio: deve ser rejeitada
                        { "Ana Lima", "35 98888-1111", "Rua C, 30" },
                });
        RepositoriosEmMemoria.Clientes clientes = new RepositoriosEmMemoria.Clientes();
        ImportacaoService service = new ImportacaoService(clientes);

        ResultadoImportacao resultado = service.importarClientes(arquivo);

        assertEquals(2, resultado.getImportados());
        assertEquals(1, resultado.getRejeitados());
        assertEquals(3, resultado.getTotal());
        assertTrue(resultado.getRejeicoes().get(0).contains("Linha 3"));

        List<Cliente> salvos = clientes.listar(null);
        assertEquals(2, salvos.size());
        assertTrue(salvos.stream().anyMatch(c -> c.getNome().equals("Maria Silva")));
        assertTrue(salvos.stream().anyMatch(c -> c.getNome().equals("Ana Lima")));
    }

    @Test
    void linhasEmBrancoSaoIgnoradasSemContarComoRejeitadas() throws Exception {
        File arquivo = planilhaDeTeste(
                new String[] { "Nome", "Telefone", "Endereco" },
                new String[][] {
                        { "Maria Silva", "35999990000", "Rua A, 10" },
                        { null, null, null },
                });
        ImportacaoService service = new ImportacaoService(new RepositoriosEmMemoria.Clientes());

        ResultadoImportacao resultado = service.importarClientes(arquivo);

        assertEquals(1, resultado.getImportados());
        assertEquals(0, resultado.getRejeitados());
        assertEquals(1, resultado.getTotal());
    }

    @Test
    void aceitaCabecalhoSemAcentoEEmOutraOrdem() throws Exception {
        File arquivo = planilhaDeTeste(
                new String[] { "ENDERECO", "nome", "Telefone" },
                new String[][] { { "Rua A, 10", "Maria Silva", "35999990000" } });
        ImportacaoService service = new ImportacaoService(new RepositoriosEmMemoria.Clientes());

        ResultadoImportacao resultado = service.importarClientes(arquivo);

        assertEquals(1, resultado.getImportados());
    }

    @Test
    void planilhaSemAsColunasEsperadasGeraErroClaro() throws Exception {
        File arquivo = planilhaDeTeste(new String[] { "Produto", "Preço" }, new String[][] {});
        ImportacaoService service = new ImportacaoService(new RepositoriosEmMemoria.Clientes());

        RegraNegocioException erro = org.junit.jupiter.api.Assertions.assertThrows(
                RegraNegocioException.class, () -> service.importarClientes(arquivo));
        assertTrue(erro.getMessage().contains("Nome, Telefone e Endereço"));
    }
}
