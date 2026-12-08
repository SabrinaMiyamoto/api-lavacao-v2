# API Lavação de Veículos

API REST em **Java 17 + Spring Boot 3** para gestão de clientes, veículos, marcas, modelos e cores de uma lavação.

Tecnologias: Spring Web, Spring Data JPA, H2 (ou MySQL), Lombok, Jakarta Bean Validation, ModelMapper, Swagger (springdoc-openapi) e Spring Security.

## Estrutura do projeto

```
src/main/java/br/com/lavacao
├── LavacaoApiApplication.java   classe principal
├── model/        Marca, Modelo, Motor, Cliente, Cor, Veiculo, ECategoria, ETipoCombustivel
├── repository/   interfaces JpaRepository
├── service/      regras de negócio
├── dto/          DTOs de entrada (Request, com validações) e saída (Response)
├── controller/   endpoints REST (CRUD)
├── config/       ModelMapper, Swagger (OpenAPI) e Spring Security
└── exception/    exceções personalizadas e tratamento global de erros
src/main/resources
├── application.properties         configuração com H2 em memória (padrão)
├── application-mysql.properties   configuração para MySQL (perfil "mysql")
└── data.sql                       dados iniciais (cores, marcas, modelos, 1 cliente, 1 veículo)
```

### Modelo de dados (conforme o diagrama de classes)

- **Veiculo**: id, placa, observacoes → pertence a um **Modelo**, uma **Cor** e um **Cliente** (proprietário).
- **Modelo**: id, descricao, categoria (`ECategoria`) → pertence a uma **Marca** e é composto por um **Motor**.
- **Motor**: potencia, tipoCombustivel (`ETipoCombustivel`). Por ser composição, é `@Embeddable` e fica gravado na tabela do modelo.
- **Marca**: id, nome. **Cor**: id, nome.
- **Cliente**: id, nome, celular, email, dataCadastro (preenchida automaticamente).
- `ECategoria`: PEQUENO, MEDIO, GRANDE, MOTO, PADRAO.
- `ETipoCombustivel`: GASOLINA, ETANOL, FLEX, DIESEL, GNV, OUTRO.

## Endpoints

| Recurso  | Endpoints |
|----------|-----------|
| Clientes | `POST /clientes`, `GET /clientes/{id}`, `GET /clientes`, `PUT /clientes/{id}`, `DELETE /clientes/{id}` |
| Marcas   | `POST /marcas`, `GET /marcas/{id}`, `GET /marcas`, `PUT /marcas/{id}`, `DELETE /marcas/{id}` |
| Modelos  | `POST /modelos`, `GET /modelos/{id}`, `GET /modelos`, `PUT /modelos/{id}`, `DELETE /modelos/{id}` |
| Veículos | `POST /veiculos`, `GET /veiculos/{id}`, `GET /veiculos`, `PUT /veiculos/{id}`, `DELETE /veiculos/{id}` |
| Cores (extra) | `POST /cores`, `GET /cores/{id}`, `GET /cores`, `PUT /cores/{id}`, `DELETE /cores/{id}` |

O CRUD de cores não é pedido no enunciado, mas foi incluído porque todo veículo precisa de uma cor.

### Exemplos de corpo (JSON)

```json
// POST /clientes
{ "nome": "João Pereira", "celular": "(48) 98888-2222", "email": "joao@email.com" }

// POST /marcas
{ "nome": "Toyota" }

// POST /modelos
{ "descricao": "Corolla 2.0", "categoria": "MEDIO",
  "motor": { "potencia": 177, "tipoCombustivel": "FLEX" }, "marcaId": 4 }

// POST /veiculos
{ "placa": "QRS4T56", "observacoes": "Cliente pediu enceramento",
  "modeloId": 4, "corId": 2, "clienteId": 2 }
```

## Segurança (Spring Security)

Autenticação **HTTP Basic** com dois usuários em memória:

| Usuário | Senha | Perfil | Permissões |
|---------|-------|--------|-----------|
| `admin` | `admin123` | ADMIN | GET, POST, PUT e DELETE |
| `usuario` | `usuario123` | USER | somente GET |

- Sem autenticação → **401 Unauthorized**.
- Usuário `usuario` tentando criar/alterar/excluir → **403 Forbidden**.
- Swagger e console do H2 são públicos.

## Validação e tratamento de erros

Os DTOs de entrada usam Jakarta Bean Validation (`@NotBlank`, `@Email`, `@Pattern`, `@Size`, `@NotNull`, `@Positive`...) com mensagens em português.
Todos os erros voltam no mesmo formato:

```json
{
  "timestamp": "2026-11-24T23:36:34.394",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Um ou mais campos estão inválidos",
  "caminho": "/clientes",
  "campos": [ { "campo": "email", "mensagem": "E-mail inválido" } ]
}
```

| Situação | Status |
|----------|--------|
| Campos inválidos / JSON ou enum inválido | 400 |
| Sem login | 401 |
| Sem permissão | 403 |
| Registro não encontrado (`RecursoNaoEncontradoException`) | 404 |
| Regra de negócio violada (`RegraNegocioException`): placa, e-mail ou nome duplicado; excluir marca/modelo/cor/cliente em uso | 409 |

## Como rodar localmente

Pré-requisitos: **JDK 17 ou superior** e **Maven 3.9+** (ou use o IntelliJ/Eclipse/VS Code, que já trazem o Maven).

```bash
# 1. Rodar direto pelo Maven
mvn spring-boot:run

# ou 2. Gerar o .jar e executar
mvn clean package
java -jar target/lavacao-api-1.0.0.jar
```

Depois de iniciar:

- Swagger (documentação e testes): http://localhost:8080/swagger-ui.html → clique em **Authorize** e entre com `admin` / `admin123`.
- Console do H2: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:lavacao`, usuário `sa`, senha em branco).

No IntelliJ: abra a pasta do projeto, aguarde o Maven baixar as dependências, instale o plugin **Lombok** (se pedir, ative *Enable annotation processing*) e execute `LavacaoApiApplication`.

### Testes

```bash
mvn test                 # testes automatizados (MockMvc)
./testar-api.sh          # com a aplicação rodando: chama todos os endpoints com curl
```

### Usando MySQL em vez do H2

1. Tenha um MySQL rodando (por exemplo: `docker run -d --name mysql -e MYSQL_ROOT_PASSWORD=root -p 3306:3306 mysql:8`).
2. Rode com o perfil `mysql`:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
# ou
java -jar target/lavacao-api-1.0.0.jar --spring.profiles.active=mysql
```

As credenciais podem ser trocadas pelas variáveis `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` e `DB_PASSWORD` (padrão: `localhost`, `3306`, `lavacao`, `root`, `root`). O banco é criado automaticamente.

## Implantação

### Docker

```bash
docker build -t lavacao-api .
docker run -p 8080:8080 lavacao-api
```

### Nuvem (ex.: Render, Railway ou Fly.io)

1. Envie o projeto para um repositório no GitHub.
2. Crie um novo serviço Web na plataforma apontando para o repositório. Ela detecta o `Dockerfile` e faz o build sozinha.
3. Configure a porta **8080**. Para usar um banco MySQL gerenciado, defina as variáveis `SPRING_PROFILES_ACTIVE=mysql`, `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` e `DB_PASSWORD`.
4. Acesse `https://<seu-app>/swagger-ui.html`.

Sem Docker, qualquer servidor com Java 17 pode rodar o `.jar`: copie `target/lavacao-api-1.0.0.jar` e execute `java -jar lavacao-api-1.0.0.jar`.
