package br.unifei.bolaria.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import br.unifei.bolaria.model.Cliente;
import br.unifei.bolaria.model.Pedido;
import br.unifei.bolaria.model.Produto;
import br.unifei.bolaria.model.StatusPedido;
import br.unifei.bolaria.repository.ClienteRepositorio;
import br.unifei.bolaria.repository.PedidoRepositorio;
import br.unifei.bolaria.repository.ProdutoRepositorio;

final class RepositoriosEmMemoria {

    private RepositoriosEmMemoria() {
    }

    static class Clientes implements ClienteRepositorio {
        private final Map<Long, Cliente> dados = new HashMap<>();
        private long proximoId = 1;

        @Override
        public Cliente salvar(Cliente cliente) {
            if (cliente.getId() == null) {
                cliente.setId(proximoId++);
            }
            dados.put(cliente.getId(), cliente);
            return cliente;
        }

        @Override
        public Optional<Cliente> buscar(long id) {
            return Optional.ofNullable(dados.get(id));
        }

        @Override
        public List<Cliente> listar(String busca) {
            return new ArrayList<>(dados.values());
        }

        @Override
        public void excluir(long id) {
            dados.remove(id);
        }
    }

    static class Produtos implements ProdutoRepositorio {
        private final Map<Long, Produto> dados = new HashMap<>();
        private long proximoId = 1;

        @Override
        public Produto salvar(Produto produto) {
            if (produto.getId() == null) {
                produto.setId(proximoId++);
            }
            dados.put(produto.getId(), produto);
            return produto;
        }

        @Override
        public Optional<Produto> buscar(long id) {
            return Optional.ofNullable(dados.get(id));
        }

        @Override
        public List<Produto> listar() {
            return new ArrayList<>(dados.values());
        }

        @Override
        public long contar() {
            return dados.size();
        }

        @Override
        public void excluir(long id) {
            dados.remove(id);
        }
    }

    static class Pedidos implements PedidoRepositorio {
        private final Map<Long, Pedido> dados = new HashMap<>();
        private long proximoId = 1;

        @Override
        public Pedido salvar(Pedido pedido) {
            pedido.setId(proximoId++);
            dados.put(pedido.getId(), pedido);
            return pedido;
        }

        @Override
        public void atualizarStatus(long id, StatusPedido status) {
            dados.get(id).setStatus(status);
        }

        @Override
        public void atualizarDataEntrega(long id, LocalDateTime dataEntrega) {
            dados.get(id).setDataEntrega(dataEntrega);
        }

        @Override
        public Optional<Pedido> buscar(long id) {
            return Optional.ofNullable(dados.get(id));
        }

        @Override
        public List<Pedido> listarTodos() {
            List<Pedido> lista = new ArrayList<>(dados.values());
            lista.sort(Comparator.comparing(Pedido::getDataEntrega).reversed());
            return lista;
        }

        @Override
        public List<Pedido> listarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
            List<Pedido> lista = new ArrayList<>();
            for (Pedido p : dados.values()) {
                if (!p.getDataEntrega().isBefore(inicio) && p.getDataEntrega().isBefore(fim)) {
                    lista.add(p);
                }
            }
            lista.sort(Comparator.comparing(Pedido::getDataEntrega));
            return lista;
        }

        @Override
        public List<Pedido> listarPorCliente(long clienteId) {
            List<Pedido> lista = new ArrayList<>();
            for (Pedido p : dados.values()) {
                if (p.getCliente().getId() == clienteId) {
                    lista.add(p);
                }
            }
            lista.sort(Comparator.comparing(Pedido::getDataEntrega).reversed());
            return lista;
        }
    }
}
