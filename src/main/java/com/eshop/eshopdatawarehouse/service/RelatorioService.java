package com.eshop.eshopdatawarehouse.service;

import com.eshop.eshopdatawarehouse.dto.*;
import com.eshop.eshopdatawarehouse.repository.RelatorioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RelatorioService {

    private final RelatorioRepository relatorioRepository;

    public RelatorioService(RelatorioRepository relatorioRepository) {
        this.relatorioRepository = relatorioRepository;
    }

    public List<ProdutoMaisVendidoResponse> produtosMaisVendidos() {
        return relatorioRepository.produtosMaisVendidos();
    }

    public List<CategoriaFaturamentoResponse> categoriasPorFaturamento() {
        return relatorioRepository.categoriasPorFaturamento();
    }

    public List<VendaPorMesResponse> vendasPorMes() {
        return relatorioRepository.vendasPorMes();
    }

    public List<ClienteCompraResponse> clientesQueMaisCompraram() {
        return relatorioRepository.clientesQueMaisCompraram();
    }

    public FaturamentoTotalResponse faturamentoTotal() {
        return relatorioRepository.faturamentoTotal();
    }

    public List<SazonalidadeProdutoResponse> sazonalidadeProdutos() {
        return relatorioRepository.sazonalidadeProdutos();
    }
}
