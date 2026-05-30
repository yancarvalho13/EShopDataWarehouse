package com.eshop.eshopdatawarehouse.repository;

import com.eshop.eshopdatawarehouse.dto.*;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class RelatorioRepository {

    private final JdbcTemplate jdbcTemplate;

    public RelatorioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<ProdutoMaisVendidoResponse> produtosMaisVendidos() {
        String sql = """
                SELECT dp.nome                     AS produto,
                       dcat.nome                   AS categoria,
                       SUM(fv.quantidade_vendida)  AS quantidade_total,
                       SUM(fv.valor_total)         AS receita_total
                FROM dw.fato_vendas fv
                JOIN dw.dim_produto   dp   ON fv.id_dim_produto   = dp.id_dim_produto
                JOIN dw.dim_categoria dcat ON fv.id_dim_categoria = dcat.id_dim_categoria
                GROUP BY dp.nome, dcat.nome
                ORDER BY quantidade_total DESC
                """;
        return jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(ProdutoMaisVendidoResponse.class));
    }

    public List<CategoriaFaturamentoResponse> categoriasPorFaturamento() {
        String sql = """
                SELECT dcat.nome                   AS categoria,
                       SUM(fv.valor_total)         AS faturamento_total,
                       SUM(fv.quantidade_vendida)  AS itens_vendidos
                FROM dw.fato_vendas fv
                JOIN dw.dim_categoria dcat ON fv.id_dim_categoria = dcat.id_dim_categoria
                GROUP BY dcat.nome
                ORDER BY faturamento_total DESC
                """;
        return jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(CategoriaFaturamentoResponse.class));
    }

    public List<VendaPorMesResponse> vendasPorMes() {
        String sql = """
                SELECT dt.ano,
                       dt.mes,
                       dt.nome_mes,
                       COUNT(DISTINCT fv.id_pedido_origem) AS pedidos,
                       SUM(fv.quantidade_vendida)          AS itens_vendidos,
                       SUM(fv.valor_total)                 AS faturamento
                FROM dw.fato_vendas fv
                JOIN dw.dim_tempo dt ON fv.id_dim_tempo = dt.id_dim_tempo
                GROUP BY dt.ano, dt.mes, dt.nome_mes
                ORDER BY dt.ano, dt.mes
                """;
        return jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(VendaPorMesResponse.class));
    }

    public List<ClienteCompraResponse> clientesQueMaisCompraram() {
        String sql = """
                SELECT dc.nome                             AS cliente,
                       COUNT(DISTINCT fv.id_pedido_origem) AS pedidos_realizados,
                       SUM(fv.quantidade_vendida)          AS itens_comprados,
                       SUM(fv.valor_total)                 AS total_gasto
                FROM dw.fato_vendas fv
                JOIN dw.dim_cliente dc ON fv.id_dim_cliente = dc.id_dim_cliente
                GROUP BY dc.nome
                ORDER BY total_gasto DESC
                """;
        return jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(ClienteCompraResponse.class));
    }

    public FaturamentoTotalResponse faturamentoTotal() {
        String sql = "SELECT COALESCE(SUM(valor_total), 0) AS total FROM dw.fato_vendas";
        BigDecimal total = jdbcTemplate.queryForObject(sql, BigDecimal.class);
        return new FaturamentoTotalResponse(total);
    }

    public List<SazonalidadeProdutoResponse> sazonalidadeProdutos() {
        String sql = """
                SELECT dp.nome                     AS produto,
                       dt.mes,
                       dt.nome_mes,
                       SUM(fv.quantidade_vendida)  AS quantidade_total
                FROM dw.fato_vendas fv
                JOIN dw.dim_produto dp ON fv.id_dim_produto = dp.id_dim_produto
                JOIN dw.dim_tempo   dt ON fv.id_dim_tempo   = dt.id_dim_tempo
                GROUP BY dp.nome, dt.mes, dt.nome_mes
                ORDER BY quantidade_total DESC
                """;
        return jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(SazonalidadeProdutoResponse.class));
    }

    public Map<String, Long> contagemPorTabela() {
        String sql = """
                SELECT 'dim_categoria' AS tabela, COUNT(*) AS registros FROM dw.dim_categoria
                UNION ALL
                SELECT 'dim_cliente',  COUNT(*) FROM dw.dim_cliente
                UNION ALL
                SELECT 'dim_produto',  COUNT(*) FROM dw.dim_produto
                UNION ALL
                SELECT 'dim_tempo',    COUNT(*) FROM dw.dim_tempo
                UNION ALL
                SELECT 'fato_vendas',  COUNT(*) FROM dw.fato_vendas
                """;
        Map<String, Long> resultado = new LinkedHashMap<>();
        jdbcTemplate.query(sql, rs -> {
            resultado.put(rs.getString("tabela"), rs.getLong("registros"));
        });
        return resultado;
    }
}
