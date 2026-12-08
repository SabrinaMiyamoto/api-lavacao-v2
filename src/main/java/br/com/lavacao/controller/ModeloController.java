package br.com.lavacao.controller;

import br.com.lavacao.dto.ModeloRequestDTO;
import br.com.lavacao.dto.ModeloResponseDTO;
import br.com.lavacao.service.ModeloService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/modelos")
@RequiredArgsConstructor
@Tag(name = "Modelos", description = "CRUD de modelos")
public class ModeloController {

    private final ModeloService service;

    @PostMapping
    @Operation(summary = "Criar um modelo")
    @ApiResponse(responseCode = "201", description = "Modelo criado")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "409", description = "Violação de regra de negócio")
    public ResponseEntity<ModeloResponseDTO> criar(@RequestBody @Valid ModeloRequestDTO dto) {
        ModeloResponseDTO criado = service.criar(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.getId()).toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar modelo por ID")
    @ApiResponse(responseCode = "200", description = "Modelo encontrado")
    @ApiResponse(responseCode = "404", description = "Modelo não encontrado")
    public ModeloResponseDTO buscarPorId(@PathVariable Integer id) {
        return service.buscarPorId(id);
    }

    @GetMapping
    @Operation(summary = "Listar todos os modelos")
    public List<ModeloResponseDTO> listar() {
        return service.listar();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar um modelo existente")
    @ApiResponse(responseCode = "200", description = "Modelo atualizado")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "404", description = "Modelo não encontrado")
    public ModeloResponseDTO atualizar(@PathVariable Integer id, @RequestBody @Valid ModeloRequestDTO dto) {
        return service.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remover modelo por ID")
    @ApiResponse(responseCode = "204", description = "Modelo removido")
    @ApiResponse(responseCode = "404", description = "Modelo não encontrado")
    @ApiResponse(responseCode = "409", description = "Modelo em uso por outro cadastro")
    public void excluir(@PathVariable Integer id) {
        service.excluir(id);
    }
}
