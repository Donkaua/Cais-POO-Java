-- ============================================================
-- CAIS — Consultas do projeto (Banco de Dados Aplicado)
-- SGBD: Microsoft SQL Server 2022
-- Atende: ALIAS em tabelas · ≥2 JOINs na mesma expressão ·
--         funções de agregação (SUM, COUNT, AVG, MAX, MIN)
-- ============================================================

-- ------------------------------------------------------------
-- 1) ALIAS + 2 JOINs + COUNT: nº de matches por demanda,
--    com título da demanda e título do projeto solution.
-- ------------------------------------------------------------
SELECT d.id_demanda          AS id_demanda,
       d.titulo              AS demanda,
       p.titulo              AS projeto,
       COUNT(m.id_match)     AS total_matches
  FROM DEMANDA d
  JOIN MATCHES m ON m.id_demanda = d.id_demanda
  LEFT JOIN PROJETO p ON p.id_projeto = m.id_projeto
 GROUP BY d.id_demanda, d.titulo, p.titulo
 ORDER BY total_matches DESC;

-- ------------------------------------------------------------
-- 2) ALIAS + 3 JOINs + AVG/MAX/MIN: desempenho de score
--    por demanda (média, maior e menor compatibilidade).
-- ------------------------------------------------------------
SELECT d.id_demanda                          AS id_demanda,
       d.titulo                              AS demanda,
       u.nome                                AS empresa,
       ROUND(AVG(m.score_compatibilidade),2) AS score_medio,
       MAX(m.score_compatibilidade)          AS score_max,
       MIN(m.score_compatibilidade)          AS score_min
  FROM DEMANDA d
  JOIN MATCHES m ON m.id_demanda = d.id_demanda
  JOIN USUARIO u ON u.id_usuario = d.id_usuario
  LEFT JOIN PROJETO p ON p.id_projeto = m.id_projeto
 GROUP BY d.id_demanda, d.titulo, u.nome
 ORDER BY score_medio DESC;

-- ------------------------------------------------------------
-- 3) ALIAS + 2 JOINs + SUM/COUNT: conversão match → contato
--    por empresa (indicador de KPI da Estória 9).
-- ------------------------------------------------------------
SELECT u.nome                                        AS empresa,
       COUNT(DISTINCT m.id_match)                    AS total_matches,
       COUNT(DISTINCT c.id_contato)                  AS total_contatos,
       SUM(CASE WHEN c.status_nda = 'ASSINADO' THEN 1 ELSE 0 END) AS ndas_assinados
  FROM USUARIO u
  JOIN DEMANDA d  ON d.id_usuario = u.id_usuario
  JOIN MATCHES m ON m.id_demanda = d.id_demanda
  LEFT JOIN CONTATO c ON c.id_match = m.id_match
 WHERE u.tipo_conta = 'EMPRESA'
 GROUP BY u.nome;

-- ------------------------------------------------------------
-- 4) ALIAS + 2 JOINs + COUNT/AVG: planos ativos por tipo
--    (Estória 11 — monetização).
-- ------------------------------------------------------------
SELECT p.tipo_plano                        AS plano,
       COUNT(*)                            AS total_assinaturas,
       COUNT(DISTINCT p.id_assinante)       AS total_assinantes
  FROM PLANO_ASSINATURA p
  JOIN USUARIO u ON u.id_usuario = p.id_assinante
  LEFT JOIN IMPULSIONAMENTO i ON i.status = 'ATIVO'
 WHERE p.status = 'ATIVO'
 GROUP BY p.tipo_plano
 ORDER BY total_assinaturas DESC;

-- ------------------------------------------------------------
-- 5) ALIAS + 2 JOINs + COUNT: conteúdo por seção do feed
--    e status de moderação.
-- ------------------------------------------------------------
SELECT pu.tipo_conteudo                    AS secao,
       pu.status_moderacao                 AS moderacao,
       COUNT(*)                            AS qtd_conteudos,
       MAX(pu.data_publicacao)             AS ultima_publicacao
  FROM PUBLICACAO pu
  JOIN USUARIO us ON us.id_usuario = pu.id_usuario
  LEFT JOIN LOG_MODERACAO lg ON lg.id_conteudo = pu.id_publicacao
 GROUP BY pu.tipo_conteudo, pu.status_moderacao
 ORDER BY qtd_conteudos DESC;

-- ------------------------------------------------------------
-- 6) Consulta simples com ALIAS: KPIs do período corrente.
-- ------------------------------------------------------------
SELECT k.tipo_kpi     AS indicador,
       k.valor        AS valor,
       k.segmento     AS segmento,
       k.periodo      AS dia
  FROM KPI k
 WHERE k.periodo = CAST(GETDATE() AS DATE)
 ORDER BY k.tipo_kpi;

-- ------------------------------------------------------------
-- 7) MIN + MAX: faixa de scores do motor de matching.
-- ------------------------------------------------------------
SELECT MIN(m.score_compatibilidade) AS menor_score,
       MAX(m.score_compatibilidade) AS maior_score,
       COUNT(m.id_match)            AS total_matches
  FROM MATCHES m;

-- ------------------------------------------------------------
-- 8) ALIAS + 2 JOINs: perfis com nº de projetos publicados
--    (produção acadêmica visível no feed).
-- ------------------------------------------------------------
SELECT pf.id_perfil                 AS perfil,
       us.nome                      AS pesquisador,
       pf.instituicao               AS instituicao,
       COUNT(pj.id_projeto)         AS projetos_publicados
  FROM PERFIL_PESQUISADOR pf
  JOIN USUARIO us ON us.id_usuario = pf.id_usuario
  LEFT JOIN PROJETO pj ON pj.id_perfil = pf.id_perfil
                      AND pj.status_publicacao = 'PUBLICADO'
 GROUP BY pf.id_perfil, us.nome, pf.instituicao
 ORDER BY projetos_publicados DESC;
