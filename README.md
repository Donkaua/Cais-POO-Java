# 🏗️ Cais — Hub de Inovação e Pesquisa de Recife

> **Marketplace de conhecimento** entre academia, empresas e governo.
> Um projeto do **Projeto Integrador — Arquitetura de Software** (CST em Análise e Desenvolvimento de Sistemas).

---

## 📌 Sobre o projeto

O **Cais** conecta a produção acadêmica e científica de Recife às demandas de empresas e do setor público, transformando o Hub em uma **rede segmentada de conhecimento e talento** — com inteligência artificial apoiando tradução, categorização, matching, perfil e moderação.

| | |
|---|---|
| **Nome** | Cais (ex-Hub de Inovação e Pesquisa de Recife) |
| **Problema** | A produção acadêmica permanece pouco visível fora das universidades, enquanto empresas e governo têm dificuldade para localizar pesquisas, soluções e talentos aplicáveis a problemas reais. |
| **Objetivo** | Transformar essa lacuna em uma rede segmentada, com IA apoiando tradução, categorização, matching, perfil e moderação. |
| **Entregável atual** | Documentação de requisitos, arquitetura e qualidade (fase de levantamento) |

### 👥 Público-alvo

- Pesquisadores individuais
- Grupos e laboratórios de pesquisa
- Empresas e recrutadores
- Agentes governamentais
- Universidades e instituições

### 🔀 Escopo consolidado

O sistema contempla o fluxo de **oferta acadêmica**, o fluxo de **demanda** de mercado/governo, **busca e filtros inteligentes**, **matching explicável**, **contato com proteção de propriedade intelectual** e camadas futuras de contratação, monetização, impacto institucional e governança.

---

## ✨ Funcionalidades principais

### Núcleo do MVP (Estórias 1–6)

| # | Estória | Resumo |
|---|---------|--------|
| 1 | Criar Perfil do Pesquisador | Currículo vivo, público e com visibilidade campo a campo, vinculado ao Lattes. |
| 2 | Cadastrar Projeto com IA | Resumo acadêmico + tradução mercadológica e categorização (ODS/área) por IA. |
| 3 | Publicar no Feed Segmentado | Seções: Pesquisas, Editais/Vagas, Bolsas e Demandas. |
| 4 | Buscar e Filtrar Conteúdos | Busca inteligente por ODS, área do conhecimento, instituição e tipo de conteúdo. |
| 5 | Cadastrar Demanda | Empresas e governo publicam desafios, problemas públicos, editais, vagas e bolsas. |
| 6 | Encontrar Matches | Motor de matching com **score de compatibilidade** e **justificativa gerada por IA**. |

### Camadas de evolução (Estórias 7–11)

| # | Estória | Fase |
|---|---------|------|
| 7 | Contato e Proteção de Conteúdo Sensível (NDA) | 🟡 Camada de negócio |
| 8 | Candidatura, Convite e Contratação | 🟡 Camada de negócio |
| 9 | Acompanhar Impacto e Indicadores (KPIs) | 🔵 Camada institucional |
| 10 | Moderação, Governança e Compliance | 🔵 Camada institucional |
| 11 | Recursos de Monetização (planos, impulsionamento, B2B) | 🟡 Camada de negócio |

**Pontos transversais:** autenticação com identificação de tipo de conta, LGPD, auditoria de moderação, dashboard de impacto e painel administrativo.

---

## 🗂️ Diagrama de pastas

### Estrutura atual do repositório

O repositório está hoje na **fase de documentação** — os artefatos do projeto Integrador:

```
CaisHUB/
│
├── 📄 README.md
│       └── Este documento: visão geral, stack e roteiro do projeto.
│
├── 📄 Levantamento_de_Requisitos_CaisV3-1.pdf
│       └── Documento de visão, 11 estórias de usuário, modelo de dados,
│           protótipo de telas, RNFs, KPIs, roadmap, riscos e relatório de uso de IA.
│
├── 📄 Frameworks e Diagrama de Classes - Cais.pdf
│       └── Stack tecnológica (Spring Boot, React, PostgreSQL, IA),
│           diagrama de classes e classes Java do núcleo do MVP.
│
├── 📄 Feedback_Cais_Atributos_Qualidade.docx
│       └── Feedback avaliativo sobre atributos de qualidade
│           (arquitetura e modelo de negócio) + pontos de evolução.
│
└── 📄 2ª Atividade_Ferramenta_Analise_Diaria.pdf
        └── Atividade avaliativa: as 5 perguntas da ferramenta
            de análise diária aplicadas ao projeto.
```

### Estrutura atual do ZIP (backend acadêmico)

Estrutura do backend Java e arquivos de banco de dados entregues nesta versão:

```
CaisHUB/
│
├── README.md
├── docker-compose.yml                 # 🔧 inicia SQL Server e cria o banco cais
├── .env.example                       # 🔧 variáveis de ambiente (JWT, LLM API key…)
│
├── docs/database/                     # DER, modelo lógico, dicionário, SQL
└── backend/
    ├── pom.xml
    └── src/
        ├── main/java/br/edu/recife/cais/
        │   ├── config/                # Segurança e Swagger
        │   ├── model/                 # entidades, enums e DTOs
        │   ├── interfaces/            # Matchable e ServicoIA
        │   ├── controller/            # endpoints REST
        │   ├── repository/            # acesso aos dados
        │   ├── service/               # regras de negócio e IA simulada
        │   ├── exception/             # tratamento HTTP
        │   ├── security/              # autenticação JWT
        │   └── structures/            # código legado de apoio Java
        ├── main/resources/db/migration/ # Flyway V1–V4 / SQL Server
        └── test/java/                 # JUnit + Mockito
```

> A primeira árvore acima é uma referência aos documentos de planejamento, não uma lista de arquivos contidos neste ZIP. O frontend é uma etapa à parte; este pacote contém a API e o banco.

---

## 🛠️ Stack tecnológica

| Camada | Tecnologias |
|--------|-------------|
| **Backend** | Spring Boot (Java 17+), Spring Data JPA + Hibernate, Spring Security + JWT, springdoc-openapi (Swagger), Bean Validation |
| **Banco de dados** | SQL Server 2022, T-SQL, Flyway e JDBC |
| **Frontend (planejado, fora deste ZIP)** | React + TypeScript, Tailwind CSS |
| **IA** | Implementação simulada `ServicoIAMock` por heurísticas, sem integração externa |
| **Infra e qualidade** | Maven, JUnit 5 + Mockito, Docker |

---

### Justificativa da escolha do SGBD

O SQL Server foi adotado por exigência explícita da entrega de POO do Ciclo 3, que prevalece sobre o PostgreSQL previsto nos documentos iniciais. É um SGBD relacional apropriado para preservar integridade entre usuário, perfil, projeto, demanda e match por meio de PKs, FKs, CHECKs, UNIQUE e transações. O T-SQL oferece funções, procedures, triggers e índices pedidos em Banco de Dados Aplicado. A edição Developer do SQL Server 2022 permite uso de desenvolvimento e testes no laboratório sem licença de produção; Docker padroniza a instalação, JDBC integra o Java e Flyway versiona os scripts para reproduzir o modelo físico. O custo de recursos do container e a dependência do Docker são limitações, por isso a execução deve ser ensaiada no laboratório. A escolha não pressupõe licenciamento de produção nem benchmarks comparativos.

## 🗄️ Modelo de dados (resumo)

Entidades principais do MVP — detalhadas em `Levantamento_de_Requisitos_CaisV3-1.pdf`, seção 4:

```
USUARIO ──1:0..1──▶ PERFIL_PESQUISADOR ──1:N──▶ PROJETO
   │                    │                       │
   │                    └───────┬───────────────┘
   │                       implements Matchable
   │
   ├──1:N──▶ PUBLICACAO   (tipo: PESQUISA | EDITAL | VAGA | BOLSA | DEMANDA)
   ├──1:N──▶ DEMANDA      (tipo: DESAFIO | PROBLEMA_PUBLICO | EDITAL | VAGA | BOLSA)
   └──1:N──▶ MATCH ──────▶ score_compatibilidade + justificativa_IA

# Fase 2/3 (simplificadas): Contato, Nda, Contratacao,
#                            PlanoAssinatura, Impulsionamento, LogModeracao, Kpi
```

**Enums centrais:** `TipoConta` (PESQUISADOR, EMPRESA, GOVERNO, INSTITUICAO, ADMIN), `StatusPublicacao`, `TipoConteudo`, `StatusModeracao`, `TipoDemanda`, `StatusDemanda`.

**Contrato-chave:** a interface `Matchable` (`getTagsOds()`, `getAreaConhecimento()`) é implementada por `Projeto`, `Demanda` e `PerfilPesquisador`, permitindo que o motor de matching compare demandas a soluções de forma uniforme.

---

## 🧭 Roadmap

| Fase | Nome | Entregas |
|------|------|----------|
| **1** | MVP acadêmico | Perfil/currículo vivo · feed segmentado · busca e filtros com categorização por IA · matching com score e justificativa por IA |
| **2** | Camada de negócio | Contratação · plano Plus · impulsionamento patrocinado · plano institucional · plano B2B |
| **3** | Camada institucional | Dashboard de impacto · Comitê Tripartite · grupos/laboratórios · integrações com universidades |

---

## ⚠️ Riscos e pontos em aberto

- **Conflito de incentivo** — garantir tecnicamente que o impulsionamento pago **não altere** o score de match (RF14). *Pendente de mecanismo técnico: serviços separados, filtro de "sponsored" antes do ranking ou auditoria.*
- **LGPD** — modelar desde o início as permissões de acesso por tipo de visitante e nível de visibilidade.
- **Visibilidade seletiva por campo (RF03)** — apontada como "a base técnica mais sensível do novo escopo"; merece tratamento próprio.
- **Moderação** — definir política de conteúdo e fluxo de revisão humana antes do lançamento das seções de rede social.
- **Propriedade intelectual** — detalhar quais campos/documentos aparecem antes e depois do NDA.
- **Serviços de IA** — definir quais APIs cobrem as cinco aplicações previstas.
- **Modelagem de dados** — detalhar entidades, relacionamentos, permissões e auditoria antes da modelagem física.
- **Metas numéricas** — quantificar metas de desempenho (ex.: p95 < 300 ms) e estabelecer a stack real de implementação.

---

## 📊 Requisitos não funcionais

- **Desempenho:** resposta às principais operações em até **2 segundos**.
- **Segurança:** validação de entradas, autenticação e verificação de `tipo_conta`.
- **Privacidade:** alinhamento à **LGPD** para perfis, currículos e visibilidade seletiva.
- **Propriedade intelectual:** níveis de visibilidade impedindo exposição indevida de conteúdo técnico.
- **Auditoria:** registro de conteúdos sinalizados pela IA e decisões humanas de moderação.
- **Arquitetura:** separação clara entre **motor de matching** e **exibição/publicidade paga**.
- **Disponibilidade:** meta de **99% de uptime**.
- **Compatibilidade:** principais navegadores modernos + desktop, tablet e smartphone.
- **Escalabilidade e integridade** de dados; **integração futura** com repositórios das universidades.

### 🎯 KPIs principais

Volume de conexões e pedidos de contato · projetos/perfis/demandas ativos · tráfego por tipo de conta · taxa de conversão *match → contato → negócio fechado* · matches e taxa de interação · assinaturas por plano · receita de impulsionamento · NPS por tipo de usuário · indicadores de impacto social, econômico e ambiental.

---

## ▶️ Como executar

### Pré-requisitos
- Java 17+, Maven 3.9+
- Docker (SQL Server 2022)

```powershell
# Na raiz, inicializar o banco (aguardar o init finalizar com código 0)
docker compose up -d
docker compose logs sqlserver-init
docker compose ps -a

# Backend em outro terminal, depois do init finalizar
cd backend
mvn clean test
mvn spring-boot:run
```

Swagger: http://localhost:8080/swagger-ui.html. Use `/api/auth/login`, copie o token e clique em Authorize (Bearer JWT). O Flyway aplica V1–V4 e o Hibernate valida as tabelas.

**Ambiente local:** Java 17+, Maven, Docker. SQL Server e API escutam apenas no loopback do host por padrão. A senha de demonstração do banco é apenas para o laboratório. Se alterar `DB_PASSWORD`, defina a mesma variável no terminal antes de executar Compose e Maven (o Java não carrega `.env` automaticamente). `JWT_SECRET` é opcional para estudo: se ausente, uma chave aleatória é gerada ao iniciar, invalidando tokens anteriores. Para produção configure segredo persistente, credenciais próprias, TLS e remova os usuários de demonstração.

**Login de exemplo (senha `senha123`):** `ana@ufpe.br` (PESQUISADOR), `bruno@empresa.br` (EMPRESA), `carla@recife.gov` (GOVERNO), `fabio@cais.org` (ADMIN). Nunca exponha este ambiente de demonstração publicamente.

**Atenção:** V4 preserva os registros e exige dados sem matches duplicados/ambíguos. NDAs assinados antigos retornam a PENDENTE pois não comprovam duas assinaturas. Faça backup antes de migrar um banco existente. Não use `docker compose down -v` se precisar manter dados.

**Alterações da revisão:** `PUT /api/perfis/{id}` atualiza dados e ODS; `PUT /api/projetos/{id}` atualiza título, resumo, área e ODS; `PUT /api/projetos/{id}/detalhes` cadastra detalhes; a leitura desses detalhes exige dono ou NDA bilateral associado ao projeto. Moderação exclusiva de ADMIN; KPIs para ADMIN e instituições verificadas; os demais dados privados exigem autenticação e vínculo. A fila de moderação é consultada no banco, e o projeto em C de Estrutura de Dados é separado.

### Principais endpoints

| Método | Rota | Estória |
|--------|------|---------|
| POST | `/api/auth/register` · `/api/auth/login` | transversal (JWT) |
| POST/GET | `/api/perfis` · `/api/perfis/{id}` | 1 — perfil + visibilidade |
| POST/GET/PUT | `/api/projetos` | 2 — projeto + IA |
| POST/GET | `/api/publicacoes` · `/api/feed/{secao}` | 3 — feed segmentado |
| GET | `/api/busca?termo=&ods=&area=&instituicao=` | 4 — busca e filtros |
| POST/GET | `/api/demandas` | 5 — demandas |
| POST/GET | `/api/demandas/{id}/matches` | 6 — matching |
| POST | `/api/contatos` · `/api/contatos/{id}/nda` | 7 — contato/NDA |
| POST/GET | `/api/contratacoes` | 8 — contratação |
| GET/POST | `/api/admin/kpis` | 9 — KPIs (ADMIN/INSTITUICAO) |
| GET/POST | `/api/moderacao/fila` · `/moderacao/{id}/decisao` | 10 — moderação |
| POST/GET | `/api/planos` · `/api/impulsionamentos` | 11 — monetização |

---

## 🤖 Relatório de uso da IA

- **IA utilizada:** ChatGPT
- **Finalidade:** consolidar requisitos de duas documentações do projeto e adaptá-los ao formato de documento de levantamento de requisitos — mantendo estórias de usuário, campos, regras, validações, comportamentos, protótipo de telas e requisitos não funcionais.
- O relatório completo com o prompt de apoio está em `Levantamento_de_Requisitos_CaisV3-1.pdf`, seção 10.

---

## 📚 Índice de documentos

| Documento | Conteúdo |
|-----------|----------|
| `Levantamento_de_Requisitos_CaisV3-1.pdf` | Visão do sistema, 11 estórias, banco de dados, protótipo de telas, RNFs, KPIs, roadmap, riscos, relatório de IA |
| `Frameworks e Diagrama de Classes - Cais.pdf` | Stack, diagrama de classes e código-fonte das classes Java (MVP e fases futuras) |
| `Feedback_Cais_Atributos_Qualidade.docx` | Feedback de qualidade — pontos fortes, pontos de evolução e recomendações de negócio |
| `2ª Atividade_Ferramenta_Analise_Diaria.pdf` | As 5 perguntas da ferramenta de análise diária aplicadas ao Cais |

---

## 📖 Contexto acadêmico

**Projeto Integrador 2026.2**
CST em Análise e Desenvolvimento de Sistemas

*Cliente institucional em estudo: Porto Digital e Prefeitura do Recife (origem do projeto e âncora do Dashboard de Impacto).*

### Verificação antes da apresentação
Execute `mvn clean test` e, após iniciar a API, rode `docs/database/verificacao-v4.sql` no SQL Server. O script foi preparado para conferir score, integridade, trigger e procedure; as operações de teste usam rollback. Consulte `docs/ALTERACOES.md` para o histórico e as limitações da revisão.
