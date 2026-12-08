package br.com.lavacao.controller;

import br.com.lavacao.dto.MarcaRequestDTO;
import br.com.lavacao.dto.MarcaResponseDTO;
import br.com.lavacao.service.MarcaService;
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
@RequestMapping("/marcas")
@RequiredArgsConstructor
@Tag(name = "Marcas", description = "CRUD de marcas")
public class MarcaController {

    private final MarcaService service;

    @PostMapping
    @Operation(summary = "Criar uma marca")
    @ApiResponse(responseCode = "201", description = "Marca criada")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "409", description = "Violação de regra de negócio")
    public ResponseEntity<MarcaResponseDTO> criar(@RequestBody @Valid MarcaRequestDTO dto) {
        MarcaResponseDTO criado = service.criar(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.getId()).toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar marca por ID")
    @ApiResponse(responseCode = "200", description = "Marca encontrada")
    @ApiResponse(responseCode = "404", description = "Marca não encontrada")
    public MarcaResponseDTO buscarPorId(@PathVariable Integer id) {
        return service.buscarPorId(id);
    }

    @GetMapping
    @Operation(summary = "Listar todas as marcas")
    public List<MarcaResponseDTO> listar() {
        return service.listar();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar uma marca existente")
    @ApiResponse(responseCode = "200", description = "Marca atualizada")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "404", description = "Marca não encontrada")
    public MarcaResponseDTO atualizar(@PathVariable Integer id, @RequestBody @Valid MarcaRequestDTO dto) {
        return service.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remover marca por ID")
    @ApiResponse(responseCode = "204", description = "Marca removida")
    @ApiResponse(responseCode = "404", description = "Marca não encontrada")
    @ApiResponse(responseCode = "409", description = "Marca em uso por outro cadastro")
    public void excluir(@PathVariable Integer id) {
        service.excluir(id);
    }
}
