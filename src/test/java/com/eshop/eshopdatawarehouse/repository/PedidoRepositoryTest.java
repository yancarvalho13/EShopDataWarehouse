package com.eshop.eshopdatawarehouse.repository;

import com.eshop.eshopdatawarehouse.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
@Transactional
class PedidoRepositoryTest {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    private Cliente clienteA;
    private Cliente clienteB;
    private Produto produto;

    @BeforeEach
    void setUp() {
        clienteA = clienteRepository.save(new Cliente("Ana", "ana@email.com", LocalDate.now()));
        clienteB = clienteRepository.save(new Cliente("Pedro", "pedro@email.com", LocalDate.now()));

        Categoria categoria = categoriaRepository.save(new Categoria("Eletrônicos", "Gadgets"));
        produto = produtoRepository.save(new Produto("Notebook", "i5", new BigDecimal("2999.90"), 10, categoria));
    }

    private Pedido salvarPedido(Cliente cliente, StatusPedido status) {
        Pedido pedido = new Pedido(cliente);
        pedido.setDataPedido(LocalDateTime.now());
        pedido.setStatus(status);
        pedido.adicionarItem(new ItemPedido(produto, 1, produto.getPreco()));
        pedido.setValorTotal(pedido.calcularTotal());
        return pedidoRepository.save(pedido);
    }

    @Test
    void findByCliente_clienteA_naoRetornaPedidosDoClienteB() {
        salvarPedido(clienteA, StatusPedido.FINALIZADO);
        salvarPedido(clienteB, StatusPedido.FINALIZADO);

        List<Pedido> pedidosA = pedidoRepository.findByCliente(clienteA);

        assertEquals(1, pedidosA.size());
        assertEquals(clienteA.getId(), pedidosA.get(0).getCliente().getId());
    }

    @Test
    void findByStatus_statusFinalizado_retornaApenasFinalizados() {
        salvarPedido(clienteA, StatusPedido.FINALIZADO);
        salvarPedido(clienteB, StatusPedido.ABERTO);

        List<Pedido> finalizados = pedidoRepository.findByStatus(StatusPedido.FINALIZADO);

        assertEquals(1, finalizados.size());
        assertEquals(StatusPedido.FINALIZADO, finalizados.get(0).getStatus());
    }

    @Test
    void findByStatus_statusAberto_retornaApenasAbertos() {
        salvarPedido(clienteA, StatusPedido.FINALIZADO);
        salvarPedido(clienteB, StatusPedido.ABERTO);

        List<Pedido> abertos = pedidoRepository.findByStatus(StatusPedido.ABERTO);

        assertEquals(1, abertos.size());
        assertEquals(StatusPedido.ABERTO, abertos.get(0).getStatus());
    }
}
