package com.eshop.eshopdatawarehouse.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ItemPedidoTest {

    private Produto produto;

    @BeforeEach
    void setUp() {
        Categoria categoria = new Categoria("Eletrônicos", "Gadgets");
        produto = new Produto("Notebook", "i5 8GB", new BigDecimal("2999.90"), 10, categoria);
    }

    @Test
    void calcularSubtotal_precoInteiroQuantidadeInteira_retornaMultiplicacao() {
        ItemPedido item = new ItemPedido(produto, 3, new BigDecimal("10.00"));
        assertEquals(new BigDecimal("30.00"), item.calcularSubtotal());
    }

    @Test
    void calcularSubtotal_precoDecimalQuantidadeDois_retornaPrecisaoCorreta() {
        ItemPedido item = new ItemPedido(produto, 2, new BigDecimal("9.99"));
        assertEquals(new BigDecimal("19.98"), item.calcularSubtotal());
    }

    @Test
    void construtor_deveInicializarSubtotalAutomaticamente() {
        ItemPedido item = new ItemPedido(produto, 4, new BigDecimal("25.00"));
        assertEquals(new BigDecimal("100.00"), item.getSubtotal());
    }
}
