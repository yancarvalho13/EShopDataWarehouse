package com.eshop.eshopdatawarehouse.controller;

import com.eshop.eshopdatawarehouse.dto.*;
import com.eshop.eshopdatawarehouse.service.RelatorioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {

    private final RelatorioService relatorioService;

    public RelatorioController(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping("/produtos-mais-vendidos")
    public ResponseEntity<List<ProdutoMaisVendidoResponse>> produtosMaisVendidos() {
        return ResponseEntity.ok(relatorioService.produtosMaisVendidos());
    }

    @GetMapping("/categorias-maior-faturamento")
    public ResponseEntity<List<CategoriaFaturamentoResponse>> categoriasMaiorFaturamento() {
        return ResponseEntity.ok(relatorioService.categoriasPorFaturamento());
    }

    @GetMapping("/vendas-por-mes")
    public ResponseEntity<List<VendaPorMesResponse>> vendasPorMes() {
        return ResponseEntity.ok(relatorioService.vendasPorMes());
    }

    @GetMapping("/clientes-que-mais-compraram")
    public ResponseEntity<List<ClienteCompraResponse>> clientesQueMaisCompraram() {
        return ResponseEntity.ok(relatorioService.clientesQueMaisCompraram());
    }

    @GetMapping("/faturamento-total")
    public ResponseEntity<FaturamentoTotalResponse> faturamentoTotal() {
        return ResponseEntity.ok(relatorioService.faturamentoTotal());
    }

    @GetMapping("/sazonalidade-produtos")
    public ResponseEntity<List<SazonalidadeProdutoResponse>> sazonalidadeProdutos() {
        return ResponseEntity.ok(relatorioService.sazonalidadeProdutos());
    }
}
