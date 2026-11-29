# CAIS — Automação e Desempenho (rotinas T-SQL)

> Implementadas em `backend/src/main/resources/db/migration/V3__automacoes.sql`.

## 1. FUNCTION — `fn_score_compatibilidade(@id_demanda, @id_projeto, @id_perfil)`

- **Retorna:** `DECIMAL(5,2)` entre 0 e 100.
- **Lógica:** 70% do score vem do coeficiente de Jaccard das tags ODS (interseção/união) + 30% se a área do conhecimento da demanda e da solução forem iguais.
- **Uso:** chamada pela stored procedure e referenciada como base do motor de matching em Java (`MatchingService.calcularScore`), garantindo o mesmo critério no banco e na API.

## 2. STORED PROCEDURE — `sp_gerar_matches(@id_demanda)`

- **O que faz:** varre todos os projetos **publicados** e todos os perfis de pesquisador, calcula o score via `fn_score_compatibilidade` e insere em `MATCHES` os pares com score ≥ 40 que ainda não existam (idempotente via `NOT EXISTS`).
- **Uso didático:** executar no SSMS após o seed:
  ```sql
  EXEC sp_gerar_matches @id_demanda = 1;
  ```

## 3. TRIGGER — `trg_auditoria_conteudo`

- **Dispara:** `AFTER INSERT, UPDATE` em `PUBLICACAO`.
- **Ações:**
  1. Se a publicação nasce com `status_moderacao = 'SINALIZADO'`, grava trilha em `LOG_MODERACAO` com `resultado_ia = 'SPAM_SUSPEITO'`.
  2. Se o status de moderação muda (decisão humana), grava nova linha de auditoria com a transição de status.
- **Atende:** Estórias 3 e 10 — auditoria das decisões e trilha de moderação.

## 4. INDEX — `IX_PUBLICACAO_TITULO`

- **Tabela:** `PUBLICACAO` — de maior volume de **consulta alfa** (busca por título com `LIKE` no feed e na busca).
- **Colunas:** `titulo` (chave) + `INCLUDE (tipo_conteudo, status_moderacao, data_publicacao)` para consultas cobertas sem lookup adicional.
- **Complementar:** `IX_USUARIO_NOME` em `USUARIO (nome)` para ordenação/busca alfa por nome.

---

## Checklist do enunciado

| Exigência | Onde está |
|-----------|-----------|
| TRIGGER | `trg_auditoria_conteudo` (+ `trg` auxiliar de KPI citado no plano — absorvido pelo recálculo em `KpiService.recalcular`) |
| FUNCTION | `fn_score_compatibilidade` |
| STORED PROCEDURE | `sp_gerar_matches` |
| INDEX na tabela de maior volume alfa | `IX_PUBLICACAO_TITULO` |
| Autonumeração 1000/10 | `USUARIO.id_usuario IDENTITY(1000,10)` |
| ≥3 registros por tabela | `V2__seed.sql` |
| Consultas com alias, 2+ joins e agregações | `docs/database/consultas.sql` |
