package br.unifei.bolaria;

import br.unifei.bolaria.model.Perfil;
import br.unifei.bolaria.model.Produto;
import br.unifei.bolaria.model.Usuario;
import br.unifei.bolaria.repository.ClienteRepositorio;
import br.unifei.bolaria.repository.PedidoRepositorio;
import br.unifei.bolaria.repository.ProdutoRepositorio;
import br.unifei.bolaria.repository.UsuarioRepositorio;
import br.unifei.bolaria.repository.jdbc.ClienteJdbc;
import br.unifei.bolaria.repository.jdbc.Esquema;
import br.unifei.bolaria.repository.jdbc.PedidoJdbc;
import br.unifei.bolaria.repository.jdbc.ProdutoJdbc;
import br.unifei.bolaria.repository.jdbc.UsuarioJdbc;
import br.unifei.bolaria.security.Senhas;
import br.unifei.bolaria.service.AutenticacaoService;
import br.unifei.bolaria.service.ImportacaoService;
import br.unifei.bolaria.service.PedidoService;
import java.math.BigDecimal;

/** Reúne os objetos compartilhados pelas telas (repositórios e serviços). */
public final class Contexto {

    public static final UsuarioRepositorio USUARIOS = new UsuarioJdbc();
    public static final ClienteRepositorio CLIENTES = new ClienteJdbc();
    public static final ProdutoRepositorio PRODUTOS = new ProdutoJdbc();
    public static final PedidoRepositorio PEDIDOS = new PedidoJdbc();

    public static final AutenticacaoService AUTENTICACAO = new AutenticacaoService(USUARIOS);
    public static final PedidoService PEDIDO_SERVICE = new PedidoService(PEDIDOS, CLIENTES, PRODUTOS);
    public static final ImportacaoService IMPORTACAO_SERVICE = new ImportacaoService(CLIENTES);

    private Contexto() {
    }

    /** Cria as tabelas, os usuários iniciais e alguns produtos de exemplo (somente se ainda não existem). */
    public static void inicializarBanco() {
        Esquema.criarSeNecessario();
        if (USUARIOS.contar() == 0) {
            USUARIOS.salvar(new Usuario(null, "admin", Senhas.gerarHash("admin123"), Perfil.ADMINISTRADOR));
            USUARIOS.salvar(new Usuario(null, "padeiro", Senhas.gerarHash("padeiro123"), Perfil.PADEIRO));
        }
        if (PRODUTOS.contar() == 0) {
            PRODUTOS.salvar(new Produto(null, "Bolo", "Chocolate", "Médio", new BigDecimal("65.00")));
            PRODUTOS.salvar(new Produto(null, "Bolo", "Cenoura com chocolate", "Grande", new BigDecimal("90.00")));
            PRODUTOS.salvar(new Produto(null, "Brigadeiros (cento)", "Tradicional", "Único", new BigDecimal("120.00")));
        }
    }
}
