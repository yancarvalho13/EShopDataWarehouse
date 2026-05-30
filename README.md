# EShop Data Warehouse

Projeto acadêmico de Business Intelligence para uma loja virtual fictícia.  
Demonstra o fluxo completo: **OLTP → ETL → Data Warehouse → API REST analítica**.

---

## Tecnologias

- Java 21 · Spring Boot 4 · Gradle
- PostgreSQL 16 · JPA/Hibernate · JdbcTemplate
- Docker Compose · Scalar (documentação da API)

---

## Como executar com Docker

```bash
# 1. Subir a aplicação e o banco
docker compose up --build

# 2. Popular o Data Warehouse (executar após a aplicação subir)
curl -X POST http://localhost:8080/api/etl/executar

# 3. Consultar relatórios
curl http://localhost:8080/api/relatorios/produtos-mais-vendidos

# 4. Acessar documentação interativa
# Abrir no browser: http://localhost:8080/docs.html
```

> A aplicação popula o banco OLTP automaticamente no startup (DataLoader).  
> O ETL precisa ser acionado manualmente via `POST /api/etl/executar`.

---

## Endpoints

### ETL

| Método | URI | Descrição |
|--------|-----|-----------|
| `POST` | `/api/etl/executar` | Executa o ETL e carrega o Data Warehouse |
| `GET` | `/api/etl/status` | Mostra contagem de registros por tabela do DW |

### Relatórios analíticos

| Método | URI | Descrição |
|--------|-----|-----------|
| `GET` | `/api/relatorios/produtos-mais-vendidos` | Ranking de produtos por quantidade vendida |
| `GET` | `/api/relatorios/categorias-maior-faturamento` | Ranking de categorias por receita |
| `GET` | `/api/relatorios/vendas-por-mes` | Série temporal de vendas mês a mês |
| `GET` | `/api/relatorios/clientes-que-mais-compraram` | Ranking de clientes por total gasto |
| `GET` | `/api/relatorios/faturamento-total` | Soma total de todos os pedidos finalizados |
| `GET` | `/api/relatorios/sazonalidade-produtos` | Quantidade vendida por produto e mês |

---

## Estrutura de camadas

```
src/main/java/com/eshop/eshopdatawarehouse/
│
├── domain/          Entidades JPA (Categoria, Produto, Cliente, Pedido, ItemPedido)
├── repository/      JpaRepository para OLTP + RelatorioRepository com JdbcTemplate para DW
├── service/         EtlService (executa ETL) · RelatorioService (consultas analíticas)
├── controller/      EtlController · RelatorioController (endpoints REST)
├── dto/             Objetos de resposta JSON (um DTO por relatório)
└── infra/           DataLoader — popula o banco OLTP no startup
```

```
src/main/resources/
├── application.yaml         Configuração com suporte a variáveis de ambiente
└── dw/
    ├── 01-create-dw.sql     Criação do schema dw e tabelas dimensionais
    ├── 02-etl-carga.sql     Script SQL do ETL (referência — executado via EtlService)
    └── 03-consultas-analiticas.sql  Consultas analíticas para execução manual
```

---

## Fluxo ETL

O ETL é acionado via `POST /api/etl/executar` e executa 5 passos em ordem, dentro de uma única transação:

```
[OLTP]                        [DW — schema dw]
categorias     ──Passo 1──►   dim_categoria
clientes       ──Passo 2──►   dim_cliente
produtos       ──Passo 3──►   dim_produto       (depende de dim_categoria)
pedidos        ──Passo 4──►   dim_tempo         (somente pedidos FINALIZADOS)
itens_pedido   ──Passo 5──►   fato_vendas       (depende de todas as dim_*)
```

- Idempotente: pode ser executado várias vezes sem duplicar dados
- Filtra apenas pedidos com `status = 'FINALIZADO'`
- Preserva rastreabilidade: cada linha do DW tem `id_*_origem` apontando para o OLTP

---

## Data Warehouse — Esquema Estrela

```
                 ┌─────────────┐
                 │  dim_tempo  │
                 └──────┬──────┘
                        │
┌──────────────┐  ┌─────▼───────────────────────┐  ┌───────────────┐
│  dim_cliente ├──►                              ◄──┤ dim_categoria │
└──────────────┘  │         fato_vendas          │  └───────────────┘
                  │  (grain: 1 linha por item     │
┌──────────────┐  │   de pedido FINALIZADO)      │
│  dim_produto ├──►                              │
└──────────────┘  └─────────────────────────────┘
```

| Tabela | Tipo | Conteúdo principal |
|--------|------|--------------------|
| `fato_vendas` | Fato | `quantidade_vendida`, `valor_unitario`, `valor_total` |
| `dim_cliente` | Dimensão | nome, email, data de cadastro |
| `dim_produto` | Dimensão | nome, descrição, preço (snapshot) |
| `dim_categoria` | Dimensão | nome, descrição |
| `dim_tempo` | Dimensão | data, ano, semestre, trimestre, mês, dia |

---

## Executar localmente sem Docker

Requer PostgreSQL rodando em `localhost:5432` com banco `eshop_db` e usuário `postgres/postgres`.

```bash
./gradlew bootRun
# Após subir:
curl -X POST http://localhost:8080/api/etl/executar
```

```bash
# Rodar os testes
./gradlew test
```

---

## Documentação da API

Acesse `http://localhost:8080/docs.html` após subir a aplicação.  
Interface interativa gerada pelo **Scalar** a partir do arquivo `src/main/resources/static/openapi.yaml`.
