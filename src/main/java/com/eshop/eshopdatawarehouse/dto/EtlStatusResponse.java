package com.eshop.eshopdatawarehouse.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EtlStatusResponse {
    private String status;
    private LocalDateTime ultimaExecucao;
    private Map<String, Long> contagemPorTabela;
}
