package com.eshop.eshopdatawarehouse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProdutoMaisVendidoResponse {
    private String produto;
    private String categoria;
    private Long quantidadeTotal;
    private BigDecimal receitaTotal;
}
