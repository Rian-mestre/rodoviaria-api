# Rodoviária API

[![CI](https://github.com/Rian-mestre/rodoviaria-api/actions/workflows/ci.yml/badge.svg)](https://github.com/Rian-mestre/rodoviaria-api/actions/workflows/ci.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9-7F52FF?logo=kotlin&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![JWT](https://img.shields.io/badge/Auth-JWT-000000?logo=jsonwebtokens&logoColor=white)

API REST para a gestão de uma rodoviária: cadastro de paradas, ônibus e horários, controle de viagens com motorista e venda de passagens com controle de lotação.

Projeto acadêmico desenvolvido no curso de Análise e Desenvolvimento de Sistemas (UNIPAR).

## Funcionalidades

- **Autenticação com JWT** para passageiros e motoristas, com senhas guardadas como hash BCrypt e nunca devolvidas pela API.
- **Cadastro de ônibus, paradas e horários**, com busca de paradas por rua.
- **Venda de passagens com controle de lotação.** Durante a compra, o horário fica travado no banco (lock pessimista), então duas compras simultâneas não conseguem pegar o mesmo assento.
- **Ciclo de vida das viagens:** `disponivel` → `em_andamento` → `finalizada`. O motorista pode assumir uma viagem ou ser trocado.
- **Busca de viagens por trecho** (origem e destino).
- **Documentação interativa** com Swagger UI.
- **Erros padronizados:** id inexistente devolve 404 e corpo inválido devolve 400, sempre em JSON.

## Tecnologias

| Camada | Tecnologia |
| --- | --- |
| Linguagem | Kotlin 1.9 (JVM 17) |
| Framework | Spring Boot 3.2 (Web, Data JPA, Security, Validation) |
| Banco de dados | PostgreSQL 16 (H2 em memória nos testes) |
| Autenticação | JWT (jjwt) + BCrypt |
| Documentação | springdoc-openapi (Swagger UI) |
| Build e CI | Maven Wrapper + GitHub Actions |
| Ambiente local | Docker Compose |

## Arquitetura

O código é organizado em camadas:

```
src/main/kotlin/com/seuprojeto/rodoviaria
├── config/         CORS e documentação OpenAPI
├── controllers/    endpoints REST
├── dto/            objetos de resposta
├── exceptions/     tratamento global de erros
├── mappers/        conversão de entidade para DTO
├── models/         entidades JPA
├── repositories/   acesso a dados (Spring Data JPA)
├── security/       filtro e geração de tokens JWT
└── services/       regras de negócio (venda de passagens, senhas)
```

### Modelo de dados

```mermaid
erDiagram
    PASSAGEIRO ||--o{ TICKET : compra
    HORARIO_PARADA ||--o{ TICKET : "assento em"
    ONIBUS ||--o{ HORARIO_PARADA : atende
    PARADA ||--o{ HORARIO_PARADA : recebe
    PARADA ||--o{ TICKET : destino
    PARADA ||--o{ VIAGEM : "origem e destino"
    MOTORISTA |o--o{ VIAGEM : conduz
```

### Compra de passagem

```mermaid
sequenceDiagram
    participant C as Cliente
    participant API as TicketController
    participant S as TicketService
    participant DB as PostgreSQL
    C->>API: POST /api/tickets/comprar (Bearer token)
    API->>S: comprarTicket(...)
    S->>DB: SELECT ... FOR UPDATE no horário
    S->>DB: conta as passagens confirmadas
    alt ainda há assento
        S->>DB: INSERT da passagem (próximo assento)
        API-->>C: 200 com a passagem
    else ônibus lotado
        API-->>C: 409 "Sem assentos disponíveis"
    end
```

## Como rodar

**Pré-requisitos:** JDK 17 ou mais recente e Docker (ou um PostgreSQL instalado na máquina).

```bash
git clone https://github.com/Rian-mestre/rodoviaria-api.git
cd rodoviaria-api

docker compose up -d       # sobe o PostgreSQL na porta 5432
./mvnw spring-boot:run     # sobe a API em http://localhost:8080
```

No Windows, use `mvnw.cmd spring-boot:run`.

Com a API no ar, a documentação fica em **http://localhost:8080/swagger-ui.html**. Para testar as rotas protegidas por lá, cadastre um passageiro, copie o `token` da resposta e cole no botão **Authorize**.

### Variáveis de ambiente

Todas têm um valor padrão para desenvolvimento local.

| Variável | Padrão | Descrição |
| --- | --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/rodoviaria` | URL JDBC do banco |
| `DB_USERNAME` | `postgres` | Usuário do banco |
| `DB_PASSWORD` | `postgres` | Senha do banco |
| `JWT_SECRET` | valor de desenvolvimento | Segredo que assina os tokens (mínimo de 32 caracteres; troque em produção) |
| `JWT_EXPIRATION_MS` | `3600000` | Validade do token (1 hora) |
| `PORT` | `8080` | Porta HTTP |

## Testes

```bash
./mvnw test
```

Os testes de integração sobem a aplicação inteira com H2 em memória, então não precisam de Docker. Eles cobrem cadastro e login, proteção das rotas com JWT, venda de passagens respeitando a lotação do ônibus, os códigos de erro e a documentação OpenAPI. O GitHub Actions roda os testes a cada push e pull request.

## Endpoints

🔓 público · 🔒 exige o cabeçalho `Authorization: Bearer <token>`

| Método | Rota | Acesso | Descrição |
| --- | --- | :---: | --- |
| `POST` | `/api/passageiros/register` | 🔓 | Cadastra passageiro e devolve o token |
| `POST` | `/api/passageiros/login` | 🔓 | Login de passageiro |
| `POST` | `/api/motoristas/register` | 🔓 | Cadastra motorista e devolve o token |
| `POST` | `/api/motoristas/login` | 🔓 | Login de motorista |
| `GET` | `/api/paradas` | 🔓 | Lista as paradas |
| `GET` | `/api/paradas/buscar?rua=` | 🔓 | Busca paradas pela rua |
| `POST` | `/api/paradas` | 🔒 | Cadastra parada |
| `PUT` | `/api/paradas/{id}` | 🔒 | Edita parada |
| `DELETE` | `/api/paradas/{id}` | 🔒 | Remove parada |
| `GET` | `/api/onibus` | 🔒 | Lista os ônibus |
| `GET` | `/api/onibus/{id}` | 🔒 | Busca ônibus pelo id |
| `POST` | `/api/onibus` | 🔒 | Cadastra ônibus |
| `PUT` | `/api/onibus/{id}` | 🔒 | Edita ônibus |
| `DELETE` | `/api/onibus/{id}` | 🔒 | Remove ônibus |
| `POST` | `/api/horarios` | 🔒 | Cria horário de um ônibus em uma parada |
| `GET` | `/api/horarios/parada/{paradaId}` | 🔒 | Horários de uma parada |
| `POST` | `/api/tickets/comprar` | 🔒 | Compra passagem (respeita a lotação) |
| `GET` | `/api/tickets/passageiro/{id}` | 🔒 | Passagens de um passageiro |
| `GET` | `/api/tickets/onibus/{id}` | 🔒 | Passagens vendidas para um ônibus |
| `POST` | `/api/viagens` | 🔒 | Cria viagem (motorista opcional) |
| `GET` | `/api/viagens?status=` | 🔒 | Lista viagens, com filtro opcional por status |
| `GET` | `/api/viagens/aguardando` | 🔒 | Viagens sem motorista |
| `GET` | `/api/viagens/buscar?origem=&destino=` | 🔒 | Busca viagens por trecho |
| `POST` | `/api/viagens/{id}/assumir` | 🔒 | Motorista assume a viagem |
| `PUT` | `/api/viagens/{id}/motorista` | 🔒 | Troca o motorista |
| `POST` | `/api/viagens/{id}/finalizar` | 🔒 | Finaliza a viagem |
| `DELETE` | `/api/viagens/{id}` | 🔒 | Remove a viagem |

### Exemplo de uso

```bash
# 1. Cadastrar um passageiro (a resposta traz o token)
curl -X POST http://localhost:8080/api/passageiros/register \
  -H "Content-Type: application/json" \
  -d '{"nome": "Ana", "email": "ana@email.com", "senha": "123456"}'

# 2. Usar o token nas rotas protegidas
curl http://localhost:8080/api/onibus \
  -H "Authorization: Bearer SEU_TOKEN"
```

## Autor

**Rian Rosa Miranda**: [github.com/Rian-mestre](https://github.com/Rian-mestre)
