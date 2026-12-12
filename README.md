# CAIS — Ciclo 3
Projeto acadêmico: Java 17 / Spring Boot, SQL Server e Next.js. Versão reorganizada conforme o Word atualizado. O acesso é demonstrativo, sem autenticação ou autorização; não exponha à internet.

## Executar
Requisitos: Java 17+, Maven 3.9+, Node 22, Docker com Compose.
1. Na raiz: `docker compose up -d`. Aguarde o serviço sqlserver-init concluir (`docker compose logs sqlserver-init`). Use um banco NOVO; as migrations antigas são incompatíveis. Não apague dados existentes sem backup. Para evitar reutilizar o volume anterior, use `docker compose -p cais-ciclo3 up -d` após liberar a porta 1433.
2. Em `backend`: `mvn spring-boot:run`. Flyway cria nove tabelas e insere os 27 registros fictícios. Configure DB_URL, DB_USER e DB_PASSWORD se necessário. Swagger: http://localhost:8080/swagger-ui.html.
3. Em `frontend`: `npm install` e `npm run dev`. Abra http://localhost:3000. O proxy Next encaminha /api ao Java. Configure CAIS_API_URL se necessário.

## Escopo
Cadastro e listagem de sete entidades, autoria múltipla na criação de projetos, catálogo publicado, registro e listagem de interesses. IDs manuais nas entidades cujo SQL não usa IDENTITY. Não há login, pagamento, IA generativa, edição/exclusão pela interface ou controle de propriedade. O campo de resumo mercadológico é preenchido manualmente. A interface foi criada com base na apresentação, pois o Figma não pôde ser inspecionado. Os modelos Java são records documentais; a persistência usa JdbcTemplate com colunas permitidas e parâmetros SQL. Estruturas de dados e testes correspondentes foram preservados do ZIP original. As funcionalidades antigas incompatíveis foram removidas, inclusive seus testes e documentação desatualizada.

## Verificação local
`cd backend && mvn test`; `cd frontend && npm run build`. Execute `docs/consultas.sql` no SSMS: carga inicial esperada 3 projetos, 3 interesses, média 1, máximo 2 e mínimo 0. Confira que o catálogo exibe dois projetos publicados, cadastre um projeto com dois pesquisadores e confira Autorias. Cadastre um interesse novo e tente duplicá-lo (deve falhar). Este ambiente não tinha Maven, SQL Server ou dependências Next instaladas, nem acesso de rede para obtê-las; build e integração ainda precisam ser verificados localmente.
