-- Dados fictícios. Três registros em cada uma das nove tabelas.
INSERT INTO dbo.Tipo (id_tipo, governamental, institucional) VALUES
    (1, 0, 0), (2, 1, 0), (3, 0, 1);
INSERT INTO dbo.Plano (id_plano, tipo_plano, status, data_inicio) VALUES
    (1, N'Básico', N'Ativo', '20261101'),
    (2, N'Profissional', N'Ativo', '20261101'),
    (3, N'Acadêmico', N'Ativo', '20261101');
INSERT INTO dbo.Pesquisador (id_perfil, instituicao, area_conhecimento, plano_id_plano) VALUES
    (1, N'Instituição Alfa', N'Energia', 1),
    (2, N'Instituição Beta', N'Tecnologia', 2),
    (3, N'Instituição Gama', N'Energia', 3);
INSERT INTO dbo.Empresa (id_empresa, nome_fantasia, cnpj, area_atuacao, razao_social, tipo_id_tipo) VALUES
    (1, N'Solar Recife', '00000000000001', N'Energia', N'Solar Recife Ltda.', 1),
    (2, N'Agência Alfa', '00000000000002', N'Inovação', N'Agência Alfa', 2),
    (3, N'Instituto Beta', '00000000000003', N'Educação', N'Instituto Beta', 3);
DECLARE @solar INT, @dados INT, @bateria INT;
INSERT INTO dbo.Projeto (titulo, resumo_academico, resumo_mercadologico_ia, status_publicacao, area_conhecimento)
VALUES (N'Monitoramento solar', N'Estudo sobre geração fotovoltaica.', N'Monitora a geração de energia.', N'Publicado', N'Energia');
SET @solar = CONVERT(INT, SCOPE_IDENTITY());
INSERT INTO dbo.Projeto (titulo, resumo_academico, status_publicacao, area_conhecimento)
VALUES (N'Painel de dados', N'Estudo sobre visualização de indicadores.', N'Publicado', N'Tecnologia');
SET @dados = CONVERT(INT, SCOPE_IDENTITY());
INSERT INTO dbo.Projeto (titulo, resumo_academico, area_conhecimento)
VALUES (N'Baterias urbanas', N'Estudo sobre armazenamento de energia.', N'Energia');
SET @bateria = CONVERT(INT, SCOPE_IDENTITY());
INSERT INTO dbo.Contrato (id_contrato, data, nda, status, empresa_id_empresa, projeto_id_projeto) VALUES
    (1, '20261106', 1, N'Assinado', 1, @solar),
    (2, '20261107', 0, N'Pendente', 2, @solar),
    (3, '20261108', 1, N'Assinado', 3, @dados);
INSERT INTO dbo.Demanda (id_demanda, tipo_demanda, titulo, descricao, data_publicacao, status, area_conhecimento, empresa_id_empresa) VALUES
    (1, N'Pesquisa', N'Medição solar', N'Acompanhar geração de energia.', '20261104', N'Aberta', N'Energia', 1),
    (2, N'Desenvolvimento', N'Painel público', N'Exibir indicadores.', '20261104', N'Aberta', N'Tecnologia', 2),
    (3, N'Pesquisa', N'Armazenamento', N'Avaliar novas baterias.', '20261105', N'Aberta', N'Energia', 3);
INSERT INTO dbo.Pesquisador_Projeto (pesquisador_id_perfil, projeto_id_projeto) VALUES
    (1, @solar), (2, @dados), (3, @bateria);
INSERT INTO dbo.Empresa_Projeto (empresa_id_empresa, projeto_id_projeto) VALUES
    (1, @solar), (2, @solar), (3, @dados);
