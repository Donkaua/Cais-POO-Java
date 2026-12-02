# CAIS — Automação e Desempenho (rotinas T-SQL)

> Criadas em V3 e corrigidas em V4 (`backend/src/main/resources/db/migration`).

## 1. FUNCTION — `fn_score_compatibilidade(@id_demanda, @id_projeto, @id_perfil)`

- **Retorna:** `DECIMAL(5,2)` entre 0 e 100.
- **Lógica:** 70% do score vem do coeficiente de Jaccard das tags ODS (interseção/união) + 30% se a área do conhecimento da demanda e da solução forem iguais.
- **Uso:** chamada pela stored procedure. O Java calcula a mesma regra em `ScoreCompatibilidade.calcular` (sem chamar a função SQL diretamente).

## 2. STORED PROCEDURE — `sp_gerar_matches(@id_demanda)`

- **O que faz:** varre todos os projetos **publicados** e perfis de pesquisador públicos ou disponíveis a recrutadores, calcula o score via `fn_score_compatibilidade` e atualiza os scores existentes e insere os pares com score ≥ 40 que ainda não existam (índices únicos e NOT EXISTS).
- **Uso didático:** executar no SSMS após o seed:
  ```sql
  EXEC sp_gerar_matches @id_demanda = 1;
  ```

## 3. TRIGGER — `trg_auditoria_conteudo`

- **Dispara:** `AFTER INSERT, UPDATE` em `PUBLICACAO`.
- **Ações:**
  1. Se a publicação nasce com `status_moderacao = 'SINALIZADO'`, grava trilha em `LOG_MODERACAO` com `resultado_ia = 'SPAM_SUSPEITO'`.
  2. Se o status de moderação muda, grava a transição; o serviço Java registra separadamente a decisão humana quando houver.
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


## Revisão V4
A migration `V4__correcoes_integridade.sql` substitui a função, procedure e trigger. Score = 70 × interseção / união das ODS + 30 se área igual; IDs BIGINT. A procedure é uma rotina administrativa de BD, separada da API; atualiza os scores de candidatos elegíveis e evita duplicatas. O trigger registra transições sem atribuir uma decisão humana inexistente.
