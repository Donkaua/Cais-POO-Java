-- CAIS: correcoes incrementais. Nenhum registro e apagado.
-- Registros invalidos/duplicados impedem a migracao em vez de apagar historico.
ALTER TABLE dbo.matches DROP CONSTRAINT CK_MATCH_SOLUCAO;
ALTER TABLE dbo.matches WITH CHECK ADD CONSTRAINT CK_MATCH_SOLUCAO CHECK (
    (id_projeto IS NOT NULL AND id_perfil IS NULL) OR (id_projeto IS NULL AND id_perfil IS NOT NULL));
CREATE UNIQUE INDEX UX_MATCH_DEMANDA_PROJETO ON dbo.matches(id_demanda,id_projeto) WHERE id_projeto IS NOT NULL;
CREATE UNIQUE INDEX UX_MATCH_DEMANDA_PERFIL ON dbo.matches(id_demanda,id_perfil) WHERE id_perfil IS NOT NULL;
ALTER TABLE dbo.nda ADD assinatura_origem DATETIME2 NULL, assinatura_destino DATETIME2 NULL;
GO
-- Assinaturas antigas nao comprovam duas partes: solicitar novamente.
UPDATE dbo.nda SET status='PENDENTE', data_assinatura=NULL WHERE status='ASSINADO';
UPDATE c SET status_nda=n.status, status_contato=CASE WHEN n.status IN ('PENDENTE','RECUSADO') THEN 'BLOQUEADO' ELSE c.status_contato END
    FROM dbo.contato c JOIN dbo.nda n ON n.id_contato=c.id_contato;
ALTER TABLE dbo.nda ADD CONSTRAINT CK_NDA_ASSINATURAS CHECK (status <> 'ASSINADO' OR
    (assinatura_origem IS NOT NULL AND assinatura_destino IS NOT NULL AND data_assinatura IS NOT NULL));
GO
CREATE OR ALTER FUNCTION fn_score_compatibilidade (
    @id_demanda BIGINT,
    @id_projeto BIGINT = NULL,
    @id_perfil  BIGINT = NULL
)
RETURNS DECIMAL(5,2)
AS
BEGIN
    DECLARE @score DECIMAL(18,8) = 0;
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

    SET @total_ods = @ods_demanda + @ods_solucao - @ods_comuns;

    -- 70% do score vem de ODS em comum (Jaccard) + 30% de área igual
    IF @total_ods > 0
        SET @score = 70.0 * (CAST(@ods_comuns AS DECIMAL(18,8)) / @total_ods);

    IF @area_demanda IS NOT NULL AND @area_solucao IS NOT NULL
       AND LOWER(LTRIM(RTRIM(@area_demanda))) COLLATE Latin1_General_100_BIN2 = LOWER(LTRIM(RTRIM(@area_solucao))) COLLATE Latin1_General_100_BIN2
        SET @score = @score + 30.0;

    RETURN ROUND(CASE WHEN @score > 100 THEN 100 ELSE @score END, 2);
END;
GO

-- Recalcula os registros legados sem remover seus vinculos.
UPDATE dbo.matches SET score_compatibilidade=dbo.fn_score_compatibilidade(id_demanda,id_projeto,id_perfil),
    justificativa_ia='Score recalculado na migracao V4 (ODS e area).';
GO

-- Procedure administrativa: exercicio de BD, nao chamada pela API.
CREATE OR ALTER PROCEDURE dbo.sp_gerar_matches @id_demanda BIGINT
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    BEGIN TRANSACTION;
    IF NOT EXISTS (SELECT 1 FROM dbo.demanda WITH (UPDLOCK, HOLDLOCK) WHERE id_demanda=@id_demanda AND status='ATIVA')
    BEGIN
        ROLLBACK TRANSACTION;
        THROW 50001, 'Demanda inexistente ou inativa.', 1;
    END;
    DECLARE @candidatos TABLE (id_projeto BIGINT NULL, id_perfil BIGINT NULL, score DECIMAL(5,2));
    INSERT INTO @candidatos SELECT p.id_projeto, NULL, dbo.fn_score_compatibilidade(@id_demanda,p.id_projeto,NULL)
        FROM dbo.projeto p JOIN dbo.perfil_pesquisador pf ON p.id_perfil=pf.id_perfil
        WHERE p.status_publicacao='PUBLICADO' AND pf.visibilidade_producao IN ('PUBLICO','RECRUTADOR');
    INSERT INTO @candidatos SELECT NULL, pf.id_perfil, dbo.fn_score_compatibilidade(@id_demanda,NULL,pf.id_perfil)
        FROM dbo.perfil_pesquisador pf WHERE pf.visibilidade_producao IN ('PUBLICO','RECRUTADOR');
    UPDATE m SET score_compatibilidade=c.score, justificativa_ia='Score recalculado pela procedure SQL (ODS e area).'
        FROM dbo.matches m JOIN @candidatos c ON (m.id_projeto=c.id_projeto OR m.id_perfil=c.id_perfil)
        WHERE m.id_demanda=@id_demanda;
    INSERT INTO dbo.matches (id_demanda,id_projeto,id_perfil,score_compatibilidade,justificativa_ia)
        SELECT @id_demanda,c.id_projeto,c.id_perfil,c.score,'Score calculado pela procedure SQL (ODS e area).'
        FROM @candidatos c WHERE c.score>=40 AND NOT EXISTS (
            SELECT 1 FROM dbo.matches m WITH (UPDLOCK,HOLDLOCK) WHERE m.id_demanda=@id_demanda
                AND (m.id_projeto=c.id_projeto OR m.id_perfil=c.id_perfil));
    COMMIT TRANSACTION;
END;
GO
CREATE OR ALTER TRIGGER dbo.trg_auditoria_conteudo
ON dbo.publicacao AFTER INSERT, UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    INSERT INTO dbo.log_moderacao (id_conteudo, resultado_ia, decisao_humana, responsavel, observacao)
    SELECT i.id_publicacao,
           CASE WHEN i.status_moderacao = 'SINALIZADO' THEN 'SPAM_SUSPEITO' ELSE 'REVISAO_MANUAL' END,
           NULL, NULL,
           'Trigger: status de moderacao de ' + COALESCE(d.status_moderacao, 'NOVO') + ' para ' + i.status_moderacao
    FROM inserted i LEFT JOIN deleted d ON d.id_publicacao = i.id_publicacao
    WHERE (d.id_publicacao IS NULL AND i.status_moderacao = 'SINALIZADO')
       OR (d.id_publicacao IS NOT NULL AND i.status_moderacao <> d.status_moderacao);
END;
GO
