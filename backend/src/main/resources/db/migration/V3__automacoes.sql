-- ============================================================
-- CAIS — Flyway V3: rotinas de automação e desempenho
-- TRIGGER · FUNCTION · STORED PROCEDURE · INDEX
-- ============================================================

-- ------------------------------------------------------------
-- FUNCTION: score de compatibilidade demanda × projeto/perfil
-- (overlap de ODS + igualdade de área do conhecimento)
-- Usada pelo motor de matching (Java) e pelo procedure abaixo.
-- ------------------------------------------------------------
CREATE FUNCTION fn_score_compatibilidade (
    @id_demanda INT,
    @id_projeto INT = NULL,
    @id_perfil  INT = NULL
)
RETURNS DECIMAL(5,2)
AS
BEGIN
    DECLARE @score DECIMAL(5,2) = 0;
    DECLARE @area_demanda VARCHAR(120);
    DECLARE @area_solucao VARCHAR(120);
    DECLARE @ods_demanda INT;
    DECLARE @ods_solucao INT;
    DECLARE @total_ods INT;
    DECLARE @ods_comuns INT;

    SELECT @area_demanda = d.area_conhecimento
      FROM demanda d WHERE d.id_demanda = @id_demanda;

    IF @id_projeto IS NOT NULL
        SELECT @area_solucao = p.area_conhecimento FROM projeto p WHERE p.id_projeto = @id_projeto;
    ELSE IF @id_perfil IS NOT NULL
        SELECT @area_solucao = pf.area_conhecimento FROM perfil_pesquisador pf WHERE pf.id_perfil = @id_perfil;

    -- ODS em comum
    SELECT @ods_demanda = COUNT(*) FROM demanda_ods WHERE id_demanda = @id_demanda;

    IF @id_projeto IS NOT NULL
        SELECT @ods_solucao = COUNT(*) FROM projeto_ods WHERE id_projeto = @id_projeto;
    ELSE IF @id_perfil IS NOT NULL
        SELECT @ods_solucao = COUNT(*) FROM perfil_ods WHERE id_perfil = @id_perfil;
    ELSE
        RETURN 0;

    SET @total_ods = @ods_demanda + @ods_solucao;
    SET @ods_comuns = 0;

    IF @id_projeto IS NOT NULL
        SELECT @ods_comuns = COUNT(*)
          FROM demanda_ods do
          JOIN projeto_ods po ON po.ods = do.ods
         WHERE do.id_demanda = @id_demanda AND po.id_projeto = @id_projeto;
    ELSE
        SELECT @ods_comuns = COUNT(*)
          FROM demanda_ods do
          JOIN perfil_ods po ON po.ods = do.ods
         WHERE do.id_demanda = @id_demanda AND po.id_perfil = @id_perfil;

    -- 70% do score vem de ODS em comum (Jaccard) + 30% de área igual
    IF @total_ods > 0
        SET @score = 70.0 * (CAST(@ods_comuns AS DECIMAL(5,2)) / @total_ods);

    IF @area_demanda IS NOT NULL AND @area_solucao IS NOT NULL
       AND LOWER(@area_demanda) = LOWER(@area_solucao)
        SET @score = @score + 30.0;

    RETURN ROUND(LEAST(100, @score), 2);
END;
GO

-- ------------------------------------------------------------
-- STORED PROCEDURE: gera matches de uma demanda contra todos
-- os projetos publicados e perfis, usando a function acima.
-- ------------------------------------------------------------
CREATE PROCEDURE sp_gerar_matches
    @id_demanda INT
AS
BEGIN
    SET NOCOUNT ON;

    -- Matches com projetos publicados
    INSERT INTO matches (id_demanda, id_projeto, id_perfil, score_compatibilidade, justificativa_ia)
    SELECT d.id_demanda,
           p.id_projeto,
           NULL,
           dbo.fn_score_compatibilidade(d.id_demanda, p.id_projeto, NULL),
           'Score calculado por overlap de ODS e área do conhecimento (procedure sp_gerar_matches).'
      FROM demanda d
      JOIN projeto p ON p.status_publicacao = 'PUBLICADO'
     WHERE d.id_demanda = @id_demanda
       AND dbo.fn_score_compatibilidade(d.id_demanda, p.id_projeto, NULL) >= 40
       AND NOT EXISTS (
            SELECT 1 FROM matches m
             WHERE m.id_demanda = d.id_demanda AND m.id_projeto = p.id_projeto
       );

    -- Matches com perfis de pesquisador
    INSERT INTO matches (id_demanda, id_projeto, id_perfil, score_compatibilidade, justificativa_ia)
    SELECT d.id_demanda,
           NULL,
           pf.id_perfil,
           dbo.fn_score_compatibilidade(d.id_demanda, NULL, pf.id_perfil),
           'Score calculado por overlap de ODS e área do conhecimento (procedure sp_gerar_matches).'
      FROM demanda d
      JOIN perfil_pesquisador pf ON 1 = 1
     WHERE d.id_demanda = @id_demanda
       AND dbo.fn_score_compatibilidade(d.id_demanda, NULL, pf.id_perfil) >= 40
       AND NOT EXISTS (
            SELECT 1 FROM matches m
             WHERE m.id_demanda = d.id_demanda AND m.id_perfil = pf.id_perfil
       );
END;
GO

-- ------------------------------------------------------------
-- TRIGGER: auditoria automática de moderação
-- Ao publicar conteúdo sinalizado ou alterar status de moderação,
-- registra trilha em LOG_MODERACAO (Estórias 3 e 10).
-- ------------------------------------------------------------
CREATE TRIGGER trg_auditoria_conteudo
ON publicacao
AFTER INSERT, UPDATE
AS
BEGIN
    SET NOCOUNT ON;

    -- Conteúdo sinalizado inserido já vem marcado
    INSERT INTO log_moderacao (id_conteudo, resultado_ia, decisao_humana, responsavel, observacao)
    SELECT i.id_publicacao,
           'SPAM_SUSPEITO',
           NULL,
           NULL,
           'Trigger trg_auditoria_conteudo: publicação sinalizada na inserção.'
      FROM inserted i
     WHERE i.status_moderacao = 'SINALIZADO'
       AND NOT EXISTS (
            SELECT 1 FROM log_moderacao l
             WHERE l.id_conteudo = i.id_publicacao
               AND l.observacao LIKE 'Trigger trg_auditoria_conteudo%'
       );

    -- Mudança de status de moderação (decisão humana registrada)
    INSERT INTO log_moderacao (id_conteudo, resultado_ia, decisao_humana, responsavel, observacao)
    SELECT i.id_publicacao,
           'REVISAO_MANUAL',
           i.status_moderacao,
           NULL,
           'Trigger trg_auditoria_conteudo: status de moderação alterado de '
             + ISNULL(u.status_moderacao, '?') + ' para ' + i.status_moderacao + '.'
      FROM inserted i
      JOIN deleted u ON u.id_publicacao = i.id_publicacao
     WHERE i.status_moderacao <> u.status_moderacao
       AND NOT EXISTS (
            SELECT 1 FROM log_moderacao l
             WHERE l.id_conteudo = i.id_publicacao
               AND l.observacao LIKE 'Trigger trg_auditoria_conteudo: status de moderação alterado%'
               AND l.observacao LIKE '%' + i.status_moderacao + '.'
       );
END;
GO

-- ------------------------------------------------------------
-- INDEX: tabela de maior volume de consulta alfa (busca por título)
-- ------------------------------------------------------------
CREATE INDEX IX_PUBLICACAO_TITULO
ON publicacao (titulo)
INCLUDE (tipo_conteudo, status_moderacao, data_publicacao);
GO

-- Índice complementar de apoio à busca por nome (mesma natureza alfa)
CREATE INDEX IX_USUARIO_NOME
ON usuario (nome);
GO
