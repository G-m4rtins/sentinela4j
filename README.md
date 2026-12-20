# Sentinela4j

Scanner de segurança de APIs em Java, com foco em falhas de autorização: um usuário
conseguir acessar dados de outro (BOLA/IDOR).

> **Uso ético:** teste somente sistemas seus ou com autorização por escrito.
> Leia [USO-ETICO.md](USO-ETICO.md) antes de usar.

## Partes do projeto

| Pasta | O que é | Situação |
|---|---|---|
| `api-vulneravel/` | API Spring Boot com falhas propositais, usada como alvo de teste | Falha de autorização em pedidos, com versão corrigida |
| `scanner/` | Linha de comando que encontra as falhas | Ainda não iniciado |

## Rodar o laboratório

Requisitos: JDK 17 ou superior e Docker.

```
cp .env.example .env        # preencha POSTGRES_PASSWORD e LAB_SENHA
docker compose up -d
cd api-vulneravel
./mvnw spring-boot:run      # no PowerShell: .\mvnw.cmd spring-boot:run
```

### Usuários do laboratório

Os três são fictícios, criados na inicialização, e usam a senha definida em `LAB_SENHA`.

| E-mail | Papel |
|---|---|
| `ana@sentinela.local` | Comum |
| `bruno@sentinela.local` | Comum |
| `admin@sentinela.local` | Administrador |

`POST /auth/login` recebe `email` e `senha` e devolve um token JWT, válido por 1 hora ou até
a API reiniciar. `GET /auth/eu` mostra de quem é o token enviado em `Authorization: Bearer`.

### Pedidos

Cada pedido pertence a um usuário. Ana e Bruno começam com dois pedidos fictícios cada, recriados
na inicialização se o usuário estiver sem nenhum. Todas as rotas exigem o token.

| Rota | O que faz |
|---|---|
| `GET /pedidos` | Lista os pedidos do usuário do token |
| `GET /pedidos/{id}` | Consulta um pedido |
| `PUT /pedidos/{id}` | Altera `descricao` e `valor` |
| `DELETE /pedidos/{id}` | Exclui o pedido |

Pedido inexistente recebe 404.

**Falha intencional (BOLA/IDOR, CWE-639):** consulta, alteração e exclusão por ID não verificam o
dono do pedido. Com o token do Bruno, dá para ler, alterar e excluir os pedidos da Ana. A listagem
continua mostrando só os pedidos do usuário do token.

### Versão corrigida

Por padrão, a API inicia vulnerável. O perfil `corrigido` verifica o dono e responde 404 para pedidos
de outro usuário, inclusive para o administrador:

```
./mvnw spring-boot:run "-Dspring-boot.run.profiles=corrigido"
```

As duas versões usam a mesma porta e o mesmo banco: rode uma de cada vez.

A API responde em `http://127.0.0.1:8080/actuator/health`. A API e o banco só aceitam
conexões do próprio computador. **Nunca publique a API vulnerável na internet.**
