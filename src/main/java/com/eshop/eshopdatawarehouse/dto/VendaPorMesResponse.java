package com.eshop.eshopdatawarehouse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VendaPorMesResponse {
    private Integer ano;
    private Integer mes;
    private String nomeMes;
    private Long pedidos;
    private Long itensVendidos;
    private BigDecimal faturamento;
}
