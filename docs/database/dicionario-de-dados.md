# CAIS — Dicionário de Dados

> Modelo preenchido conforme o enunciado de Banco de Dados — Ciclo 3.
> SGBD: Microsoft SQL Server 2022.

---

## Tabela: USUARIO

| Campo | Tipo | Tamanho | Nulo | PK | FK | Default | Domínio / Observação |
|-------|------|---------|------|----|----|---------|----------------------|
| id_usuario | INT IDENTITY(1000,10) | 4 | Não | Sim | — | auto | Autonumeração iniciando em 1000, incremento 10 |
| nome | VARCHAR | 150 | Não | — | — | — | Nome completo do usuário |
| email | VARCHAR | 200 | Não | — | — | — | Único no sistema (login) |
| senha_hash | VARCHAR | 255 | Não | — | — | — | Hash BCrypt da senha |
| tipo_conta | VARCHAR | 20 | Não | — | — | — | PESQUISADOR / EMPRESA / GOVERNO / INSTITUICAO / ADMIN |
| verificado | BIT | 1 | Não | — | — | 0 | 0 = não verificado, 1 = verificado |
| data_cadastro | DATETIME2 | 8 | Não | — | — | GETDATE() | Data de criação da conta |

---

## Tabela: PERFIL_PESQUISADOR

| Campo | Tipo | Tamanho | Nulo | PK | FK | Default | Domínio / Observação |
|-------|------|---------|------|----|----|---------|----------------------|
| id_perfil | INT IDENTITY | 4 | Não | Sim | — | auto | Chave natural do perfil |
| id_usuario | INT | 4 | Não | — | Sim → USUARIO (CASCADE) | — | 1:1 com usuário (UNIQUE) |
| instituicao | VARCHAR | 150 | Não | — | — | — | Instituição de vínculo |
| area_conhecimento | VARCHAR | 120 | Não | — | — | — | Área principal de atuação |
| link_lattes | VARCHAR | 255 | Sim | — | — | — | URL do currículo Lattes |
| resumo_publico | VARCHAR | 2000 | Sim | — | — | — | Texto exibido conforme visibilidade |
| resumo_sugerido_ia | VARCHAR | 2000 | Sim | — | — | — | Sugestão pendente de aprovação |
| resumo_aprovado | BIT | 1 | Não | — | — | 0 | 1 = pesquisador aprovou a publicação |
| visibilidade_resumo | VARCHAR | 15 | Não | — | — | PUBLICO | PUBLICO / RECRUTADOR / PRIVADO |
| visibilidade_contato | VARCHAR | 15 | Não | — | — | RECRUTADOR | idem |
| visibilidade_producao | VARCHAR | 15 | Não | — | — | PUBLICO | idem |

---

## Tabela: PROJETO

| Campo | Tipo | Tamanho | Nulo | PK | FK | Default | Domínio / Observação |
|-------|------|---------|------|----|----|---------|----------------------|
| id_projeto | INT IDENTITY | 4 | Não | Sim | — | auto | |
| id_perfil | INT | 4 | Não | — | Sim → PERFIL_PESQUISADOR | — | Dono do projeto |
| titulo | VARCHAR | 200 | Não | — | — | — | Título da pesquisa |
| resumo_academico | VARCHAR | 4000 | Não | — | — | — | Texto original do pesquisador |
| resumo_mercadologico_ia | VARCHAR | 4000 | Sim | — | — | — | Tradução gerada pela IA (editável) |
| detalhes_tecnicos | VARCHAR | 4000 | Sim | — | — | — | Conteúdo sensível — exibido só com NDA |
| area_conhecimento | VARCHAR | 120 | Não | — | — | — | |
| status_publicacao | VARCHAR | 30 | Não | — | — | RASCUNHO | RASCUNHO / PENDENTE / PUBLICADO / REPROVADO |
| data_cadastro | DATETIME2 | 8 | Não | — | — | GETDATE() | |

---

## Tabela: PUBLICACAO

| Campo | Tipo | Tamanho | Nulo | PK | FK | Default | Domínio / Observação |
|-------|------|---------|------|----|----|---------|----------------------|
| id_publicacao | INT IDENTITY | 4 | Não | Sim | — | auto | |
| id_usuario | INT | 4 | Não | — | Sim → USUARIO | — | Autor |
| tipo_conteudo | VARCHAR | 40 | Não | — | — | — | PESQUISA / EDITAL / VAGA / BOLSA / DEMANDA |
| titulo | VARCHAR | 200 | Não | — | — | — | Título do card do feed |
| conteudo | VARCHAR | 4000 | Não | — | — | — | Corpo do texto |
| status_moderacao | VARCHAR | 30 | Não | — | — | PENDENTE | PENDENTE / APROVADO / SINALIZADO / REJEITADO |
| data_publicacao | DATETIME2 | 8 | Não | — | — | GETDATE() | |

---

## Tabela: DEMANDA

| Campo | Tipo | Tamanho | Nulo | PK | FK | Default | Domínio / Observação |
|-------|------|---------|------|----|----|---------|----------------------|
| id_demanda | INT IDENTITY | 4 | Não | Sim | — | auto | |
| id_usuario | INT | 4 | Não | — | Sim → USUARIO | — | Conta EMPRESA/GOVERNO |
| tipo_demanda | VARCHAR | 40 | Não | — | — | — | DESAFIO / PROBLEMA_PUBLICO / EDITAL / VAGA / BOLSA |
| titulo | VARCHAR | 200 | Não | — | — | — | |
| descricao | VARCHAR | 4000 | Não | — | — | — | Descrição do problema/oportunidade |
| area_conhecimento | VARCHAR | 120 | Não | — | — | — | |
| data_publicacao | DATETIME2 | 8 | Não | — | — | GETDATE() | |
| status | VARCHAR | 30 | Não | — | — | ATIVA | ATIVA / ENCERRADA / SUSPENSA |

---

## Tabela: MATCHES (entidade MATCH)

| Campo | Tipo | Tamanho | Nulo | PK | FK | Default | Domínio / Observação |
|-------|------|---------|------|----|----|---------|----------------------|
| id_match | INT IDENTITY | 4 | Não | Sim | — | auto | |
| id_demanda | INT | 4 | Não | — | Sim → DEMANDA | — | Lado demanda do N:N |
| id_projeto | INT | 4 | Sim | — | Sim → PROJETO | — | Solução (alternante com perfil) |
| id_perfil | INT | 4 | Sim | — | Sim → PERFIL_PESQUISADOR | — | Solução (alternante com projeto) |
| score_compatibilidade | DECIMAL(5,2) | — | Não | — | — | — | 0.00 a 100.00 (CHECK) |
| justificativa_ia | VARCHAR | 1000 | Não | — | — | — | Texto gerado pela IA simulada |
| data_match | DATETIME2 | 8 | Não | — | — | GETDATE() | |

---

## Tabela: CONTATO

| Campo | Tipo | Tamanho | Nulo | PK | FK | Default | Domínio / Observação |
|-------|------|---------|------|----|----|---------|----------------------|
| id_contato | INT IDENTITY | 4 | Não | Sim | — | auto | |
| id_origem | INT | 4 | Não | — | Sim → USUARIO | — | Quem solicita |
| id_destino | INT | 4 | Não | — | Sim → USUARIO | — | Quem é contatado |
| id_match | INT | 4 | Sim | — | Sim → MATCHES | — | Match de origem (quando houver) |
| status_contato | VARCHAR | 30 | Não | — | — | SOLICITADO | SOLICITADO / EM_ANDAMENTO / ENCERRADO / BLOQUEADO |
| status_nda | VARCHAR | 30 | Não | — | — | NAO_EXIGIDO | NAO_EXIGIDO / PENDENTE / ASSINADO / RECUSADO |
| data_contato | DATETIME2 | 8 | Não | — | — | GETDATE() | |

---

## Tabela: NDA

| Campo | Tipo | Tamanho | Nulo | PK | FK | Default | Domínio / Observação |
|-------|------|---------|------|----|----|---------|----------------------|
| id_nda | INT IDENTITY | 4 | Não | Sim | — | auto | |
| id_contato | INT | 4 | Não | — | Sim → CONTATO (UNIQUE) | — | 1:1 com contato |
| status | VARCHAR | 30 | Não | — | — | PENDENTE | PENDENTE / ASSINADO / RECUSADO |
| data_assinatura | DATETIME2 | 8 | Sim | — | — | NULL | Preenchida na assinatura |

---

## Tabela: CONTRATACAO

| Campo | Tipo | Tamanho | Nulo | PK | FK | Default | Domínio / Observação |
|-------|------|---------|------|----|----|---------|----------------------|
| id_contratacao | INT IDENTITY | 4 | Não | Sim | — | auto | |
| id_match | INT | 4 | Não | — | Sim → MATCHES | — | Deve existir match válido |
| tipo_oportunidade | VARCHAR | 40 | Não | — | — | — | VAGA / PILOTO / PARCERIA / PROJETO |
| status | VARCHAR | 30 | Não | — | — | ABERTA | ABERTA / CANDIDATURA_ABERTA / EM_NEGOCIACAO / ENCERRADA |
| data_abertura | DATETIME2 | 8 | Não | — | — | GETDATE() | |
| desfecho | VARCHAR | 50 | Sim | — | — | NULL | PARCERIA / PILOTO / NEGOCIO_FECHADO / SEM_INTERESSE |

---

## Tabela: PLANO_ASSINATURA

| Campo | Tipo | Tamanho | Nulo | PK | FK | Default | Domínio / Observação |
|-------|------|---------|------|----|----|---------|----------------------|
| id_plano | INT IDENTITY | 4 | Não | Sim | — | auto | |
| tipo_plano | VARCHAR | 40 | Não | — | — | — | PLUS / INSTITUCIONAL / B2B |
| id_assinante | INT | 4 | Não | — | Sim → USUARIO | — | |
| status | VARCHAR | 30 | Não | — | — | ATIVO | ATIVO / SUSPENSO / CANCELADO |
| data_inicio | DATETIME2 | 8 | Não | — | — | GETDATE() | |
| data_fim | DATETIME2 | 8 | Sim | — | — | NULL | Preenchido no cancelamento |

---

## Tabela: IMPULSIONAMENTO

| Campo | Tipo | Tamanho | Nulo | PK | FK | Default | Domínio / Observação |
|-------|------|---------|------|----|----|---------|----------------------|
| id_impulsionamento | INT IDENTITY | 4 | Não | Sim | — | auto | |
| id_publicacao | INT | 4 | Não | — | Sim → PUBLICACAO | — | Conteúdo patrocinado |
| status | VARCHAR | 30 | Não | — | — | ATIVO | ATIVO / ENCERRADO / CANCELADO |
| inicio | DATETIME2 | 8 | Não | — | — | GETDATE() | |
| fim | DATETIME2 | 8 | Sim | — | — | NULL | |

---

## Tabela: LOG_MODERACAO

| Campo | Tipo | Tamanho | Nulo | PK | FK | Default | Domínio / Observação |
|-------|------|---------|------|----|----|---------|----------------------|
| id_log_moderacao | INT IDENTITY | 4 | Não | Sim | — | auto | |
| id_conteudo | INT | 4 | Não | — | Sim → PUBLICACAO | — | Conteúdo auditado |
| resultado_ia | VARCHAR | 40 | Não | — | — | — | APROVADO_AUTOMATICO / SPAM_SUSPEITO / FORA_DE_ESCOPO / REVISAO_MANUAL |
| decisao_humana | VARCHAR | 40 | Sim | — | — | NULL | APROVADO / REJEITADO / PENDENTE |
| responsavel | INT | 4 | Sim | — | Sim → USUARIO | — | Membro do comitê |
| data_decisao | DATETIME2 | 8 | Não | — | — | GETDATE() | |
| observacao | VARCHAR | 1000 | Sim | — | — | NULL | Justificativa da decisão |

---

## Tabela: KPI

| Campo | Tipo | Tamanho | Nulo | PK | FK | Default | Domínio / Observação |
|-------|------|---------|------|----|----|---------|----------------------|
| id_kpi | INT IDENTITY | 4 | Não | Sim | — | auto | |
| tipo_kpi | VARCHAR | 80 | Não | — | — | — | Ex.: MATCHES_GERADOS, TAXA_CONVERSION_MATCH |
| valor | DECIMAL(18,4) | — | Não | — | — | — | ≥ 0 (CHECK) |
| periodo | DATE | — | Não | — | — | — | Dia do indicador |
| segmento | VARCHAR | 50 | Não | — | — | GERAL | GERAL / PESQUISADOR / EMPRESA / GOVERNO / INSTITUICAO |
| fonte | VARCHAR | 80 | Não | — | — | PLATAFORMA | Origem do dado |

*UNIQUE (tipo_kpi, periodo, segmento).*

---

## Tabelas associativas

### PERFIL_ODS
| Campo | Tipo | Nulo | PK | FK |
|-------|------|------|----|----|
| id_perfil | INT | Não | Sim | → PERFIL_PESQUISADOR (CASCADE) |
| ods | VARCHAR(10) | Não | Sim | — | Ex.: ODS-11 |

### PROJETO_ODS
| Campo | Tipo | Nulo | PK | FK |
|-------|------|------|----|----|
| id_projeto | INT | Não | Sim | → PROJETO (CASCADE) |
| ods | VARCHAR(10) | Não | Sim | — |

### DEMANDA_ODS
| Campo | Tipo | Nulo | PK | FK |
|-------|------|------|----|----|
| id_demanda | INT | Não | Sim | → DEMANDA (CASCADE) |
| ods | VARCHAR(10) | Não | Sim | — |
