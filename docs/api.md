# Study Record - Contrato da API (Versão em Markdown)

## Study Session

| Campo     | Tipo     | Obrigatório | Observação          |
|-----------|----------|-------------|---------------------|
| id        | UUID     | gerado      | criado pelo sistema |
| date      | data     | sim         | não pode ser futura |
| minutes   | número   | sim         | de 0 a 1440 (0h - 24h)      |
| note      | texto    | não         | até 500 caracteres  |

## Endpoints

### Cadastrar sessão

**POST** `/study-sessions`

Recebe:
```json
{ "date": "2026-12-09", "minutes": 120, "note": "Controller do cadastro" }
```

Respostas:
- 201 Created: sessão criada, com o cabeçalho Location apontando para ela
- 400 Bad Request: campo inválido (ex: minutes negativo, date no futuro, date ausente)
