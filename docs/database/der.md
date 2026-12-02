# CAIS — Modelo Conceitual (DER)

> Projeto Integrador — Banco de Dados Aplicado · Período 2 · Ciclo 3
> Derivado do *Levantamento de Requisitos* (Estórias 1–11).

## Diagrama de Entidades e Relacionamentos

```mermaid
erDiagram
    USUARIO ||--o{ PERFIL_PESQUISADOR : "possui (cascade)"
    USUARIO ||--o{ PUBLICACAO : "publica"
    USUARIO ||--o{ DEMANDA : "cadastra"
    USUARIO ||--o{ CONTATO : "origem/destino"
    USUARIO ||--o{ PLANO_ASSINATURA : "assina"
    USUARIO ||--o{ LOG_MODERACAO : "decide (responsavel)"

    PERFIL_PESQUISADOR ||--o{ PROJETO : "vincula"
    PERFIL_PESQUISADOR }o--o{ ODS : "PERFIL_ODS (N:N)"

    PROJETO }o--o{ ODS : "PROJETO_ODS (N:N)"
    DEMANDA }o--o{ ODS : "DEMANDA_ODS (N:N)"

    DEMANDA ||--o{ MATCH : "gera"
    PROJETO ||--o{ MATCH : "solução"
    PERFIL_PESQUISADOR ||--o{ MATCH : "solução"

    MATCH ||--o{ CONTATO : "origina"
    MATCH ||--o{ CONTRATACAO : "vincula"

    CONTATO ||--o| NDA : "exige (1:1)"
    PUBLICACAO ||--o{ IMPULSIONAMENTO : "recebe"
    PUBLICACAO ||--o{ LOG_MODERACAO : "auditada"
```

## Entidades (13 + 3 associativas)

| # | Entidade | Estória | Descrição |
|---|----------|---------|-----------|
| 1 | **USUARIO** | transversal | Conta autenticada com `tipo_conta` (PESQUISADOR, EMPRESA, GOVERNO, INSTITUICAO, ADMIN) |
| 2 | **PERFIL_PESQUISADOR** | 1 | Currículo vivo com visibilidade campo a campo (LGPD) |
| 3 | **PROJETO** | 2 | Pesquisa com resumo acadêmico + tradução IA |
| 4 | **PUBLICACAO** | 3 | Itens do feed segmentado (PESQUISA, EDITAL, VAGA, BOLSA, DEMANDA) |
| 5 | **DEMANDA** | 5 | Desafio/problema/edital/vaga/bolsa de empresa ou governo |
| 6 | **MATCH** (tabela `MATCHES`) | 6 | Score + justificativa IA entre demanda e solução |
| 7 | **CONTATO** | 7 | Solicitação de contato direto |
| 8 | **NDA** | 7 | Acordo de confidencialidade (1:1 com CONTATO) |
| 9 | **CONTRATACAO** | 8 | Candidatura/convite vinculado a match válido |
| 10 | **PLANO_ASSINATURA** | 11 | PLUS, INSTITUCIONAL, B2B |
| 11 | **IMPULSIONAMENTO** | 11 | Conteúdo patrocinado (nunca altera score) |
| 12 | **LOG_MODERACAO** | 3/10 | Trilha de auditoria: IA + decisão humana |
| 13 | **KPI** | 9 | Indicadores de impacto e atividade |

**Associativas (N:N):** `PERFIL_ODS`, `PROJETO_ODS`, `DEMANDA_ODS` — tags ODS.

## Relacionamentos obrigatórios do enunciado

- **≥ 5 entidades** → 13 ✓
- **≥ 1 relacionamento N:N** → DEMANDA × PROJETO/PERFIL (via MATCH); DEMANDA × ODS; PROJETO × ODS; PERFIL × ODS ✓

## Regras de negócio refletidas no modelo

1. `USUARIO.id_usuario` é **autonumeração IDENTITY(1000, 10)**.
2. `PERFIL_PESQUISADOR.id_usuario` — FK **ON DELETE CASCADE** + UNIQUE (1 perfil/usuário).
3. `MATCHES` aceita `id_projeto` **ou** `id_perfil` (CHECK) — solução polimórfica sem quebrar integridade referencial.
4. `NDA.id_contato` UNIQUE — no máximo um NDA por contato.
5. `KPI` UNIQUE (tipo, período, segmento) — upsert de indicadores.
6. Score de match entre 0 e 100 (CHECK); impulsionamento é entidade separada (**separação técnica** entre matching e publicidade paga).


**Revisão V4:** um match se relaciona a exatamente um candidato (projeto OU perfil). O NDA mantém a relação 1:1 com contato e registra o aceite de cada participante separadamente.
