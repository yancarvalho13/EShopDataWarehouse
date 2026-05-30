package com.eshop.eshopdatawarehouse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SazonalidadeProdutoResponse {
    private String produto;
    private Integer mes;
    private String nomeMes;
    private Long quantidadeTotal;
}
