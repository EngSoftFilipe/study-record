# Study Record - Contrato da API (Versão em Markdown)

## Study Session

| Campo   | Tipo   | Obrigatório | Observação             |
|---------|--------|-------------|------------------------|
| id      | UUID   | gerado      | criado pelo sistema    |
| date    | data   | sim         | não pode ser futura    |
| minutes | número | sim         | de 0 a 1440 (0h - 24h) |
| note    | texto  | não         | até 500 caracteres     |

## Endpoints

### Cadastrar sessão

**POST** `/study-sessions`

Recebe:
{ "date": "2026-12-09", "minutes": 120, "note": "Controller do cadastro" }

Respostas:
- 201 Created: sessão criada, com o cabeçalho Location apontando para ela
- 400 Bad Request: campo inválido (ex: minutes negativo, date no futuro, date ausente)

### Listar sessões

**GET** `/study-sessions`

Parâmetros opcionais (na URL):
- page: número da página, começando em 0 (padrão: 0)
- size: quantidade de sessões por página (padrão: 10, máximo: 100)
- sort: campo e direção da ordenação, ex: `sort=minutes,asc` (padrão: `date,desc`)

Exemplo: `/study-sessions?page=0&size=20`

Resposta 200 OK:
{
"content": [
{ "id": "a08ce84e-0361-4df2-8d28-f24242d75826", "date": "2026-12-09", "minutes": 120, "note": "Controller do cadastro" }
],
"page": { "size": 20, "number": 0, "totalElements": 1, "totalPages": 1 }
}

Observações:
- size acima de 100 é reduzido para 100
- página sem resultados retorna 200 com "content" vazio

### Buscar sessão por id

**GET** `/study-sessions/{id}`

Respostas:
- 200 OK: sessão encontrada
  { "id": "a08ce84e-0361-4df2-8d28-f24242d75826", "date": "2026-12-09", "minutes": 120, "note": "Controller do cadastro" }
- 400 Bad Request: id não está no formato UUID
- 404 Not Found: sessão não existe
  { "title": "Not Found", "status": 404, "detail": "Sessão de estudos não encontrada.", "instance": "/study-sessions/{id}" }