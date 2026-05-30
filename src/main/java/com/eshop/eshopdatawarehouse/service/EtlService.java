package com.eshop.eshopdatawarehouse.service;

import com.eshop.eshopdatawarehouse.dto.EtlStatusResponse;
import com.eshop.eshopdatawarehouse.repository.RelatorioRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class EtlService {

    private final JdbcTemplate jdbcTemplate;
    private final RelatorioRepository relatorioRepository;

    private LocalDateTime ultimaExecucao;

    public EtlService(JdbcTemplate jdbcTemplate, RelatorioRepository relatorioRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.relatorioRepository = relatorioRepository;
    }

    // ── Passo 1 ──────────────────────────────────────────────
    private static final String ETL_DIM_CATEGORIA = """
            INSERT INTO dw.dim_categoria (id_categoria_origem, nome, descricao)
            SELECT id, nome, descricao
            FROM categorias
            WHERE id NOT IN (SELECT id_categoria_origem FROM dw.dim_categoria)
            """;

    // ── Passo 2 ──────────────────────────────────────────────
    private static final String ETL_DIM_CLIENTE = """
            INSERT INTO dw.dim_cliente (id_cliente_origem, nome, email, data_cadastro)
            SELECT id, nome, email, data_cadastro
            FROM clientes
            WHERE id NOT IN (SELECT id_cliente_origem FROM dw.dim_cliente)
            """;

    // ── Passo 3 ──────────────────────────────────────────────
    private static final String ETL_DIM_PRODUTO = """
            INSERT INTO dw.dim_produto (id_produto_origem, nome, descricao, preco, id_dim_categoria)
            SELECT p.id,
                   p.nome,
                   p.descricao,
                   p.preco,
                   dc.id_dim_categoria
            FROM produtos p
            JOIN dw.dim_categoria dc ON p.categoria_id = dc.id_categoria_origem
            WHERE p.id NOT IN (SELECT id_produto_origem FROM dw.dim_produto)
            """;

    // ── Passo 4 ──────────────────────────────────────────────
    private static final String ETL_DIM_TEMPO = """
            INSERT INTO dw.dim_tempo (
                data_completa, ano, semestre, trimestre,
                mes, nome_mes, dia, dia_semana, nome_dia_semana
            )
            SELECT DISTINCT
                DATE(data_pedido)                                                AS data_completa,
                EXTRACT(YEAR    FROM data_pedido)::INTEGER                       AS ano,
                CASE WHEN EXTRACT(MONTH FROM data_pedido) <= 6 THEN 1 ELSE 2 END AS semestre,
                EXTRACT(QUARTER FROM data_pedido)::INTEGER                       AS trimestre,
                EXTRACT(MONTH   FROM data_pedido)::INTEGER                       AS mes,
                TO_CHAR(data_pedido, 'TMMonth')                                  AS nome_mes,
                EXTRACT(DAY     FROM data_pedido)::INTEGER                       AS dia,
                EXTRACT(DOW     FROM data_pedido)::INTEGER                       AS dia_semana,
                TO_CHAR(data_pedido, 'TMDay')                                    AS nome_dia_semana
            FROM pedidos
            WHERE status = 'FINALIZADO'
              AND DATE(data_pedido) NOT IN (SELECT data_completa FROM dw.dim_tempo)
            """;

    // ── Passo 5 ──────────────────────────────────────────────
    private static final String ETL_FATO_VENDAS = """
            INSERT INTO dw.fato_vendas (
                id_dim_cliente, id_dim_produto, id_dim_categoria, id_dim_tempo,
                id_pedido_origem, id_item_origem,
                quantidade_vendida, valor_unitario, valor_total
            )
            SELECT dc.id_dim_cliente,
                   dp.id_dim_produto,
                   dcat.id_dim_categoria,
                   dt.id_dim_tempo,
                   pe.id                AS id_pedido_origem,
                   ip.id                AS id_item_origem,
                   ip.quantidade        AS quantidade_vendida,
                   ip.preco_unitario    AS valor_unitario,
                   ip.subtotal          AS valor_total
            FROM itens_pedido ip
            JOIN pedidos          pe   ON ip.pedido_id    = pe.id
            JOIN clientes         cl   ON pe.cliente_id   = cl.id
            JOIN produtos         pr   ON ip.produto_id   = pr.id
            JOIN categorias       cat  ON pr.categoria_id = cat.id
            JOIN dw.dim_cliente   dc   ON cl.id           = dc.id_cliente_origem
            JOIN dw.dim_produto   dp   ON pr.id           = dp.id_produto_origem
            JOIN dw.dim_categoria dcat ON cat.id          = dcat.id_categoria_origem
            JOIN dw.dim_tempo     dt   ON DATE(pe.data_pedido) = dt.data_completa
            WHERE pe.status = 'FINALIZADO'
              AND ip.id NOT IN (SELECT id_item_origem FROM dw.fato_vendas)
            """;

    @Transactional
    public EtlStatusResponse executarEtl() {
        jdbcTemplate.update(ETL_DIM_CATEGORIA);
        jdbcTemplate.update(ETL_DIM_CLIENTE);
        jdbcTemplate.update(ETL_DIM_PRODUTO);
        jdbcTemplate.update(ETL_DIM_TEMPO);
        jdbcTemplate.update(ETL_FATO_VENDAS);
        ultimaExecucao = LocalDateTime.now();

        return EtlStatusResponse.builder()
                .status("ETL executado com sucesso")
                .ultimaExecucao(ultimaExecucao)
                .contagemPorTabela(relatorioRepository.contagemPorTabela())
                .build();
    }

    public EtlStatusResponse obterStatus() {
        Long registros = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM dw.fato_vendas", Long.class);
        String status = (registros != null && registros > 0)
                ? "DW carregado (" + registros + " registros em fato_vendas)"
                : "DW vazio — execute POST /api/etl/executar";

        return EtlStatusResponse.builder()
                .status(status)
                .ultimaExecucao(ultimaExecucao)
                .contagemPorTabela(relatorioRepository.contagemPorTabela())
                .build();
    }
}
