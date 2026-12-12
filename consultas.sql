-- Consulta simples: quantidade de projetos cadastrados.
SELECT COUNT(*) AS total_projetos
FROM dbo.Projeto AS p;
-- Consulta com aliases e dois JOINs.
SELECT e.nome_fantasia, p.titulo, c.status AS status_contrato
FROM dbo.Contrato AS c
INNER JOIN dbo.Empresa AS e ON e.id_empresa = c.empresa_id_empresa
INNER JOIN dbo.Projeto AS p ON p.id_projeto = c.projeto_id_projeto;
-- Quantidade total, média, maior e menor número de interesses por projeto.
WITH InteressesPorProjeto AS (
    SELECT p.id_projeto, COUNT(ep.empresa_id_empresa) AS total
    FROM dbo.Projeto AS p
    LEFT JOIN dbo.Empresa_Projeto AS ep ON ep.projeto_id_projeto = p.id_projeto
    GROUP BY p.id_projeto
)
SELECT COUNT(*) AS total_projetos,
       SUM(i.total) AS soma_interesses,
       AVG(CONVERT(DECIMAL(10,2), i.total)) AS media_interesses,
       MAX(i.total) AS max_interesses,
       MIN(i.total) AS min_interesses
FROM InteressesPorProjeto AS i;
