-- ============================================================
-- CAIS — Modelo Físico (SQL Server 2022)
-- Flyway V1: criação das tabelas com restrições de domínio
-- Requisitos: PK em todas, FK, cascade, NOT NULL, CHECK,
--             UNIQUE, DEFAULT, IDENTITY(1000,10)
-- ============================================================

-- 1) USUARIO — autonumeração iniciando em 1000, incremento 10
CREATE TABLE usuario (
    id_usuario      BIGINT IDENTITY(1000,10) PRIMARY KEY,
    nome            VARCHAR(150)  NOT NULL,
    email           VARCHAR(200)  NOT NULL CONSTRAINT UQ_USUARIO_EMAIL UNIQUE,
    senha_hash      VARCHAR(255)  NOT NULL,
    tipo_conta      VARCHAR(20)   NOT NULL
                    CONSTRAINT CK_USUARIO_TIPO_CONTA
                    CHECK (tipo_conta IN ('PESQUISADOR','EMPRESA','GOVERNO','INSTITUICAO','ADMIN')),
    verificado      BIT           NOT NULL CONSTRAINT DF_USUARIO_VERIFICADO DEFAULT 0,
    data_cadastro   DATETIME2     NOT NULL CONSTRAINT DF_USUARIO_DATA_CADASTRO DEFAULT GETDATE()
);

-- 2) PERFIL_PESQUISADOR — FK com exclusão em cascata
CREATE TABLE perfil_pesquisador (
    id_perfil             BIGINT IDENTITY PRIMARY KEY,
    id_usuario            BIGINT         NOT NULL,
    instituicao           VARCHAR(150) NOT NULL,
    area_conhecimento     VARCHAR(120) NOT NULL,
    link_lattes           VARCHAR(255),
    resumo_publico        VARCHAR(2000),
    resumo_sugerido_ia    VARCHAR(2000),
    resumo_aprovado       BIT         NOT NULL CONSTRAINT DF_PERFIL_RESUMO_APROVADO DEFAULT 0,
    visibilidade_resumo   VARCHAR(15) NOT NULL CONSTRAINT DF_PERFIL_VIS_RESUMO DEFAULT 'PUBLICO'
                          CONSTRAINT CK_PERFIL_VIS_RESUMO CHECK (visibilidade_resumo IN ('PUBLICO','RECRUTADOR','PRIVADO')),
    visibilidade_contato  VARCHAR(15) NOT NULL CONSTRAINT DF_PERFIL_VIS_CONTATO DEFAULT 'RECRUTADOR'
                          CONSTRAINT CK_PERFIL_VIS_CONTATO CHECK (visibilidade_contato IN ('PUBLICO','RECRUTADOR','PRIVADO')),
    visibilidade_producao VARCHAR(15) NOT NULL CONSTRAINT DF_PERFIL_VIS_PRODUCAO DEFAULT 'PUBLICO'
                          CONSTRAINT CK_PERFIL_VIS_PRODUCAO CHECK (visibilidade_producao IN ('PUBLICO','RECRUTADOR','PRIVADO')),
    CONSTRAINT FK_PERFIL_USUARIO FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    CONSTRAINT UQ_PERFIL_USUARIO UNIQUE (id_usuario)
);

-- 3) PROJETO (Estória 2)
CREATE TABLE projeto (
    id_projeto              BIGINT IDENTITY PRIMARY KEY,
    id_perfil               BIGINT           NOT NULL,
    titulo                  VARCHAR(200)  NOT NULL,
    resumo_academico        VARCHAR(4000) NOT NULL,
    resumo_mercadologico_ia VARCHAR(4000),
    detalhes_tecnicos       VARCHAR(4000),
    area_conhecimento       VARCHAR(120)  NOT NULL,
    status_publicacao       VARCHAR(30)   NOT NULL CONSTRAINT DF_PROJETO_STATUS DEFAULT 'RASCUNHO'
                            CONSTRAINT CK_PROJETO_STATUS
                            CHECK (status_publicacao IN ('RASCUNHO','PENDENTE','PUBLICADO','REPROVADO')),
    data_cadastro           DATETIME2     NOT NULL CONSTRAINT DF_PROJETO_DATA DEFAULT GETDATE(),
    CONSTRAINT FK_PROJETO_PERFIL FOREIGN KEY (id_perfil)
        REFERENCES perfil_pesquisador (id_perfil)
);

-- 4) PUBLICACAO (Estória 3 — feed segmentado)
CREATE TABLE publicacao (
    id_publicacao      BIGINT IDENTITY PRIMARY KEY,
    id_usuario         BIGINT           NOT NULL,
    tipo_conteudo      VARCHAR(40)   NOT NULL
                       CONSTRAINT CK_PUBLICACAO_TIPO
                       CHECK (tipo_conteudo IN ('PESQUISA','EDITAL','VAGA','BOLSA','DEMANDA')),
    titulo             VARCHAR(200)  NOT NULL,
    conteudo           VARCHAR(4000) NOT NULL,
    status_moderacao   VARCHAR(30)   NOT NULL CONSTRAINT DF_PUBLICACAO_MODERACAO DEFAULT 'PENDENTE'
                       CONSTRAINT CK_PUBLICACAO_MODERACAO
                       CHECK (status_moderacao IN ('PENDENTE','APROVADO','SINALIZADO','REJEITADO')),
    data_publicacao    DATETIME2     NOT NULL CONSTRAINT DF_PUBLICACAO_DATA DEFAULT GETDATE(),
    CONSTRAINT FK_PUBLICACAO_USUARIO FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario)
);

-- 5) DEMANDA (Estória 5)
CREATE TABLE demanda (
    id_demanda          BIGINT IDENTITY PRIMARY KEY,
    id_usuario          BIGINT           NOT NULL,
    tipo_demanda        VARCHAR(40)   NOT NULL
                        CONSTRAINT CK_DEMANDA_TIPO
                        CHECK (tipo_demanda IN ('DESAFIO','PROBLEMA_PUBLICO','EDITAL','VAGA','BOLSA')),
    titulo              VARCHAR(200)  NOT NULL,
    descricao           VARCHAR(4000) NOT NULL,
    area_conhecimento   VARCHAR(120)  NOT NULL,
    data_publicacao     DATETIME2     NOT NULL CONSTRAINT DF_DEMANDA_DATA DEFAULT GETDATE(),
    status              VARCHAR(30)   NOT NULL CONSTRAINT DF_DEMANDA_STATUS DEFAULT 'ATIVA'
                        CONSTRAINT CK_DEMANDA_STATUS
                        CHECK (status IN ('ATIVA','ENCERRADA','SUSPENSA')),
    CONSTRAINT FK_DEMANDA_USUARIO FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario)
);

-- 6) MATCHES (Estória 6 — entidade MATCH; nome evita palavra reservada)
--    N:N entre DEMANDA e PROJETO/PERFIL (solução)
CREATE TABLE matches (
    id_match             BIGINT IDENTITY PRIMARY KEY,
    id_demanda           BIGINT           NOT NULL,
    id_projeto           BIGINT           NULL,
    id_perfil            BIGINT           NULL,
    score_compatibilidade DECIMAL(5,2) NOT NULL
                         CONSTRAINT CK_MATCH_SCORE CHECK (score_compatibilidade BETWEEN 0 AND 100),
    justificativa_ia     VARCHAR(1000) NOT NULL,
    data_match           DATETIME2     NOT NULL CONSTRAINT DF_MATCH_DATA DEFAULT GETDATE(),
    CONSTRAINT FK_MATCH_DEMANDA FOREIGN KEY (id_demanda)
        REFERENCES demanda (id_demanda),
    CONSTRAINT FK_MATCH_PROJETO FOREIGN KEY (id_projeto)
        REFERENCES projeto (id_projeto),
    CONSTRAINT FK_MATCH_PERFIL FOREIGN KEY (id_perfil)
        REFERENCES perfil_pesquisador (id_perfil),
    CONSTRAINT CK_MATCH_SOLUCAO CHECK (id_projeto IS NOT NULL OR id_perfil IS NOT NULL)
);

-- 7) CONTATO (Estória 7)
CREATE TABLE contato (
    id_contato       BIGINT IDENTITY PRIMARY KEY,
    id_origem        BIGINT      NOT NULL,
    id_destino       BIGINT      NOT NULL,
    id_match         BIGINT      NULL,
    status_contato   VARCHAR(30) NOT NULL CONSTRAINT DF_CONTATO_STATUS DEFAULT 'SOLICITADO'
                     CONSTRAINT CK_CONTATO_STATUS
                     CHECK (status_contato IN ('SOLICITADO','EM_ANDAMENTO','ENCERRADO','BLOQUEADO')),
    status_nda       VARCHAR(30) NOT NULL CONSTRAINT DF_CONTATO_NDA DEFAULT 'NAO_EXIGIDO'
                     CONSTRAINT CK_CONTATO_NDA
                     CHECK (status_nda IN ('NAO_EXIGIDO','PENDENTE','ASSINADO','RECUSADO')),
    data_contato     DATETIME2 NOT NULL CONSTRAINT DF_CONTATO_DATA DEFAULT GETDATE(),
    CONSTRAINT FK_CONTATO_ORIGEM FOREIGN KEY (id_origem) REFERENCES usuario (id_usuario),
    CONSTRAINT FK_CONTATO_DESTINO FOREIGN KEY (id_destino) REFERENCES usuario (id_usuario),
    CONSTRAINT FK_CONTATO_MATCH FOREIGN KEY (id_match) REFERENCES matches (id_match)
);

-- 8) NDA (Estória 7)
CREATE TABLE nda (
    id_nda           BIGINT IDENTITY PRIMARY KEY,
    id_contato       BIGINT      NOT NULL,
    status           VARCHAR(30) NOT NULL CONSTRAINT DF_NDA_STATUS DEFAULT 'PENDENTE'
                     CONSTRAINT CK_NDA_STATUS
                     CHECK (status IN ('PENDENTE','ASSINADO','RECUSADO')),
    data_assinatura  DATETIME2 NULL,
    CONSTRAINT FK_NDA_CONTATO FOREIGN KEY (id_contato)
        REFERENCES contato (id_contato),
    CONSTRAINT UQ_NDA_CONTATO UNIQUE (id_contato)
);

-- 9) CONTRATACAO (Estória 8)
CREATE TABLE contratacao (
    id_contratacao     BIGINT IDENTITY PRIMARY KEY,
    id_match           BIGINT      NOT NULL,
    tipo_oportunidade  VARCHAR(40) NOT NULL
                       CONSTRAINT CK_CONTRATACAO_TIPO
                       CHECK (tipo_oportunidade IN ('VAGA','PILOTO','PARCERIA','PROJETO')),
    status             VARCHAR(30) NOT NULL CONSTRAINT DF_CONTRATACAO_STATUS DEFAULT 'ABERTA'
                       CONSTRAINT CK_CONTRATACAO_STATUS
                       CHECK (status IN ('ABERTA','CANDIDATURA_ABERTA','EM_NEGOCIACAO','ENCERRADA')),
    data_abertura      DATETIME2 NOT NULL CONSTRAINT DF_CONTRATACAO_DATA DEFAULT GETDATE(),
    desfecho           VARCHAR(50) NULL
                       CONSTRAINT CK_CONTRATACAO_DESFECHO
                       CHECK (desfecho IS NULL OR desfecho IN ('PARCERIA','PILOTO','NEGOCIO_FECHADO','SEM_INTERESSE')),
    CONSTRAINT FK_CONTRATACAO_MATCH FOREIGN KEY (id_match)
        REFERENCES matches (id_match)
);

-- 10) PLANO_ASSINATURA (Estória 11)
CREATE TABLE plano_assinatura (
    id_plano       BIGINT IDENTITY PRIMARY KEY,
    tipo_plano     VARCHAR(40) NOT NULL
                   CONSTRAINT CK_PLANO_TIPO
                   CHECK (tipo_plano IN ('PLUS','INSTITUCIONAL','B2B')),
    id_assinante   BIGINT      NOT NULL,
    status         VARCHAR(30) NOT NULL CONSTRAINT DF_PLANO_STATUS DEFAULT 'ATIVO'
                   CONSTRAINT CK_PLANO_STATUS
                   CHECK (status IN ('ATIVO','SUSPENSO','CANCELADO')),
    data_inicio    DATETIME2 NOT NULL CONSTRAINT DF_PLANO_INICIO DEFAULT GETDATE(),
    data_fim       DATETIME2 NULL,
    CONSTRAINT FK_PLANO_ASSINANTE FOREIGN KEY (id_assinante)
        REFERENCES usuario (id_usuario)
);

-- 11) IMPULSIONAMENTO (Estória 11)
CREATE TABLE impulsionamento (
    id_impulsionamento BIGINT IDENTITY PRIMARY KEY,
    id_publicacao      BIGINT      NOT NULL,
    status             VARCHAR(30) NOT NULL CONSTRAINT DF_IMPULSIONAMENTO_STATUS DEFAULT 'ATIVO'
                       CONSTRAINT CK_IMPULSIONAMENTO_STATUS
                       CHECK (status IN ('ATIVO','ENCERRADO','CANCELADO')),
    inicio             DATETIME2 NOT NULL CONSTRAINT DF_IMPULSIONAMENTO_INICIO DEFAULT GETDATE(),
    fim                DATETIME2 NULL,
    CONSTRAINT FK_IMPULSIONAMENTO_PUBLICACAO FOREIGN KEY (id_publicacao)
        REFERENCES publicacao (id_publicacao)
);

-- 12) LOG_MODERACAO (Estórias 3 e 10)
CREATE TABLE log_moderacao (
    id_log_moderacao BIGINT IDENTITY PRIMARY KEY,
    id_conteudo      BIGINT      NOT NULL,
    resultado_ia     VARCHAR(40) NOT NULL
                     CONSTRAINT CK_LOG_RESULTADO_IA
                     CHECK (resultado_ia IN ('APROVADO_AUTOMATICO','SPAM_SUSPEITO','FORA_DE_ESCOPO','REVISAO_MANUAL')),
    decisao_humana   VARCHAR(40) NULL
                     CONSTRAINT CK_LOG_DECISAO
                     CHECK (decisao_humana IS NULL OR decisao_humana IN ('APROVADO','REJEITADO','PENDENTE')),
    responsavel      BIGINT      NULL,
    data_decisao     DATETIME2 NOT NULL CONSTRAINT DF_LOG_DATA DEFAULT GETDATE(),
    observacao       VARCHAR(1000) NULL,
    CONSTRAINT FK_LOG_CONTEUDO FOREIGN KEY (id_conteudo)
        REFERENCES publicacao (id_publicacao),
    CONSTRAINT FK_LOG_RESPONSAVEL FOREIGN KEY (responsavel)
        REFERENCES usuario (id_usuario)
);

-- 13) KPI (Estória 9)
CREATE TABLE kpi (
    id_kpi     BIGINT IDENTITY PRIMARY KEY,
    tipo_kpi   VARCHAR(80)  NOT NULL,
    valor      DECIMAL(18,4) NOT NULL CONSTRAINT CK_KPI_VALOR CHECK (valor >= 0),
    periodo    DATE         NOT NULL,
    segmento   VARCHAR(50)  NOT NULL CONSTRAINT DF_KPI_SEGMENTO DEFAULT 'GERAL'
               CONSTRAINT CK_KPI_SEGMENTO
               CHECK (segmento IN ('GERAL','PESQUISADOR','EMPRESA','GOVERNO','INSTITUICAO')),
    fonte      VARCHAR(80)  NOT NULL CONSTRAINT DF_KPI_FONTE DEFAULT 'PLATAFORMA',
    CONSTRAINT UQ_KPI_TIPO_PERIODO_SEGMENTO UNIQUE (tipo_kpi, periodo, segmento)
);

-- ============================================================
-- Tabelas associativas N:N (tags ODS)
-- ============================================================

CREATE TABLE perfil_ods (
    id_perfil BIGINT         NOT NULL,
    ods       VARCHAR(10) NOT NULL,
    CONSTRAINT PK_PERFIL_ODS PRIMARY KEY (id_perfil, ods),
    CONSTRAINT FK_PERFIL_ODS_PERFIL FOREIGN KEY (id_perfil)
        REFERENCES perfil_pesquisador (id_perfil) ON DELETE CASCADE
);

CREATE TABLE projeto_ods (
    id_projeto BIGINT         NOT NULL,
    ods        VARCHAR(10) NOT NULL,
    CONSTRAINT PK_PROJETO_ODS PRIMARY KEY (id_projeto, ods),
    CONSTRAINT FK_PROJETO_ODS_PROJETO FOREIGN KEY (id_projeto)
        REFERENCES projeto (id_projeto) ON DELETE CASCADE
);

CREATE TABLE demanda_ods (
    id_demanda BIGINT         NOT NULL,
    ods        VARCHAR(10) NOT NULL,
    CONSTRAINT PK_DEMANDA_ODS PRIMARY KEY (id_demanda, ods),
    CONSTRAINT FK_DEMANDA_ODS_DEMANDA FOREIGN KEY (id_demanda)
        REFERENCES demanda (id_demanda) ON DELETE CASCADE
);
