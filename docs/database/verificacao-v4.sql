-- Executar no banco cais apos subir a API e aplicar V4. Sem alterar dados permanentemente.
USE cais;
GO
SELECT dbo.fn_score_compatibilidade(1, 1, NULL) AS score_esperado_100;
SELECT id_demanda, id_projeto, id_perfil, COUNT(*) AS quantidade FROM matches
GROUP BY id_demanda,id_projeto,id_perfil HAVING COUNT(*)>1;
SELECT c.id_contato,c.status_nda,n.status,n.assinatura_origem,n.assinatura_destino
FROM contato c JOIN nda n ON n.id_contato=c.id_contato WHERE c.status_nda<>n.status;
GO
BEGIN TRANSACTION;
UPDATE publicacao SET status_moderacao='SINALIZADO' WHERE id_publicacao=1;
SELECT TOP 3 * FROM log_moderacao WHERE id_conteudo=1 ORDER BY id_log_moderacao DESC;
ROLLBACK TRANSACTION;
GO
BEGIN TRANSACTION;
EXEC dbo.sp_gerar_matches @id_demanda=1;
EXEC dbo.sp_gerar_matches @id_demanda=1;
SELECT * FROM matches WHERE id_demanda=1 ORDER BY score_compatibilidade DESC;
ROLLBACK TRANSACTION;
GO
