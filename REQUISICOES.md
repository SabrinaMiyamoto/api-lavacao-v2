# Execução das requisições da API

Cada seção abaixo mostra o tipo da requisição, o corpo enviado, o resultado obtido e uma breve explicação.
As respostas foram geradas executando `./testar-api.sh` com a aplicação rodando em http://localhost:8080
(banco H2 já com os dados iniciais do `data.sql`).

> Para a entrega, tire um print de cada requisição no Swagger (http://localhost:8080/swagger-ui.html) ou no Postman
> e cole a imagem logo abaixo do título correspondente.

## Clientes
### POST /clientes - criar cliente

```
POST /clientes
Autenticação: admin
{"nome":"João Pereira","celular":"(48) 98888-2222","email":"joao@email.com"}
```

**Resposta: HTTP 201**
```json
{
  "id": 2,
  "nome": "João Pereira",
  "celular": "(48) 98888-2222",
  "email": "joao@email.com",
  "dataCadastro": "2026-11-24"
}
```

**Explicação:** Cliente cadastrado com sucesso. A API retorna 201 Created com o id gerado e a data de cadastro preenchida automaticamente.

### GET /clientes/2 - consultar cliente por ID

```
GET /clientes/2
Autenticação: usuario
```

**Resposta: HTTP 200**
```json
{
  "id": 2,
  "nome": "João Pereira",
  "celular": "(48) 98888-2222",
  "email": "joao@email.com",
  "dataCadastro": "2026-11-24"
}
```

**Explicação:** Retorna os dados do cliente de id 2. O usuário comum (perfil USER) pode fazer consultas.

### GET /clientes - listar clientes

```
GET /clientes
Autenticação: usuario
```

**Resposta: HTTP 200**
```json
[
  {
    "id": 1,
    "nome": "Maria Silva",
    "celular": "(48) 99999-1111",
    "email": "maria@email.com",
    "dataCadastro": "2026-11-24"
  },
  {
    "id": 2,
    "nome": "João Pereira",
    "celular": "(48) 98888-2222",
    "email": "joao@email.com",
    "dataCadastro": "2026-11-24"
  }
]
```

**Explicação:** Lista todos os clientes: o cliente inicial do data.sql e o recém-criado.

### PUT /clientes/2 - atualizar cliente

```
PUT /clientes/2
Autenticação: admin
{"nome":"João Pereira da Silva","celular":"(48) 97777-3333","email":"joao.silva@email.com"}
```

**Resposta: HTTP 200**
```json
{
  "id": 2,
  "nome": "João Pereira da Silva",
  "celular": "(48) 97777-3333",
  "email": "joao.silva@email.com",
  "dataCadastro": "2026-11-24"
}
```

**Explicação:** Nome, celular e e-mail foram atualizados; a data de cadastro original foi mantida.

### POST /clientes - dados inválidos (validação)

```
POST /clientes
Autenticação: admin
{"nome":"Jo","celular":"123","email":"email-invalido"}
```

**Resposta: HTTP 400**
```json
{
  "timestamp": "2026-11-24T23:36:34.394093603",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Um ou mais campos estão inválidos",
  "caminho": "/clientes",
  "campos": [
    {
      "campo": "celular",
      "mensagem": "Celular inválido. Use o formato (48) 99999-9999"
    },
    {
      "campo": "email",
      "mensagem": "E-mail inválido"
    },
    {
      "campo": "nome",
      "mensagem": "O nome deve ter entre 3 e 100 caracteres"
    }
  ]
}
```

**Explicação:** O Bean Validation rejeitou o cadastro: nome curto, celular e e-mail em formato inválido. Cada campo com erro aparece na lista "campos".

### GET /clientes/99 - cliente inexistente

```
GET /clientes/99
Autenticação: usuario
```

**Resposta: HTTP 404**
```json
{
  "timestamp": "2026-11-24T23:36:34.499427916",
  "status": 404,
  "erro": "Not Found",
  "mensagem": "Cliente com id 99 não encontrado(a)",
  "caminho": "/clientes/99"
}
```

**Explicação:** A exceção personalizada RecursoNaoEncontradoException gera 404 com mensagem detalhada.

## Marcas
### POST /marcas - criar marca

```
POST /marcas
Autenticação: admin
{"nome":"Toyota"}
```

**Resposta: HTTP 201**
```json
{
  "id": 4,
  "nome": "Toyota"
}
```

**Explicação:** Marca criada com sucesso (201).

### GET /marcas/4 - consultar marca por ID

```
GET /marcas/4
Autenticação: usuario
```

**Resposta: HTTP 200**
```json
{
  "id": 4,
  "nome": "Toyota"
}
```

**Explicação:** Retorna a marca de id 4.

### GET /marcas - listar marcas

```
GET /marcas
Autenticação: usuario
```

**Resposta: HTTP 200**
```json
[
  {
    "id": 2,
    "nome": "Fiat"
  },
  {
    "id": 3,
    "nome": "Honda"
  },
  {
    "id": 4,
    "nome": "Toyota"
  },
  {
    "id": 1,
    "nome": "Volkswagen"
  }
]
```

**Explicação:** Lista as três marcas iniciais e a nova.

### PUT /marcas/4 - atualizar marca

```
PUT /marcas/4
Autenticação: admin
{"nome":"Toyota do Brasil"}
```

**Resposta: HTTP 200**
```json
{
  "id": 4,
  "nome": "Toyota do Brasil"
}
```

**Explicação:** Nome da marca alterado.

### POST /marcas - nome duplicado

```
POST /marcas
Autenticação: admin
{"nome":"Fiat"}
```

**Resposta: HTTP 409**
```json
{
  "timestamp": "2026-11-24T23:36:35.059511415",
  "status": 409,
  "erro": "Conflict",
  "mensagem": "Já existe uma marca com o nome 'Fiat'",
  "caminho": "/marcas"
}
```

**Explicação:** A regra de negócio impede duas marcas com o mesmo nome: RegraNegocioException gera 409 Conflict.

## Modelos
### POST /modelos - criar modelo

```
POST /modelos
Autenticação: admin
{"descricao":"Corolla 2.0","categoria":"MEDIO","motor":{"potencia":177,"tipoCombustivel":"FLEX"},"marcaId":4}
```

**Resposta: HTTP 201**
```json
{
  "id": 4,
  "descricao": "Corolla 2.0",
  "categoria": "MEDIO",
  "motor": {
    "potencia": 177,
    "tipoCombustivel": "FLEX"
  },
  "marca": {
    "id": 4,
    "nome": "Toyota do Brasil"
  }
}
```

**Explicação:** Modelo criado com o motor (composição) e vinculado à marca informada em marcaId. A resposta traz a marca completa.

### GET /modelos/4 - consultar modelo por ID

```
GET /modelos/4
Autenticação: usuario
```

**Resposta: HTTP 200**
```json
{
  "id": 4,
  "descricao": "Corolla 2.0",
  "categoria": "MEDIO",
  "motor": {
    "potencia": 177,
    "tipoCombustivel": "FLEX"
  },
  "marca": {
    "id": 4,
    "nome": "Toyota do Brasil"
  }
}
```

**Explicação:** Retorna o modelo com motor e marca.

### GET /modelos - listar modelos

```
GET /modelos
Autenticação: usuario
```

**Resposta: HTTP 200**
```json
[
  {
    "id": 1,
    "descricao": "Gol 1.0",
    "categoria": "PEQUENO",
    "motor": {
      "potencia": 84,
      "tipoCombustivel": "FLEX"
    },
    "marca": {
      "id": 1,
      "nome": "Volkswagen"
    }
  },
  {
    "id": 2,
    "descricao": "Toro 2.0",
    "categoria": "GRANDE",
    "motor": {
      "potencia": 170,
      "tipoCombustivel": "DIESEL"
    },
    "marca": {
      "id": 2,
      "nome": "Fiat"
    }
  },
  {
    "id": 3,
    "descricao": "CG 160",
    "categoria": "MOTO",
    "motor": {
      "potencia": 15,
      "tipoCombustivel": "GASOLINA"
    },
    "marca": {
      "id": 3,
      "nome": "Honda"
    }
  },
  {
    "id": 4,
    "descricao": "Corolla 2.0",
    "categoria": "MEDIO",
    "motor": {
      "potencia": 177,
      "tipoCombustivel": "FLEX"
    },
    "marca": {
      "id": 4,
      "nome": "Toyota do Brasil"
    }
  }
]
```

**Explicação:** Lista todos os modelos cadastrados.

### PUT /modelos/4 - atualizar modelo

```
PUT /modelos/4
Autenticação: admin
{"descricao":"Corolla Hybrid","categoria":"MEDIO","motor":{"potencia":122,"tipoCombustivel":"GASOLINA"},"marcaId":4}
```

**Resposta: HTTP 200**
```json
{
  "id": 4,
  "descricao": "Corolla Hybrid",
  "categoria": "MEDIO",
  "motor": {
    "potencia": 122,
    "tipoCombustivel": "GASOLINA"
  },
  "marca": {
    "id": 4,
    "nome": "Toyota do Brasil"
  }
}
```

**Explicação:** Descrição e dados do motor atualizados.

### POST /modelos - categoria inválida

```
POST /modelos
Autenticação: admin
{"descricao":"Teste","categoria":"ENORME","motor":{"potencia":100,"tipoCombustivel":"FLEX"},"marcaId":1}
```

**Resposta: HTTP 400**
```json
{
  "timestamp": "2026-11-24T23:36:35.590579693",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Corpo da requisição inválido. Verifique o JSON e os valores dos enums (categoria, tipoCombustivel)",
  "caminho": "/modelos"
}
```

**Explicação:** O valor ENORME não existe no enum ECategoria, então a API responde 400 explicando o problema.

## Veículos
### POST /veiculos - criar veículo

```
POST /veiculos
Autenticação: admin
{"placa":"qrs-4t56","observacoes":"Cliente pediu enceramento","modeloId":4,"corId":2,"clienteId":2}
```

**Resposta: HTTP 201**
```json
{
  "id": 2,
  "placa": "QRS4T56",
  "observacoes": "Cliente pediu enceramento",
  "modelo": {
    "id": 4,
    "descricao": "Corolla Hybrid",
    "categoria": "MEDIO",
    "motor": {
      "potencia": 122,
      "tipoCombustivel": "GASOLINA"
    },
    "marca": {
      "id": 4,
      "nome": "Toyota do Brasil"
    }
  },
  "cor": {
    "id": 2,
    "nome": "Preto"
  },
  "proprietario": {
    "id": 2,
    "nome": "João Pereira da Silva",
    "celular": "(48) 97777-3333",
    "email": "joao.silva@email.com",
    "dataCadastro": "2026-11-24"
  }
}
```

**Explicação:** Veículo criado. A placa enviada como "qrs-4t56" foi padronizada para QRS4T56, e a resposta traz modelo, cor e proprietário.

### GET /veiculos/2 - consultar veículo por ID

```
GET /veiculos/2
Autenticação: usuario
```

**Resposta: HTTP 200**
```json
{
  "id": 2,
  "placa": "QRS4T56",
  "observacoes": "Cliente pediu enceramento",
  "modelo": {
    "id": 4,
    "descricao": "Corolla Hybrid",
    "categoria": "MEDIO",
    "motor": {
      "potencia": 122,
      "tipoCombustivel": "GASOLINA"
    },
    "marca": {
      "id": 4,
      "nome": "Toyota do Brasil"
    }
  },
  "cor": {
    "id": 2,
    "nome": "Preto"
  },
  "proprietario": {
    "id": 2,
    "nome": "João Pereira da Silva",
    "celular": "(48) 97777-3333",
    "email": "joao.silva@email.com",
    "dataCadastro": "2026-11-24"
  }
}
```

**Explicação:** Retorna o veículo de id 2 com todos os relacionamentos.

### GET /veiculos - listar veículos

```
GET /veiculos
Autenticação: usuario
```

**Resposta: HTTP 200**
```json
[
  {
    "id": 1,
    "placa": "ABC1D23",
    "observacoes": "Arranhão na porta traseira",
    "modelo": {
      "id": 1,
      "descricao": "Gol 1.0",
      "categoria": "PEQUENO",
      "motor": {
        "potencia": 84,
        "tipoCombustivel": "FLEX"
      },
      "marca": {
        "id": 1,
        "nome": "Volkswagen"
      }
    },
    "cor": {
      "id": 1,
      "nome": "Branco"
    },
    "proprietario": {
      "id": 1,
      "nome": "Maria Silva",
      "celular": "(48) 99999-1111",
      "email": "maria@email.com",
      "dataCadastro": "2026-11-24"
    }
  },
  {
    "id": 2,
    "placa": "QRS4T56",
    "observacoes": "Cliente pediu enceramento",
    "modelo": {
      "id": 4,
      "descricao": "Corolla Hybrid",
      "categoria": "MEDIO",
      "motor": {
        "potencia": 122,
        "tipoCombustivel": "GASOLINA"
      },
      "marca": {
        "id": 4,
        "nome": "Toyota do Brasil"
      }
    },
    "cor": {
      "id": 2,
      "nome": "Preto"
    },
    "proprietario": {
      "id": 2,
      "nome": "João Pereira da Silva",
      "celular": "(48) 97777-3333",
      "email": "joao.silva@email.com",
      "dataCadastro": "2026-11-24"
    }
  }
]
```

**Explicação:** Lista todos os veículos cadastrados.

### PUT /veiculos/2 - atualizar veículo

```
PUT /veiculos/2
Autenticação: admin
{"placa":"QRS4T56","observacoes":"Lavação completa + higienização","modeloId":4,"corId":3,"clienteId":2}
```

**Resposta: HTTP 200**
```json
{
  "id": 2,
  "placa": "QRS4T56",
  "observacoes": "Lavação completa + higienização",
  "modelo": {
    "id": 4,
    "descricao": "Corolla Hybrid",
    "categoria": "MEDIO",
    "motor": {
      "potencia": 122,
      "tipoCombustivel": "GASOLINA"
    },
    "marca": {
      "id": 4,
      "nome": "Toyota do Brasil"
    }
  },
  "cor": {
    "id": 3,
    "nome": "Prata"
  },
  "proprietario": {
    "id": 2,
    "nome": "João Pereira da Silva",
    "celular": "(48) 97777-3333",
    "email": "joao.silva@email.com",
    "dataCadastro": "2026-11-24"
  }
}
```

**Explicação:** Observações e cor (agora Prata) atualizadas.

### POST /veiculos - placa duplicada

```
POST /veiculos
Autenticação: admin
{"placa":"ABC1D23","modeloId":1,"corId":1,"clienteId":1}
```

**Resposta: HTTP 409**
```json
{
  "timestamp": "2026-11-24T23:36:36.13883215",
  "status": 409,
  "erro": "Conflict",
  "mensagem": "Já existe um veículo com a placa ABC1D23",
  "caminho": "/veiculos"
}
```

**Explicação:** Já existe um veículo com essa placa, então a API responde 409.

### POST /veiculos - modelo inexistente

```
POST /veiculos
Autenticação: admin
{"placa":"XYZ9876","modeloId":99,"corId":1,"clienteId":1}
```

**Resposta: HTTP 404**
```json
{
  "timestamp": "2026-11-24T23:36:36.241353167",
  "status": 404,
  "erro": "Not Found",
  "mensagem": "Modelo com id 99 não encontrado(a)",
  "caminho": "/veiculos"
}
```

**Explicação:** O modelo 99 não existe, então a API responde 404 antes de salvar o veículo.

## Segurança
### GET /veiculos - sem autenticação

```
GET /veiculos
```

**Resposta: HTTP 401**
```json
{
  "timestamp": "2026-11-24T23:36:36.266968998",
  "status": 401,
  "erro": "Unauthorized",
  "mensagem": "Autenticação necessária. Informe usuário e senha (HTTP Basic)",
  "caminho": "/veiculos"
}
```

**Explicação:** O Spring Security bloqueia a requisição sem usuário e senha (401).

### POST /marcas - usuário sem permissão (perfil USER)

```
POST /marcas
Autenticação: usuario
{"nome":"Ford"}
```

**Resposta: HTTP 403**
```json
{
  "timestamp": "2026-11-24T23:36:36.383011127",
  "status": 403,
  "erro": "Forbidden",
  "mensagem": "Acesso negado: seu usuário não tem permissão para esta operação",
  "caminho": "/marcas"
}
```

**Explicação:** O usuário "usuario" só pode consultar; criar exige perfil ADMIN (403).

## Exclusões
### DELETE /marcas/4 - marca em uso por um modelo

```
DELETE /marcas/4
Autenticação: admin
```

**Resposta: HTTP 409**
```json
{
  "timestamp": "2026-11-24T23:36:36.500896082",
  "status": 409,
  "erro": "Conflict",
  "mensagem": "Não é possível excluir a marca: existem modelos vinculados a ela",
  "caminho": "/marcas/4"
}
```

**Explicação:** A marca não pode ser excluída porque ainda há um modelo ligado a ela (409).

### DELETE /veiculos/2 - remover veículo

```
DELETE /veiculos/2
Autenticação: admin
```

**Resposta: HTTP 204**

**Explicação:** Veículo removido. A API responde 204 No Content (sem corpo).

### DELETE /modelos/4 - remover modelo

```
DELETE /modelos/4
Autenticação: admin
```

**Resposta: HTTP 204**

**Explicação:** Sem veículos ligados, o modelo pode ser removido (204).

### DELETE /marcas/4 - remover marca

```
DELETE /marcas/4
Autenticação: admin
```

**Resposta: HTTP 204**

**Explicação:** Sem modelos ligados, a marca agora pode ser removida (204).

### DELETE /clientes/2 - remover cliente

```
DELETE /clientes/2
Autenticação: admin
```

**Resposta: HTTP 204**

**Explicação:** Cliente removido (204).

### GET /veiculos/2 - confirma que o veículo foi removido

```
GET /veiculos/2
Autenticação: usuario
```

**Resposta: HTTP 404**
```json
{
  "timestamp": "2026-11-24T23:36:37.023600329",
  "status": 404,
  "erro": "Not Found",
  "mensagem": "Veículo com id 2 não encontrado(a)",
  "caminho": "/veiculos/2"
}
```

**Explicação:** A consulta confirma que o veículo foi excluído (404).

