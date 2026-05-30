package com.eshop.eshopdatawarehouse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClienteCompraResponse {
    private String cliente;
    private Long pedidosRealizados;
    private Long itensComprados;
    private BigDecimal totalGasto;
}
