# Study Record

API REST para registrar sessões de estudo: o dia, quanto tempo foi estudado e um resumo do que foi feito.

Nasceu de uma necessidade real: acompanhar a própria rotina de estudos com dados, em vez de depender da memória ou de anotações soltas.

## Sobre o projeto

Cada sessão representa um dia de estudo. O usuário informa a data, os minutos estudados e uma nota de até 500 caracteres com tudo o que fez naquele dia.

Regra principal: **só existe uma sessão por data**. Para somar mais tempo a um dia já registrado, a sessão é atualizada com PUT, e não duplicada.

## Funcionalidades

- Cadastro, listagem, busca, atualização e remoção de sessões (CRUD completo)
- Listagem paginada e ordenada, com filtro por data
- Uma sessão por dia, garantida pelo banco, com resposta 409 em caso de repetição
- Cadastro de usuário com e-mail e senha
- Validação dos dados de entrada (data não pode ser futura, minutos entre 0 e 1440, nota até 500 caracteres, formato do e-mail, tamanho da senha)
- Respostas de erro padronizadas em ProblemDetail (RFC 9457), sem expor stack trace ou SQL

## Tecnologias

- Java 21
- Spring Boot 4 (Web MVC, Data JPA, Validation)
- PostgreSQL 17
- Flyway (versionamento do banco)
- Spring Security Crypto (hash de senha com BCrypt)
- Docker Compose (banco local)
- Lombok
- JUnit 5

## Endpoints

| Método | Rota                   | Descrição                         | Sucesso |
|--------|------------------------|-----------------------------------|---------|
| POST   | `/study-sessions`      | Cadastra uma sessão               | 201     |
| GET    | `/study-sessions`      | Lista sessões (paginação e filtro)| 200     |
| GET    | `/study-sessions/{id}` | Busca uma sessão pelo id          | 200     |
| PUT    | `/study-sessions/{id}` | Atualiza uma sessão               | 200     |
| DELETE | `/study-sessions/{id}` | Remove uma sessão                 | 204     |
| POST   | `/users`               | Cadastra um usuário               | 201     |

Exemplo de cadastro:

```http
POST /study-sessions
Content-Type: application/json

{ "date": "2026-12-09", "minutes": 120, "note": "Controller do cadastro" }
```

O contrato completo, com parâmetros, exemplos e todas as respostas de erro, está em [docs/api.md](docs/api.md).

## Decisões técnicas

- **Uma sessão por dia no banco, não só no código.** A regra é uma constraint `UNIQUE` na coluna `date`. O service traduz a violação para uma exceção de negócio, e o handler global responde 409. Assim são feitas uma ida só ao banco e não há condição de corrida entre requisições simultâneas, o que aconteceria com um `exists` antes do `save`.
- **Erros sem vazamento de detalhes internos.** O handler global estende `ResponseEntityExceptionHandler`, então até os erros do próprio Spring (JSON inválido, id fora do formato UUID, método não suportado) saem em ProblemDetail, sem trace.
- **Senha guardada como hash.** O service aplica BCrypt antes de salvar, então a senha original nunca chega ao banco. Ela também não aparece nas respostas nem no `toString()` do DTO, para não vazar em log.
- **E-mail como login.** É único por natureza e difícil de esquecer, ao contrário de um nome de usuário. É salvo em minúsculas, para que a mesma conta não seja criada duas vezes.
- **DTOs na entrada e na saída.** A entidade nunca é exposta diretamente. O id vem sempre da URL, nunca do corpo da requisição.
- **Banco versionado com Flyway.** O Hibernate só valida o schema (`ddl-auto: validate`). Toda mudança na estrutura do banco é uma migration nova, e as já aplicadas nunca são editadas.
- **Paginação com limite.** O tamanho da página tem teto de 100 itens, para que uma requisição não consiga pedir a tabela inteira.
- **Credenciais fora do código.** Usuário e senha do banco ficam em um `.env`, que não é versionado.

## Como rodar

Pré-requisitos: Java 21 e Docker.

1. Clone o repositório:
   ```bash
   git clone https://github.com/EngSoftFilipe/study-record.git
   cd study-record
   ```

2. Crie o `.env` a partir do exemplo e preencha com os seus valores:
   ```bash
   cp .env.example .env
   ```

3. Suba o banco:
   ```bash
   docker compose up -d
   ```
   O PostgreSQL fica disponível na porta `5433`.

4. Rode a aplicação:
   ```bash
   ./mvnw spring-boot:run
   ```
   No Windows: `mvnw.cmd spring-boot:run`

A API sobe em `http://localhost:8080`, e o Flyway cria as tabelas automaticamente na primeira execução.

## Testes

```bash
./mvnw test
```

- Testes unitários do controller, do handler global e dos DTOs, com JUnit e um service falso escrito à mão
- `UserServiceTest` e `StudyRecordApplicationTests` sobem o contexto completo e precisam do banco rodando

Uma refatoração dos testes com Mockito e `@WebMvcTest` está planejada.

## Estrutura

```
src/main/java/br/com/projects/studyrecord
├── config               # configurações do Spring
├── controller           # endpoints HTTP
│   ├── common           # handler global de erros
│   └── dto              # objetos de entrada e saída
├── exceptions           # exceções de negócio
├── model                # entidades JPA
├── repository           # acesso ao banco (Spring Data)
└── service              # regras de negócio

src/main/resources
├── application.yaml
└── db/migration         # migrations do Flyway
```

## Próximos passos

- [ ] Erros de validação detalhados por campo no handler global
- [ ] Filtro por intervalo de datas (`from` e `to`)
- [ ] Documentação interativa com Swagger/OpenAPI
- [ ] Testes com Mockito e `@WebMvcTest`
- [ ] Autenticação com Spring Security e JWT, com sessões por usuário
- [ ] Confirmação de conta por e-mail

## Autor

Filipe Gabriel - [GitHub](https://github.com/EngSoftFilipe) | [Portfólio](https://engsoftfilipe.github.io)