-- Trigger. Se o resumo acadêmico mudou, limpa a versão anterior de IA.
-- Se a mesma atualização já escreveu uma versão diferente de IA, preserva essa versão.
CREATE TRIGGER dbo.tr_Projeto_AtualizarResumo
ON dbo.Projeto
AFTER UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    IF NOT UPDATE(resumo_academico)
        RETURN;
    UPDATE p
    SET resumo_mercadologico_ia = NULL
    FROM dbo.Projeto AS p
    INNER JOIN inserted AS i ON i.id_projeto = p.id_projeto
    INNER JOIN deleted AS d ON d.id_projeto = i.id_projeto
    WHERE CONVERT(VARBINARY(MAX), i.resumo_academico) <> CONVERT(VARBINARY(MAX), d.resumo_academico)
      AND CONVERT(VARBINARY(MAX), i.resumo_mercadologico_ia) = CONVERT(VARBINARY(MAX), d.resumo_mercadologico_ia);
END;
GO
CREATE FUNCTION dbo.fn_TotalInteresses (@id_projeto INT)
RETURNS INT
AS
BEGIN
    DECLARE @total INT;
    SELECT @total = COUNT(*)
    FROM dbo.Empresa_Projeto AS ep
    WHERE ep.projeto_id_projeto = @id_projeto;
    RETURN @total;
END;
GO
CREATE PROCEDURE dbo.usp_BuscarProjetosPublicados
    @area_conhecimento NVARCHAR(100)
AS
BEGIN
    SET NOCOUNT ON;
    SELECT p.id_projeto, p.titulo, p.data_cadastro
    FROM dbo.Projeto AS p
    WHERE p.area_conhecimento = @area_conhecimento
      AND p.status_publicacao = N'Publicado'
    ORDER BY p.titulo, p.id_projeto;
END;
GO
-- Projeto é a tabela escolhida para a busca do catálogo por área e situação.
CREATE INDEX IX_Projeto_Area_Status
ON dbo.Projeto (area_conhecimento, status_publicacao)
INCLUDE (titulo, data_cadastro);
GO
