# Study Record - Contrato da API (Versão em Markdown)

## Study Session

| Campo     | Tipo     | Obrigatório | Observação          |
|-----------|----------|-------------|---------------------|
| id        | UUID     | gerado      | criado pelo sistema |
| date      | data     | sim         | não pode ser futura |
| minutes   | número   | sim         | de 0 a 1440 (0h - 24h)      |
| note      | texto    | não         | até 500 caracteres  |

