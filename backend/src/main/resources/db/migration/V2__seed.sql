-- ============================================================
-- CAIS — Flyway V2: alimentação das tabelas (mín. 3 registros)
-- Senha de todos os usuários: senha123 (hash BCrypt)
-- ============================================================

-- USUARIO (ids gerados: 1000, 1010, 1020, ...)
INSERT INTO usuario (nome, email, senha_hash, tipo_conta, verificado) VALUES
 ('Ana Pesquisadora',  'ana@ufpe.br',      '$2b$10$JIGKpTpVUuIvCkMgDT6ZTenwRhYZ4Wnf7GY2eB5Ib.AxybHuPRnxi', 'PESQUISADOR', 1),
 ('Bruno Empresa',     'bruno@empresa.br', '$2b$10$JIGKpTpVUuIvCkMgDT6ZTenwRhYZ4Wnf7GY2eB5Ib.AxybHuPRnxi', 'EMPRESA',     1),
 ('Carla Governo',     'carla@recife.gov','$2b$10$JIGKpTpVUuIvCkMgDT6ZTenwRhYZ4Wnf7GY2eB5Ib.AxybHuPRnxi', 'GOVERNO',     1),
 ('Diego Pesquisador', 'diego@ufpe.br',   '$2b$10$JIGKpTpVUuIvCkMgDT6ZTenwRhYZ4Wnf7GY2eB5Ib.AxybHuPRnxi', 'PESQUISADOR', 1),
 ('Elena Instituto',   'elena@instituto.org','$2b$10$JIGKpTpVUuIvCkMgDT6ZTenwRhYZ4Wnf7GY2eB5Ib.AxybHuPRnxi','INSTITUICAO', 1),
 ('Fabio Admin',       'fabio@cais.org',  '$2b$10$JIGKpTpVUuIvCkMgDT6ZTenwRhYZ4Wnf7GY2eB5Ib.AxybHuPRnxi', 'ADMIN',       1);

-- Terceiro pesquisador (Gabi) para garantir 3 perfis distintos
INSERT INTO usuario (nome, email, senha_hash, tipo_conta, verificado) VALUES
 ('Gabi Pesquisadora', 'gabi@unicap.br', '$2b$10$JIGKpTpVUuIvCkMgDT6ZTenwRhYZ4Wnf7GY2eB5Ib.AxybHuPRnxi', 'PESQUISADOR', 1); -- id 1060

-- PERFIL_PESQUISADOR (1 por usuário — UNIQUE)
INSERT INTO perfil_pesquisador
 (id_usuario, instituicao, area_conhecimento, link_lattes, resumo_publico, resumo_sugerido_ia, resumo_aprovado,
  visibilidade_resumo, visibilidade_contato, visibilidade_producao)
VALUES
 (1000, 'UFPE',  'Ciência da Computação', 'http://lattes.cnpq.br/ana',   'Pesquisadora em IA aplicada a cidades.', 'Especialista em IA que transforma pesquisa acadêmica em soluções urbanas.', 1, 'PUBLICO', 'RECRUTADOR', 'PUBLICO'),
 (1030, 'UFRPE', 'Engenharia Ambiental',  'http://lattes.cnpq.br/diego', 'Pesquisador em saneamento urbano.',      'Referência em saneamento e impacto ambiental em Recife.',                    1, 'PUBLICO', 'PUBLICO',   'RECRUTADOR'),
 (1060, 'UNICAP','Saúde Coletiva',        'http://lattes.cnpq.br/gabi',  'Atuação em epidemiologia urbana.',       'Especialista em saúde pública com foco em dados urbanos.',                   1, 'PUBLICO', 'RECRUTADOR', 'PUBLICO');

-- PROJETO (perfis 1, 2, 3)
INSERT INTO projeto (id_perfil, titulo, resumo_academico, resumo_mercadologico_ia, detalhes_tecnicos, area_conhecimento, status_publicacao) VALUES
 (1, 'IA para mobilidade urbana', 'Modelos de previsão de fluxo de pedestres com redes neurais.',
  'Tecnologia que antecipa aglomerações e otimiza o trânsito de Recife.', 'Modelo treinado com dados de 2019-2025.', 'Ciência da Computação', 'PUBLICADO'),
 (2, 'Saneamento em áreas periféricas', 'Estudo de tratamento de água em comunidades sem rede.',
  'Solução escalável de saneamento para crescer rapidamente em periferias.', 'Filtros biológicos de baixo custo.', 'Engenharia Ambiental', 'PUBLICADO'),
 (3, 'Surto urbano: vigilância digital', 'Métodos estatísticos para detecção precoce de surtos.',
  'Sistema de alerta precoce que reduz custo de resposta a epidemias.', 'Pipeline de ingestão de dados SMS.', 'Saúde Coletiva', 'PENDENTE');

-- PUBLICACAO (feed: pesquisas, editais, vagas)
INSERT INTO publicacao (id_usuario, tipo_conteudo, titulo, conteudo, status_moderacao) VALUES
 (1000, 'PESQUISA',  'Avanços em IA para a cidade', 'Apresentamos resultados do projeto de mobilidade.', 'APROVADO'),
 (1010, 'EDITAL',    'Edital de inovação aberta',    'Empresas podem propor desafios até 30/12.',        'APROVADO'),
 (1020, 'VAGA',      'Vaga de analista de dados',    'Vaga pública para análise de dados urbanos.',      'PENDENTE'),
 (1000, 'BOLSA',     'Bolsa de pesquisa PIBID',      'Bolsa para estudantes de graduação em TI.',       'SINALIZADO'),
 (1030, 'PESQUISA',  'Saneamento e saúde',           'Relatório do projeto de tratamento de água.',     'APROVADO');

-- DEMANDA (empresa/governo)
INSERT INTO demanda (id_usuario, tipo_demanda, titulo, descricao, area_conhecimento, status) VALUES
 (1010, 'DESAFIO',          'Reduzir engarrafamentos no Centro', 'Buscamos modelos preditivos de tráfego para o calçadão.', 'Ciência da Computação', 'ATIVA'),
 (1020, 'PROBLEMA_PUBLICO', 'Alagamentos em zona norte',         'Mapeamento de pontos críticos de alagamento.',           'Engenharia Ambiental',  'ATIVA'),
 (1010, 'VAGA',             'Vaga de cientista de dados Jr',     'Vaga para analisar dados de mobilidade urbana.',         'Ciência da Computação', 'ATIVA'),
 (1020, 'BOLSA',            'Bolsa de monitoria em saúde',       'Bolsa para apoiar vigilância epidemiológica.',           'Saúde Coletiva',        'ENCERRADA');

-- MATCHES (demanda 1 ↔ projeto 1; demanda 2 ↔ perfil 2; demanda 3 ↔ projeto 1)
INSERT INTO matches (id_demanda, id_projeto, id_perfil, score_compatibilidade, justificativa_ia) VALUES
 (1, 1, NULL, 92.50, 'Alta sobreposição em ODS 11 e área de ciência da computação com foco em mobilidade.'),
 (2, NULL, 2, 87.00, 'Perfil alinhado com saneamento urbano (ODS 6) e experiência em periferias.'),
 (3, 1, NULL, 78.25, 'Projeto com dados urbanos aplicáveis à vaga, menor aderência em ODS 3.'),
 (2, 3, NULL, 65.00, 'Vígilância digital complementar, mas área de saúde menos aderente.');

-- CONTATO (origem empresa 1010 → destino pesquisador 1000; etc.)
INSERT INTO contato (id_origem, id_destino, id_match, status_contato, status_nda) VALUES
 (1010, 1000, 1, 'EM_ANDAMENTO', 'PENDENTE'),
 (1020, 1030, 2, 'SOLICITADO',  'NAO_EXIGIDO'),
 (1010, 1000, 3, 'SOLICITADO',  'PENDENTE'),
 (1010, 1060, NULL, 'SOLICITADO', 'NAO_EXIGIDO');

-- NDA (contatos 1 e 3 exigem NDA)
INSERT INTO nda (id_contato, status, data_assinatura) VALUES
 (1, 'PENDENTE',  NULL),
 (3, 'ASSINADO',  GETDATE()),
 (4, 'RECUSADO',  GETDATE());

-- CONTRATACAO (vinculada a match válido)
INSERT INTO contratacao (id_match, tipo_oportunidade, status, desfecho) VALUES
 (1, 'PILOTO',   'ABERTA',            NULL),
 (2, 'PARCERIA', 'EM_NEGOCIACAO',     NULL),
 (3, 'VAGA',     'CANDIDATURA_ABERTA',NULL),
 (4, 'PROJETO',  'ENCERRADA',         'PILOTO');

-- PLANO_ASSINATURA
INSERT INTO plano_assinatura (tipo_plano, id_assinante, status, data_inicio, data_fim) VALUES
 ('PLUS',         1000, 'ATIVO',    DATEADD(DAY, -30, GETDATE()), NULL),
 ('B2B',          1010, 'ATIVO',    DATEADD(DAY, -15, GETDATE()), NULL),
 ('INSTITUCIONAL',1040, 'ATIVO',    DATEADD(DAY, -60, GETDATE()), NULL),
 ('PLUS',         1030, 'CANCELADO',DATEADD(DAY, -90, GETDATE()), DATEADD(DAY, -5, GETDATE()));

-- IMPULSIONAMENTO (identificação de conteúdo patrocinado; não afeta score)
INSERT INTO impulsionamento (id_publicacao, status, inicio, fim) VALUES
 (1, 'ATIVO',    DATEADD(DAY, -7, GETDATE()), NULL),
 (2, 'ATIVO',    DATEADD(DAY, -3, GETDATE()), NULL),
 (3, 'ENCERRADO',DATEADD(DAY, -30, GETDATE()), DATEADD(DAY, -2, GETDATE()));

-- LOG_MODERACAO
INSERT INTO log_moderacao (id_conteudo, resultado_ia, decisao_humana, responsavel, observacao) VALUES
 (4, 'SPAM_SUSPEITO',     'REJEITADO', 1050, 'Link suspeito no conteúdo.'),
 (3, 'REVISAO_MANUAL',    'APROVADO',  1050, 'Vaga legítima da prefeitura.'),
 (1, 'APROVADO_AUTOMATICO', NULL,      NULL, 'Sem indícios de spam.'),
 (2, 'FORA_DE_ESCOPO',    'PENDENTE',  1050, 'Aguardando comitê.');

-- KPI
INSERT INTO kpi (tipo_kpi, valor, periodo, segmento, fonte) VALUES
 ('MATCHES_GERADOS',            4,    CAST(GETDATE() AS DATE), 'GERAL',      'PLATAFORMA'),
 ('CONTATOS_SOLICITADOS',       4,    CAST(GETDATE() AS DATE), 'GERAL',      'PLATAFORMA'),
 ('TAXA_CONVERSION_MATCH',      50.0, CAST(GETDATE() AS DATE), 'EMPRESA',    'PLATAFORMA'),
 ('PROJETOS_ATIVOS',            3,    CAST(GETDATE() AS DATE), 'PESQUISADOR','PLATAFORMA'),
 ('NPS',                        8.5,  CAST(GETDATE() AS DATE), 'GERAL',      'PESQUISA'),
 ('DEMANDAS_ATIVAS',            3,    CAST(GETDATE() AS DATE), 'EMPRESA',    'PLATAFORMA');

-- PERFIL_ODS
INSERT INTO perfil_ods (id_perfil, ods) VALUES
 (1, 'ODS-11'), (1, 'ODS-09'),
 (2, 'ODS-06'), (2, 'ODS-03'),
 (3, 'ODS-03'), (3, 'ODS-11');

-- PROJETO_ODS
INSERT INTO projeto_ods (id_projeto, ods) VALUES
 (1, 'ODS-11'), (1, 'ODS-09'),
 (2, 'ODS-06'), (2, 'ODS-11'),
 (3, 'ODS-03');

-- DEMANDA_ODS
INSERT INTO demanda_ods (id_demanda, ods) VALUES
 (1, 'ODS-11'), (1, 'ODS-09'),
 (2, 'ODS-11'), (2, 'ODS-06'),
 (3, 'ODS-08'), (3, 'ODS-09');
