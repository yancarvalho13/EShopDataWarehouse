-- ============================================================
-- CONSULTAS ANALÍTICAS — Data Warehouse EShop
-- Execute APÓS 02-etl-carga.sql
-- ============================================================

-- ------------------------------------------------------------
-- 1. Faturamento total por categoria (ranking)
-- Responde: Quais categorias tiveram maior receita?
-- ------------------------------------------------------------
SELECT
    dcat.nome                   AS categoria,
    SUM(fv.valor_total)         AS faturamento_total,
    SUM(fv.quantidade_vendida)  AS itens_vendidos
FROM dw.fato_vendas fv
JOIN dw.dim_categoria dcat ON fv.id_dim_categoria = dcat.id_dim_categoria
GROUP BY dcat.nome
ORDER BY faturamento_total DESC;

-- ------------------------------------------------------------
-- 2. Produtos mais vendidos (por quantidade)
-- Responde: Quais produtos saíram mais do estoque?
-- ------------------------------------------------------------
SELECT
    dp.nome                     AS produto,
    dcat.nome                   AS categoria,
    SUM(fv.quantidade_vendida)  AS quantidade_total,
    SUM(fv.valor_total)         AS receita_total
FROM dw.fato_vendas fv
JOIN dw.dim_produto   dp   ON fv.id_dim_produto   = dp.id_dim_produto
JOIN dw.dim_categoria dcat ON fv.id_dim_categoria = dcat.id_dim_categoria
GROUP BY dp.nome, dcat.nome
ORDER BY quantidade_total DESC;

-- ------------------------------------------------------------
-- 3. Faturamento mensal (série temporal)
-- Responde: Em quais meses houve maior volume de vendas?
-- ------------------------------------------------------------
SELECT
    dt.ano,
    dt.mes,
    dt.nome_mes,
    COUNT(DISTINCT fv.id_pedido_origem) AS pedidos,
    SUM(fv.quantidade_vendida)          AS itens_vendidos,
    SUM(fv.valor_total)                 AS faturamento
FROM dw.fato_vendas fv
JOIN dw.dim_tempo dt ON fv.id_dim_tempo = dt.id_dim_tempo
GROUP BY dt.ano, dt.mes, dt.nome_mes
ORDER BY dt.ano, dt.mes;

-- ------------------------------------------------------------
-- 4. Clientes que mais compraram (ranking de clientes)
-- Responde: Quais são os melhores clientes?
-- ------------------------------------------------------------
SELECT
    dc.nome                             AS cliente,
    COUNT(DISTINCT fv.id_pedido_origem) AS pedidos_realizados,
    SUM(fv.quantidade_vendida)          AS itens_comprados,
    SUM(fv.valor_total)                 AS total_gasto
FROM dw.fato_vendas fv
JOIN dw.dim_cliente dc ON fv.id_dim_cliente = dc.id_dim_cliente
GROUP BY dc.nome
ORDER BY total_gasto DESC;

-- ------------------------------------------------------------
-- 5. Faturamento por categoria e mês (análise cruzada)
-- Responde: Como cada categoria se comportou ao longo do tempo?
-- ------------------------------------------------------------
SELECT
    dt.ano,
    dt.mes,
    dt.nome_mes,
    dcat.nome            AS categoria,
    SUM(fv.valor_total)  AS faturamento
FROM dw.fato_vendas fv
JOIN dw.dim_tempo     dt   ON fv.id_dim_tempo     = dt.id_dim_tempo
JOIN dw.dim_categoria dcat ON fv.id_dim_categoria = dcat.id_dim_categoria
GROUP BY dt.ano, dt.mes, dt.nome_mes, dcat.nome
ORDER BY dt.ano, dt.mes, faturamento DESC;

-- ------------------------------------------------------------
-- 6. Ticket médio por pedido
-- Responde: Qual o valor médio dos pedidos finalizados?
-- ------------------------------------------------------------
SELECT
    ROUND(
        SUM(fv.valor_total) / COUNT(DISTINCT fv.id_pedido_origem),
        2
    ) AS ticket_medio
FROM dw.fato_vendas fv;

-- ------------------------------------------------------------
-- 7. Faturamento por trimestre
-- Responde: Qual trimestre foi mais forte?
-- ------------------------------------------------------------
SELECT
    dt.ano,
    dt.trimestre,
    SUM(fv.valor_total)  AS faturamento
FROM dw.fato_vendas fv
JOIN dw.dim_tempo dt ON fv.id_dim_tempo = dt.id_dim_tempo
GROUP BY dt.ano, dt.trimestre
ORDER BY dt.ano, dt.trimestre;
