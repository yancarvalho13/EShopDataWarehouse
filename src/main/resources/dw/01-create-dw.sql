-- ============================================================
-- DATA WAREHOUSE — EShop | Esquema Estrela
-- Schema: dw (mesmo banco PostgreSQL que o OLTP)
-- ============================================================

CREATE SCHEMA IF NOT EXISTS dw;

-- ============================================================
-- DIMENSÃO TEMPO
-- Populada a partir de pedidos.data_pedido (TIMESTAMP)
-- Grain: uma data por linha
-- ============================================================
CREATE TABLE IF NOT EXISTS dw.dim_tempo (
    id_dim_tempo        SERIAL          PRIMARY KEY,
    data_completa       DATE            NOT NULL UNIQUE,
    ano                 INTEGER         NOT NULL,
    semestre            INTEGER         NOT NULL,   -- 1 ou 2
    trimestre           INTEGER         NOT NULL,   -- 1, 2, 3 ou 4
    mes                 INTEGER         NOT NULL,   -- 1..12
    nome_mes            VARCHAR(20)     NOT NULL,   -- 'Janeiro'...'Dezembro'
    dia                 INTEGER         NOT NULL,   -- 1..31
    dia_semana          INTEGER         NOT NULL,   -- 0=Domingo..6=Sábado
    nome_dia_semana     VARCHAR(15)     NOT NULL    -- 'Domingo'...'Sábado'
);

-- ============================================================
-- DIMENSÃO CLIENTE
-- Surrogate key independente do OLTP
-- id_cliente_origem: ponte de rastreabilidade ao OLTP
-- ============================================================
CREATE TABLE IF NOT EXISTS dw.dim_cliente (
    id_dim_cliente      SERIAL          PRIMARY KEY,
    id_cliente_origem   BIGINT          NOT NULL,
    nome                VARCHAR(255)    NOT NULL,
    email               VARCHAR(255)    NOT NULL,
    data_cadastro       DATE            NOT NULL
);

-- ============================================================
-- DIMENSÃO CATEGORIA
-- Deve ser carregada antes de dim_produto (FK)
-- ============================================================
CREATE TABLE IF NOT EXISTS dw.dim_categoria (
    id_dim_categoria    SERIAL          PRIMARY KEY,
    id_categoria_origem BIGINT          NOT NULL,
    nome                VARCHAR(255)    NOT NULL,
    descricao           VARCHAR(255)
);

-- ============================================================
-- DIMENSÃO PRODUTO
-- Inclui FK para dim_categoria (desnormalização parcial)
-- preco é o snapshot no momento da carga ETL
-- ============================================================
CREATE TABLE IF NOT EXISTS dw.dim_produto (
    id_dim_produto      SERIAL          PRIMARY KEY,
    id_produto_origem   BIGINT          NOT NULL,
    nome                VARCHAR(255)    NOT NULL,
    descricao           VARCHAR(255),
    preco               NUMERIC(10,2)   NOT NULL,
    id_dim_categoria    INTEGER         NOT NULL
        REFERENCES dw.dim_categoria(id_dim_categoria)
);

-- ============================================================
-- TABELA FATO: FATO_VENDAS
-- Grain: uma linha por itens_pedido de pedidos FINALIZADOS
-- Métricas: quantidade_vendida, valor_unitario, valor_total
-- ============================================================
CREATE TABLE IF NOT EXISTS dw.fato_vendas (
    id_fato             SERIAL          PRIMARY KEY,
    id_dim_cliente      INTEGER         NOT NULL
        REFERENCES dw.dim_cliente(id_dim_cliente),
    id_dim_produto      INTEGER         NOT NULL
        REFERENCES dw.dim_produto(id_dim_produto),
    id_dim_categoria    INTEGER         NOT NULL
        REFERENCES dw.dim_categoria(id_dim_categoria),
    id_dim_tempo        INTEGER         NOT NULL
        REFERENCES dw.dim_tempo(id_dim_tempo),
    id_pedido_origem    BIGINT          NOT NULL,   -- rastreabilidade OLTP
    id_item_origem      BIGINT          NOT NULL,   -- rastreabilidade OLTP
    quantidade_vendida  INTEGER         NOT NULL,
    valor_unitario      NUMERIC(10,2)   NOT NULL,
    valor_total         NUMERIC(10,2)   NOT NULL    -- quantidade * valor_unitario
);
