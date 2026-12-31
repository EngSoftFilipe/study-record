# Study Record - Contrato da API (Versão em Markdown)

## Informações gerais

- URL base (local): `http://localhost:8080`
- Formato: a API recebe e devolve JSON
- Datas: sempre no formato ano-mês-dia, ex: `2026-12-09`
- Erros: todas as respostas de erro seguem o formato ProblemDetail (RFC 9457), sem detalhes internos da aplicação

Exemplo de erro:
```json
{ "title": "Bad Request", "status": 400, "detail": "Failed to convert 'id' with value: 'abc'" }
```

## Study Session

| Campo   | Tipo   | Obrigatório | Observação                                |
|---------|--------|-------------|-------------------------------------------|
| id      | UUID   | gerado      | criado pelo sistema                       |
| date    | data   | sim         | não pode ser futura, uma sessão por data  |
| minutes | número | sim         | de 0 a 1440 (0h - 24h)                    |
| note    | texto  | não         | até 500 caracteres                        |

Regra: só pode existir uma sessão por data. Para adicionar mais tempo a um dia já registrado, use o PUT.

## Endpoints

### Cadastrar sessão

**POST** `/study-sessions`

Cabeçalho obrigatório: `Content-Type: application/json`

Recebe:
```json
{ "date": "2026-12-09", "minutes": 120, "note": "Controller do cadastro" }
```

Respostas:
- 201 Created: sessão criada, sem corpo, com o cabeçalho Location apontando para ela
  ex: `Location: http://localhost:8080/study-sessions/a08ce84e-0361-4df2-8d28-f24242d75826`
- 400 Bad Request: campo inválido (ex: minutes negativo, date no futuro, date ausente)
- 409 Conflict: já existe uma sessão registrada nesta data
```json
{ "title": "Conflict", "status": 409, "detail": "Já existe uma sessão registrada nesta data." }
```

### Listar sessões

**GET** `/study-sessions`

Parâmetros opcionais (na URL):
- date: filtra as sessões de um dia, no formato ano-mês-dia, ex: `date=2026-12-09`
- page: número da página, começando em 0 (padrão: 0)
- size: quantidade de sessões por página (padrão: 10, máximo: 100)
- sort: campo e direção da ordenação, ex: `sort=minutes,asc` (padrão: `date,desc`)

Exemplos:
- `/study-sessions?page=0&size=20`
- `/study-sessions?date=2026-12-09`

Respostas:
- 200 OK: página de sessões
```json
{
  "content": [
    { "id": "a08ce84e-0361-4df2-8d28-f24242d75826", "date": "2026-12-09", "minutes": 120, "note": "Controller do cadastro" }
  ],
  "page": { "size": 20, "number": 0, "totalElements": 1, "totalPages": 1 }
}
```
- 400 Bad Request: date fora do formato ano-mês-dia

Observações:
- size acima de 100 é reduzido para 100
- página sem resultados (ou data sem sessões) retorna 200 com "content" vazio

### Buscar sessão por id

**GET** `/study-sessions/{id}`

Respostas:
- 200 OK: sessão encontrada
```json
{ "id": "a08ce84e-0361-4df2-8d28-f24242d75826", "date": "2026-12-09", "minutes": 120, "note": "Controller do cadastro" }
```
- 400 Bad Request: id não está no formato UUID
- 404 Not Found: sessão não existe
```json
{ "title": "Not Found", "status": 404, "detail": "Sessão de estudos não encontrada.", "instance": "/study-sessions/{id}" }
```

### Atualizar sessão

**PUT** `/study-sessions/{id}`

Cabeçalho obrigatório: `Content-Type: application/json`

Recebe (todos os campos, com as mesmas regras do cadastro):
```json
{ "date": "2026-12-15", "minutes": 90, "note": "Revisão do PUT" }
```

Respostas:
- 200 OK: sessão atualizada
```json
{ "id": "a08ce84e-0361-4df2-8d28-f24242d75826", "date": "2026-12-15", "minutes": 90, "note": "Revisão do PUT" }
```
- 400 Bad Request: campo inválido, JSON ausente ou data fora do formato ano-mês-dia
- 404 Not Found: sessão não existe
- 409 Conflict: a nova data já pertence a outra sessão
```json
{ "title": "Conflict", "status": 409, "detail": "Já existe uma sessão registrada nesta data." }
```

Observação:
- manter a mesma data da própria sessão não gera conflito; repetir o mesmo PUT sempre retorna 200 com o mesmo resultado (idempotente)

### Remover sessão

**DELETE** `/study-sessions/{id}`

Respostas:
- 204 No Content: sessão removida, sem corpo
- 400 Bad Request: id não está no formato UUID
- 404 Not Found: sessão não existe (inclusive se já tiver sido removida)

## User

| Campo    | Tipo  | Obrigatório | Observação                                            |
|----------|-------|-------------|-------------------------------------------------------|
| id       | UUID  | gerado      | criado pelo sistema                                   |
| email    | texto | sim         | formato de e-mail, até 255 caracteres, único          |
| password | texto | sim         | de 8 a 72 caracteres, nunca é devolvida nas respostas |

Regras:
- o e-mail é salvo em letras minúsculas: `Usuario@Exemplo.com` e `usuario@exemplo.com` são a mesma conta
- a senha é salva apenas como hash (BCrypt)

## Endpoints de usuário

### Cadastrar usuário

**POST** `/users`

Cabeçalho obrigatório: `Content-Type: application/json`

Recebe:
```json
{ "email": "usuario@exemplo.com", "password": "senha-de-exemplo" }
```

Respostas:
- 201 Created: usuário criado, sem corpo
- 400 Bad Request: campo inválido (ex: e-mail fora do formato, senha com menos de 8 caracteres)
- 409 Conflict: cadastro não concluído
```json
{ "title": "Conflict", "status": 409, "detail": "Não foi possível concluir o cadastro com esses dados." }
```