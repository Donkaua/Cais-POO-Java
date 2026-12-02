# CAIS — Registro de alterações

Revisão acadêmica de POO e Banco de Dados Aplicado. Base: Cais-POO-Java-main.zip e POO - Período 2 - Ciclo 3.docx.

## 01  |  Escopo e avaliação

**Objetivo da revisão:** Corrigir a implementação Java recebida do integrante sem reiniciar o projeto, preservando o código original e priorizando as exigências de Programação Orientada a Objetos (POO) e Banco de Dados Aplicado do Ciclo 3.

**Escopo definido:** O ZIP contém uma cópia revisada do backend. A entrega de Estrutura de Dados em C e a documentação de Arquitetura de Software e IHM não foram desenvolvidas nesta etapa. As estruturas Java preexistentes foram mantidas; a moderação deixou de depender da fila em memória.

**Referência acadêmica:** POO - Período 2 - Ciclo 3.docx, páginas 2–5: pacotes REST, annotations, Spring Boot, Maven, SQL Server, Docker Compose, verbos HTTP, regras de negócio, herança, classes abstratas e tratamento 4xx/5xx; para BD, modelos, tabelas, índices, automações, dicionário e consultas.

**Decisão arquitetural:** Manter as regras de negócio em service e os controllers como entrada HTTP, mesmo que o enunciado mencione regras nos controllers. É uma separação de responsabilidades; confirmar com o professor se ele exige a implementação diretamente nos controllers.

**Situação:** A revisão foi implementada e verificada parcialmente. Não foi possível executar Maven, Spring Boot, Docker ou SQL Server neste ambiente. Não há garantia de compilação integral nem de aplicação das migrações até os testes reais no laboratório.

## 02  |  Alterações de POO e API

**Organização e reaproveitamento:** domain → model; web → controller; interfaces em pacote próprio (interface é palavra reservada). Imports e testes foram ajustados. Conteudo continua como classe abstrata base de Projeto, Demanda e Publicacao. Serviços passam a depender de ServicoIA, não de ServicoIAMock.

**Relacionamentos JPA:** Entidades receberam @ManyToOne ou @OneToOne nas chaves estrangeiras existentes, com carregamento LAZY e colunas de associação somente leitura. Os IDs continuam sendo gravados como antes; isso evita alterar contratos e duplicar a escrita das colunas. @JsonIgnore evita serialização de relações internas.

**Autenticação e permissões:** AuthService bloqueia cadastro público de ADMIN e uniformiza erro de login. AuthContext reconhece visitante anônimo. SecurityConfig libera somente consultas públicas selecionadas; demais rotas exigem token. JwtAuthFilter consulta o usuário e o papel atual no banco. Moderação restrita a ADMIN; KPIs institucionais exigem verificação.

**Projetos e perfis:** ProjetoService verifica o dono para editar, publicar e alterar tags. PUT /api/projetos/{id} atualiza título, resumo, área e ODS; PUT /api/projetos/{id}/detalhes permite cadastrar detalhes técnicos. PerfilService permite editar instituição, área, Lattes e ODS via PUT /api/perfis/{id}. Cadastro aceita tags; ODS de 1 a 17 são normalizadas e as coleções ficam protegidas.

**Privacidade e NDA:** PerfilResposta filtra os campos conforme o visitante sem modificar a entidade. Projeto oculta detalhes técnicos nas respostas comuns. A rota específica exige autor ou NDA bilateral de contato associado ao projeto. Contatos, matches e contratações verificam participantes; candidatura e desfecho verificam o papel no fluxo. Um match de projeto exige NDA antes da negociação.

**Busca, moderação e erros:** BuscaService aplica termo, tipo, área, ODS e instituição quando existem esses campos no modelo; inclui publicações aprovadas. Demandas respeitam status solicitado. Feed geral retorna aprovadas de todas as seções. Moderação consulta sinalizados no banco ordenados por data/ID, e não remove o item errado. Impulsionamento exige autorização do autor/admin. Validações de tamanho, 400, 401, 403, 405, 409 e 500 foram revisadas.

## 03  |  Alterações de Banco de Dados

**Inicialização e migrações:** docker-compose.yml ganha sqlserver-init, que espera o banco ficar saudável e cria cais se necessário. As portas da API e SQL ficam restritas ao host local por padrão. V1, V2 e V3 permanecem byte a byte iguais; V4__correcoes_integridade.sql aplica mudanças incrementais. A senha do banco permanece de demonstração e JWT usa chave aleatória se não houver segredo configurado.

**Matching e integridade:** ScoreCompatibilidade usa 70 × ODS comuns / ODS da união + 30 se a área for igual. V4 corrige a função SQL (antes somava os conjuntos sem descontar a interseção), usa BIGINT e recalcula os scores antigos. A API recalcula candidatos elegíveis, usa a interface Matchable, impede demandas inativas e valida o dono. A procedure é uma rotina administrativa separada. Bloqueio por demanda e índices únicos filtrados reduzem corridas e impedem duplicatas.

**Restrições e assinatura:** O CHECK de matches passa a exigir exatamente um candidato: projeto ou perfil. V4 acrescenta assinatura_origem e assinatura_destino ao NDA. O status ASSINADO só é permitido com as duas assinaturas e a data final. NDAs antigos marcados assinados voltam a PENDENTE, porque não comprovam aceite bilateral; contatos são sincronizados. Não se apagam registros automaticamente; duplicatas existentes devem ser resolvidas antes da migração.

**Trigger, procedure e KPIs:** O trigger registra a transição de status sem escrever SINALIZADO em decisao_humana. A procedure considera candidatos visíveis e demanda ativa. KPIs contam projetos publicados, demandas ativas e contatos por match distinto. Exclusões com dependências retornam conflito 409, preservando registros vinculados e trilha de auditoria.

**Documentação do banco:** README justifica SQL Server 2022 em vez do PostgreSQL do planejamento inicial e descreve a estrutura real. Modelo lógico e dicionário passam a refletir BIGINT, novas assinaturas e exclusividade de candidato; DER e automações recebem notas V4. Consultas originais permanecem e verificacao-v4.sql reúne checagens de função, trigger, procedure e integridade.

## 04  |  Validação, execução e pendências

**Verificações realizadas:** 89 arquivos Java analisados pelo parser do JDK com release 17: zero erros sintáticos. Caminhos e packages conferidos. YAML do Compose e da aplicação e XML do Maven lidos com sucesso. 27 verificações isoladas executadas em Java puro: ODS válidas/inválidas, score máximo, parcial, zero, tags duplicadas e união vazia. V1–V3 comparadas com o original, sem alterações.

**Testes preparados, não executados:** 47 métodos @Test no total (37 preexistentes e 10 novos). Os novos cobrem bloqueio de ADMIN, NDA bilateral, privacidade do perfil, DTO de detalhes, exclusividade do candidato, ODS, edição por terceiro, filtro de status, visitante anônimo e busca por vaga. Maven e Docker não estão disponíveis; acesso ao Maven Central falhou por DNS. Não foi executada a suíte JUnit nem o script SQL.

**Como validar no Windows:** 1. Na raiz: docker compose up -d; depois docker compose ps -a e docker compose logs sqlserver-init. Confirme Exit 0 no serviço init.
2. No terminal: cd backend; mvn clean test; mvn spring-boot:run.
3. Abra http://localhost:8080/swagger-ui.html. Faça login e clique em Authorize usando o token.
4. Execute docs/database/verificacao-v4.sql no SQL Server e confira o score 100 no primeiro exemplo (seed intacto), ausência de duplicatas e os logs do trigger. Teste também 401/403/409 e o NDA com duas contas.

**Decisões e limites restantes:** IA continua simulada. O score mantém a regra original de ODS + área; cruzamento direto de palavras-chave com peso próprio não foi introduzido sem definição de pesos. Publicações não possuem ODS/área/instituição no esquema; com esses filtros são excluídas para evitar falsos positivos. A procedure não é chamada pela API; demonstra automação de BD. Não há frontend neste ZIP. Contas e senha do seed são apenas para demonstração local.

**Antes de entregar:** Faça backup de banco existente. Confirme execução integral do Spring Boot, Flyway V1–V4, SQL Server e Swagger; valide as rotas com usuários de papéis distintos e ajuste qualquer conflito que apareça em execução. Não use docker compose down -v se quiser preservar os dados. Confirme a interpretação do professor sobre a camada service.
