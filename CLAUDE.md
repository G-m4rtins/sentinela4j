# sentinela4j

Scanner de segurança de APIs (linha de comando `sentinela`), com foco em BOLA/IDOR, e uma
API propositalmente vulnerável usada como alvo local.

## Estrutura
- `api-vulneravel/`: Java 17 + Spring Boot (Maven). Pacote `io.github.gm4rtins.sentinela4j.api`.
- `scanner/`: ainda não criado.

## Regras
- As falhas da API vulnerável são intencionais: não as corrija fora da versão corrigida
  (perfil `corrigido` do Spring; sem ele, a API inicia vulnerável).
- API e banco só podem escutar em `127.0.0.1`. Nunca fazer deploy público da API.
- Repositório público: nunca versionar `.env`, `.mcp.json`, `CLAUDE.local.md`, relatórios de
  varredura, dados reais, caminhos pessoais ou links privados.
- O scanner só testa alvos permitidos (`localhost` por padrão). Ver `USO-ETICO.md`.

## Comandos (dentro de `api-vulneravel/`)
- Rodar: `./mvnw spring-boot:run` · Testes: `./mvnw test` (exigem Docker, usam Testcontainers)
- Build: `./mvnw package`
- Migrations: Flyway em `src/main/resources/db/migration` (`V1__descricao.sql`)

## Banco
- Postgres 17 no container `sentinela4j-db`, porta **5434**, database `sentinela4j`.
  Subir com `docker compose up -d` na raiz. O MCP `postgres` deste projeto acessa esse banco.
