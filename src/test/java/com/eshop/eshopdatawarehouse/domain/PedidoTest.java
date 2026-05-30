package com.eshop.eshopdatawarehouse.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PedidoTest {

    private Pedido pedido;
    private Produto produto;

    @BeforeEach
    void setUp() {
        Cliente cliente = new Cliente("Ana Silva", "ana@email.com", LocalDate.now());
        pedido = new Pedido(cliente);

        Categoria categoria = new Categoria("Eletrônicos", "Gadgets");
        produto = new Produto("Notebook", "i5 8GB", new BigDecimal("2999.90"), 10, categoria);
    }

    // --- calcularTotal() ---

    @Test
    void calcularTotal_semItens_retornaZero() {
        assertEquals(BigDecimal.ZERO, pedido.calcularTotal());
    }

    @Test
    void calcularTotal_umItem_retornaSubtotalDoItem() {
        pedido.adicionarItem(new ItemPedido(produto, 2, new BigDecimal("50.00")));
        assertEquals(new BigDecimal("100.00"), pedido.calcularTotal());
    }

    @Test
    void calcularTotal_multiplosItens_retornaSomaDosSubtotais() {
        pedido.adicionarItem(new ItemPedido(produto, 1, new BigDecimal("30.00")));
        pedido.adicionarItem(new ItemPedido(produto, 2, new BigDecimal("10.00")));
        pedido.adicionarItem(new ItemPedido(produto, 3, new BigDecimal("5.00")));
        // 30 + 20 + 15 = 65
        assertEquals(new BigDecimal("65.00"), pedido.calcularTotal());
    }

    // --- adicionarItem() ---

    @Test
    void adicionarItem_itemValido_adicionadoNaLista() {
        pedido.adicionarItem(new ItemPedido(produto, 1, new BigDecimal("100.00")));
        assertEquals(1, pedido.getItens().size());
    }

    @Test
    void adicionarItem_itemValido_itemApontaParaEstePedido() {
        ItemPedido item = new ItemPedido(produto, 1, new BigDecimal("100.00"));
        pedido.adicionarItem(item);
        assertSame(pedido, item.getPedido());
    }

    @Test
    void adicionarItem_quantidadeZero_lancaIllegalArgumentException() {
        ItemPedido item = new ItemPedido(produto, 1, new BigDecimal("100.00"));
        item.setQuantidade(0);
        assertThrows(IllegalArgumentException.class, () -> pedido.adicionarItem(item));
    }

    @Test
    void adicionarItem_quantidadeNegativa_lancaIllegalArgumentException() {
        ItemPedido item = new ItemPedido(produto, 1, new BigDecimal("100.00"));
        item.setQuantidade(-1);
        assertThrows(IllegalArgumentException.class, () -> pedido.adicionarItem(item));
    }

    @Test
    void adicionarItem_precoZero_lancaIllegalArgumentException() {
        ItemPedido item = new ItemPedido(produto, 1, new BigDecimal("100.00"));
        item.setPrecoUnitario(BigDecimal.ZERO);
        assertThrows(IllegalArgumentException.class, () -> pedido.adicionarItem(item));
    }

    @Test
    void adicionarItem_precoNegativo_lancaIllegalArgumentException() {
        ItemPedido item = new ItemPedido(produto, 1, new BigDecimal("100.00"));
        item.setPrecoUnitario(new BigDecimal("-10.00"));
        assertThrows(IllegalArgumentException.class, () -> pedido.adicionarItem(item));
    }

    // --- validarParaFinalizar() ---

    @Test
    void validarParaFinalizar_comItens_naoLancaExcecao() {
        pedido.adicionarItem(new ItemPedido(produto, 1, new BigDecimal("100.00")));
        assertDoesNotThrow(() -> pedido.validarParaFinalizar());
    }

    @Test
    void validarParaFinalizar_semItens_lancaIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> pedido.validarParaFinalizar());
    }

    // --- construtor ---

    @Test
    void construtor_novoPedido_statusDeveSerAberto() {
        assertEquals(StatusPedido.ABERTO, pedido.getStatus());
    }
}
