# CAIS — Modelo Lógico (domínios SQL Server 2022)

> SGBD escolhido: **Microsoft SQL Server** (exigência do entregável de POO:
> "API Rest … armazenamento de dados no SQL Server"). Justificativa:
> compatibilidade com o Spring Data JPA/mssql-jdbc, suporte a IDENTITY,
> CHECK, INDEX e rotinas T-SQL (TRIGGER, FUNCTION, STORED PROCEDURE)
> exigidas pelo enunciado de Banco de Dados.

Legenda de domínios: `CHAR(n)` inclui espaços; `VARCHAR(n)` não; `DATETIME2` data/hora; `BIT` booleano; `DECIMAL(p,s)` numérico.

## USUARIO
| Atributo | Domínio | Restrições |
|----------|---------|------------|
| id_usuario | INT IDENTITY(1000,10) | PK, autonumeração |
| nome | VARCHAR(150) | NOT NULL |
| email | VARCHAR(200) | NOT NULL, UNIQUE |
| senha_hash | VARCHAR(255) | NOT NULL (BCrypt) |
| tipo_conta | VARCHAR(20) | NOT NULL, CHECK ∈ {PESQUISADOR, EMPRESA, GOVERNO, INSTITUICAO, ADMIN} |
| verificado | BIT | NOT NULL, DEFAULT 0 |
| data_cadastro | DATETIME2 | NOT NULL, DEFAULT GETDATE() |

## PERFIL_PESQUISADOR
| Atributo | Domínio | Restrições |
|----------|---------|------------|
| id_perfil | INT IDENTITY | PK |
| id_usuario | INT | NOT NULL, FK→USUARIO **ON DELETE CASCADE**, UNIQUE |
| instituicao | VARCHAR(150) | NOT NULL |
| area_conhecimento | VARCHAR(120) | NOT NULL |
| link_lattes | VARCHAR(255) | NULL |
| resumo_publico | VARCHAR(2000) | NULL |
| resumo_sugerido_ia | VARCHAR(2000) | NULL |
| resumo_aprovado | BIT | NOT NULL, DEFAULT 0 |
| visibilidade_resumo | VARCHAR(15) | NOT NULL, DEFAULT 'PUBLICO', CHECK ∈ {PUBLICO, RECRUTADOR, PRIVADO} |
| visibilidade_contato | VARCHAR(15) | NOT NULL, DEFAULT 'RECRUTADOR', CHECK idem |
| visibilidade_producao | VARCHAR(15) | NOT NULL, DEFAULT 'PUBLICO', CHECK idem |

## PROJETO
| Atributo | Domínio | Restrições |
|----------|---------|------------|
| id_projeto | INT IDENTITY | PK |
| id_perfil | INT | NOT NULL, FK→PERFIL_PESQUISADOR |
| titulo | VARCHAR(200) | NOT NULL |
| resumo_academico | VARCHAR(4000) | NOT NULL |
| resumo_mercadologico_ia | VARCHAR(4000) | NULL |
| detalhes_tecnicos | VARCHAR(4000) | NULL (liberado só com NDA) |
| area_conhecimento | VARCHAR(120) | NOT NULL |
| status_publicacao | VARCHAR(30) | NOT NULL, DEFAULT 'RASCUNHO', CHECK ∈ {RASCUNHO, PENDENTE, PUBLICADO, REPROVADO} |
| data_cadastro | DATETIME2 | NOT NULL, DEFAULT GETDATE() |

## PUBLICACAO
| Atributo | Domínio | Restrições |
|----------|---------|------------|
| id_publicacao | INT IDENTITY | PK |
| id_usuario | INT | NOT NULL, FK→USUARIO |
| tipo_conteudo | VARCHAR(40) | NOT NULL, CHECK ∈ {PESQUISA, EDITAL, VAGA, BOLSA, DEMANDA} |
| titulo | VARCHAR(200) | NOT NULL |
| conteudo | VARCHAR(4000) | NOT NULL |
| status_moderacao | VARCHAR(30) | NOT NULL, DEFAULT 'PENDENTE', CHECK ∈ {PENDENTE, APROVADO, SINALIZADO, REJEITADO} |
| data_publicacao | DATETIME2 | NOT NULL, DEFAULT GETDATE() |

## DEMANDA
| Atributo | Domínio | Restrições |
|----------|---------|------------|
| id_demanda | INT IDENTITY | PK |
| id_usuario | INT | NOT NULL, FK→USUARIO |
| tipo_demanda | VARCHAR(40) | NOT NULL, CHECK ∈ {DESAFIO, PROBLEMA_PUBLICO, EDITAL, VAGA, BOLSA} |
| titulo | VARCHAR(200) | NOT NULL |
| descricao | VARCHAR(4000) | NOT NULL |
| area_conhecimento | VARCHAR(120) | NOT NULL |
| data_publicacao | DATETIME2 | NOT NULL, DEFAULT GETDATE() |
| status | VARCHAR(30) | NOT NULL, DEFAULT 'ATIVA', CHECK ∈ {ATIVA, ENCERRADA, SUSPENSA} |

## MATCHES (entidade MATCH)
| Atributo | Domínio | Restrições |
|----------|---------|------------|
| id_match | INT IDENTITY | PK |
| id_demanda | INT | NOT NULL, FK→DEMANDA |
| id_projeto | INT | NULL, FK→PROJETO |
| id_perfil | INT | NULL, FK→PERFIL_PESQUISADOR |
| score_compatibilidade | DECIMAL(5,2) | NOT NULL, CHECK 0 ≤ valor ≤ 100 |
| justificativa_ia | VARCHAR(1000) | NOT NULL |
| data_match | DATETIME2 | NOT NULL, DEFAULT GETDATE() |
| — | — | CHECK (id_projeto IS NOT NULL OR id_perfil IS NOT NULL) |

## CONTATO
| Atributo | Domínio | Restrições |
|----------|---------|------------|
| id_contato | INT IDENTITY | PK |
| id_origem | INT | NOT NULL, FK→USUARIO |
| id_destino | INT | NOT NULL, FK→USUARIO |
| id_match | INT | NULL, FK→MATCHES |
| status_contato | VARCHAR(30) | NOT NULL, DEFAULT 'SOLICITADO', CHECK ∈ {SOLICITADO, EM_ANDAMENTO, ENCERRADO, BLOQUEADO} |
| status_nda | VARCHAR(30) | NOT NULL, DEFAULT 'NAO_EXIGIDO', CHECK ∈ {NAO_EXIGIDO, PENDENTE, ASSINADO, RECUSADO} |
| data_contato | DATETIME2 | NOT NULL, DEFAULT GETDATE() |

## NDA
| Atributo | Domínio | Restrições |
|----------|---------|------------|
| id_nda | INT IDENTITY | PK |
| id_contato | INT | NOT NULL, FK→CONTATO, **UNIQUE** |
| status | VARCHAR(30) | NOT NULL, DEFAULT 'PENDENTE', CHECK ∈ {PENDENTE, ASSINADO, RECUSADO} |
| data_assinatura | DATETIME2 | NULL |

## CONTRATACAO
| Atributo | Domínio | Restrições |
|----------|---------|------------|
| id_contratacao | INT IDENTITY | PK |
| id_match | INT | NOT NULL, FK→MATCHES |
| tipo_oportunidade | VARCHAR(40) | NOT NULL, CHECK ∈ {VAGA, PILOTO, PARCERIA, PROJETO} |
| status | VARCHAR(30) | NOT NULL, DEFAULT 'ABERTA', CHECK ∈ {ABERTA, CANDIDATURA_ABERTA, EM_NEGOCIACAO, ENCERRADA} |
| data_abertura | DATETIME2 | NOT NULL, DEFAULT GETDATE() |
| desfecho | VARCHAR(50) | NULL, CHECK ∈ {PARCERIA, PILOTO, NEGOCIO_FECHADO, SEM_INTERESSE} |

## PLANO_ASSINATURA
| Atributo | Domínio | Restrições |
|----------|---------|------------|
| id_plano | INT IDENTITY | PK |
| tipo_plano | VARCHAR(40) | NOT NULL, CHECK ∈ {PLUS, INSTITUCIONAL, B2B} |
| id_assinante | INT | NOT NULL, FK→USUARIO |
| status | VARCHAR(30) | NOT NULL, DEFAULT 'ATIVO', CHECK ∈ {ATIVO, SUSPENSO, CANCELADO} |
| data_inicio | DATETIME2 | NOT NULL, DEFAULT GETDATE() |
| data_fim | DATETIME2 | NULL |

## IMPULSIONAMENTO
| Atributo | Domínio | Restrições |
|----------|---------|------------|
| id_impulsionamento | INT IDENTITY | PK |
| id_publicacao | INT | NOT NULL, FK→PUBLICACAO |
| status | VARCHAR(30) | NOT NULL, DEFAULT 'ATIVO', CHECK ∈ {ATIVO, ENCERRADO, CANCELADO} |
| inicio | DATETIME2 | NOT NULL, DEFAULT GETDATE() |
| fim | DATETIME2 | NULL |

## LOG_MODERACAO
| Atributo | Domínio | Restrições |
|----------|---------|------------|
| id_log_moderacao | INT IDENTITY | PK |
| id_conteudo | INT | NOT NULL, FK→PUBLICACAO |
| resultado_ia | VARCHAR(40) | NOT NULL, CHECK ∈ {APROVADO_AUTOMATICO, SPAM_SUSPEITO, FORA_DE_ESCOPO, REVISAO_MANUAL} |
| decisao_humana | VARCHAR(40) | NULL, CHECK ∈ {APROVADO, REJEITADO, PENDENTE} |
| responsavel | INT | NULL, FK→USUARIO |
| data_decisao | DATETIME2 | NOT NULL, DEFAULT GETDATE() |
| observacao | VARCHAR(1000) | NULL |

## KPI
| Atributo | Domínio | Restrições |
|----------|---------|------------|
| id_kpi | INT IDENTITY | PK |
| tipo_kpi | VARCHAR(80) | NOT NULL |
| valor | DECIMAL(18,4) | NOT NULL, CHECK ≥ 0 |
| periodo | DATE | NOT NULL |
| segmento | VARCHAR(50) | NOT NULL, DEFAULT 'GERAL', CHECK ∈ {GERAL, PESQUISADOR, EMPRESA, GOVERNO, INSTITUICAO} |
| fonte | VARCHAR(80) | NOT NULL, DEFAULT 'PLATAFORMA' |
| — | — | **UNIQUE (tipo_kpi, periodo, segmento)** |

## Associativas N:N
| Tabela | PK composta | FKs |
|--------|-------------|-----|
| PERFIL_ODS | (id_perfil, ods) | id_perfil→PERFIL (CASCADE), ods VARCHAR(10) |
| PROJETO_ODS | (id_projeto, ods) | id_projeto→PROJETO (CASCADE) |
| DEMANDA_ODS | (id_demanda, ods) | id_demanda→DEMANDA (CASCADE) |
