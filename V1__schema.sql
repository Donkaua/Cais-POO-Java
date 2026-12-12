CREATE TABLE dbo.Tipo (
    id_tipo INT PRIMARY KEY,
    governamental BIT NOT NULL DEFAULT (0),
    institucional BIT NOT NULL DEFAULT (0),
    CHECK (governamental = 0 OR institucional = 0)
);
CREATE TABLE dbo.Plano (
    id_plano INT PRIMARY KEY,
    tipo_plano NVARCHAR(50) NOT NULL,
    status NVARCHAR(20) NOT NULL,
    data_inicio DATE NOT NULL,
    data_fim DATE NULL,
    CHECK (status IN (N'Ativo', N'Encerrado')),
    CHECK (data_fim IS NULL OR data_fim >= data_inicio)
);
CREATE TABLE dbo.Pesquisador (
    id_perfil INT PRIMARY KEY,
    link_lattes NVARCHAR(200) NULL,
    resumo_publico NVARCHAR(500) NULL,
    instituicao NVARCHAR(120) NOT NULL,
    area_conhecimento NVARCHAR(100) NOT NULL,
    plano_id_plano INT NOT NULL,
    FOREIGN KEY (plano_id_plano) REFERENCES dbo.Plano (id_plano)
);
CREATE TABLE dbo.Empresa (
    id_empresa INT PRIMARY KEY,
    nome_fantasia NVARCHAR(120) NOT NULL,
    cnpj CHAR(14) NOT NULL UNIQUE,
    area_atuacao NVARCHAR(100) NOT NULL,
    descricao NVARCHAR(500) NULL,
    razao_social NVARCHAR(150) NOT NULL,
    tipo_id_tipo INT NOT NULL,
    FOREIGN KEY (tipo_id_tipo) REFERENCES dbo.Tipo (id_tipo)
);
CREATE TABLE dbo.Projeto (
    id_projeto INT IDENTITY(1000,10) PRIMARY KEY,
    titulo NVARCHAR(150) NOT NULL,
    resumo_academico NVARCHAR(MAX) NOT NULL,
    resumo_mercadologico_ia NVARCHAR(MAX) NULL,
    data_cadastro DATE NOT NULL DEFAULT (CONVERT(DATE, GETDATE())),
    status_publicacao NVARCHAR(20) NOT NULL DEFAULT (N'Rascunho'),
    area_conhecimento NVARCHAR(100) NOT NULL,
    CHECK (status_publicacao IN (N'Rascunho', N'Publicado'))
);
CREATE TABLE dbo.Contrato (
    id_contrato INT PRIMARY KEY,
    data DATE NOT NULL,
    nda BIT NOT NULL DEFAULT (0),
    status NVARCHAR(20) NOT NULL,
    empresa_id_empresa INT NOT NULL,
    projeto_id_projeto INT NOT NULL,
    FOREIGN KEY (empresa_id_empresa) REFERENCES dbo.Empresa (id_empresa),
    FOREIGN KEY (projeto_id_projeto) REFERENCES dbo.Projeto (id_projeto)
);
CREATE TABLE dbo.Demanda (
    id_demanda INT PRIMARY KEY,
    tipo_demanda NVARCHAR(50) NOT NULL,
    titulo NVARCHAR(150) NOT NULL,
    descricao NVARCHAR(500) NOT NULL,
    data_publicacao DATE NOT NULL,
    status NVARCHAR(20) NOT NULL,
    area_conhecimento NVARCHAR(100) NOT NULL,
    empresa_id_empresa INT NOT NULL,
    FOREIGN KEY (empresa_id_empresa) REFERENCES dbo.Empresa (id_empresa)
);
CREATE TABLE dbo.Pesquisador_Projeto (
    pesquisador_id_perfil INT NOT NULL,
    projeto_id_projeto INT NOT NULL,
    PRIMARY KEY (pesquisador_id_perfil, projeto_id_projeto),
    FOREIGN KEY (pesquisador_id_perfil) REFERENCES dbo.Pesquisador (id_perfil),
    FOREIGN KEY (projeto_id_projeto) REFERENCES dbo.Projeto (id_projeto)
);
CREATE TABLE dbo.Empresa_Projeto (
    empresa_id_empresa INT NOT NULL,
    projeto_id_projeto INT NOT NULL,
    PRIMARY KEY (empresa_id_empresa, projeto_id_projeto),
    FOREIGN KEY (empresa_id_empresa) REFERENCES dbo.Empresa (id_empresa),
    FOREIGN KEY (projeto_id_projeto) REFERENCES dbo.Projeto (id_projeto) ON DELETE CASCADE
);
