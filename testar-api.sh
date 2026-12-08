#!/usr/bin/env bash
# Executa uma requisição de cada endpoint da API e mostra o resultado.
# Uso: ./testar-api.sh   (com a aplicação rodando em http://localhost:8080)
BASE=${BASE:-http://localhost:8080}
ADMIN="admin:admin123"
USER="usuario:usuario123"

req() { # titulo credenciais metodo caminho [json]
  local titulo=$1 cred=$2 metodo=$3 caminho=$4 corpo=$5 out code
  echo "### $titulo"
  echo
  echo '```'
  echo "$metodo $caminho"
  [ -n "$cred" ] && echo "Autenticação: ${cred%%:*}"
  [ -n "$corpo" ] && echo "$corpo"
  echo '```'
  local args=(-s -w '\n%{http_code}' -X "$metodo" "$BASE$caminho")
  [ -n "$cred" ] && args+=(-u "$cred")
  [ -n "$corpo" ] && args+=(-H 'Content-Type: application/json' -d "$corpo")
  out=$(curl "${args[@]}")
  code=$(tail -n1 <<<"$out"); out=$(sed '$d' <<<"$out")
  echo
  echo "Resposta: HTTP $code"
  if [ -n "$out" ]; then
    echo '```json'
    if command -v jq >/dev/null; then jq . <<<"$out"; else echo "$out"; fi
    echo '```'
  fi
  echo
}

echo "## Clientes"
req "POST /clientes - criar cliente" $ADMIN POST /clientes '{"nome":"João Pereira","celular":"(48) 98888-2222","email":"joao@email.com"}'
req "GET /clientes/2 - consultar cliente por ID" $USER GET /clientes/2
req "GET /clientes - listar clientes" $USER GET /clientes
req "PUT /clientes/2 - atualizar cliente" $ADMIN PUT /clientes/2 '{"nome":"João Pereira da Silva","celular":"(48) 97777-3333","email":"joao.silva@email.com"}'
req "POST /clientes - dados inválidos (validação)" $ADMIN POST /clientes '{"nome":"Jo","celular":"123","email":"email-invalido"}'
req "GET /clientes/99 - cliente inexistente" $USER GET /clientes/99

echo "## Marcas"
req "POST /marcas - criar marca" $ADMIN POST /marcas '{"nome":"Toyota"}'
req "GET /marcas/4 - consultar marca por ID" $USER GET /marcas/4
req "GET /marcas - listar marcas" $USER GET /marcas
req "PUT /marcas/4 - atualizar marca" $ADMIN PUT /marcas/4 '{"nome":"Toyota do Brasil"}'
req "POST /marcas - nome duplicado" $ADMIN POST /marcas '{"nome":"Fiat"}'

echo "## Modelos"
req "POST /modelos - criar modelo" $ADMIN POST /modelos '{"descricao":"Corolla 2.0","categoria":"MEDIO","motor":{"potencia":177,"tipoCombustivel":"FLEX"},"marcaId":4}'
req "GET /modelos/4 - consultar modelo por ID" $USER GET /modelos/4
req "GET /modelos - listar modelos" $USER GET /modelos
req "PUT /modelos/4 - atualizar modelo" $ADMIN PUT /modelos/4 '{"descricao":"Corolla Hybrid","categoria":"MEDIO","motor":{"potencia":122,"tipoCombustivel":"GASOLINA"},"marcaId":4}'
req "POST /modelos - categoria inválida" $ADMIN POST /modelos '{"descricao":"Teste","categoria":"ENORME","motor":{"potencia":100,"tipoCombustivel":"FLEX"},"marcaId":1}'

echo "## Veículos"
req "POST /veiculos - criar veículo" $ADMIN POST /veiculos '{"placa":"qrs-4t56","observacoes":"Cliente pediu enceramento","modeloId":4,"corId":2,"clienteId":2}'
req "GET /veiculos/2 - consultar veículo por ID" $USER GET /veiculos/2
req "GET /veiculos - listar veículos" $USER GET /veiculos
req "PUT /veiculos/2 - atualizar veículo" $ADMIN PUT /veiculos/2 '{"placa":"QRS4T56","observacoes":"Lavação completa + higienização","modeloId":4,"corId":3,"clienteId":2}'
req "POST /veiculos - placa duplicada" $ADMIN POST /veiculos '{"placa":"ABC1D23","modeloId":1,"corId":1,"clienteId":1}'
req "POST /veiculos - modelo inexistente" $ADMIN POST /veiculos '{"placa":"XYZ9876","modeloId":99,"corId":1,"clienteId":1}'

echo "## Segurança"
req "GET /veiculos - sem autenticação" "" GET /veiculos
req "POST /marcas - usuário sem permissão (perfil USER)" $USER POST /marcas '{"nome":"Ford"}'

echo "## Exclusões"
req "DELETE /marcas/4 - marca em uso por um modelo" $ADMIN DELETE /marcas/4
req "DELETE /veiculos/2 - remover veículo" $ADMIN DELETE /veiculos/2
req "DELETE /modelos/4 - remover modelo" $ADMIN DELETE /modelos/4
req "DELETE /marcas/4 - remover marca" $ADMIN DELETE /marcas/4
req "DELETE /clientes/2 - remover cliente" $ADMIN DELETE /clientes/2
req "GET /veiculos/2 - confirma que o veículo foi removido" $USER GET /veiculos/2
