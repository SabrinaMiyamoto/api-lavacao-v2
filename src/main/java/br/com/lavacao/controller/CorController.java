package br.com.lavacao.controller;

import br.com.lavacao.dto.CorRequestDTO;
import br.com.lavacao.dto.CorResponseDTO;
import br.com.lavacao.service.CorService;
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
@RequestMapping("/cores")
@RequiredArgsConstructor
@Tag(name = "Cores", description = "CRUD de cores")
public class CorController {

    private final CorService service;

    @PostMapping
    @Operation(summary = "Criar uma cor")
    @ApiResponse(responseCode = "201", description = "Cor criada")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "409", description = "Violação de regra de negócio")
    public ResponseEntity<CorResponseDTO> criar(@RequestBody @Valid CorRequestDTO dto) {
        CorResponseDTO criado = service.criar(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.getId()).toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar cor por ID")
    @ApiResponse(responseCode = "200", description = "Cor encontrada")
    @ApiResponse(responseCode = "404", description = "Cor não encontrada")
    public CorResponseDTO buscarPorId(@PathVariable Integer id) {
        return service.buscarPorId(id);
    }

    @GetMapping
    @Operation(summary = "Listar todas as cores")
    public List<CorResponseDTO> listar() {
        return service.listar();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar uma cor existente")
    @ApiResponse(responseCode = "200", description = "Cor atualizada")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "404", description = "Cor não encontrada")
    public CorResponseDTO atualizar(@PathVariable Integer id, @RequestBody @Valid CorRequestDTO dto) {
        return service.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remover cor por ID")
    @ApiResponse(responseCode = "204", description = "Cor removida")
    @ApiResponse(responseCode = "404", description = "Cor não encontrada")
    @ApiResponse(responseCode = "409", description = "Cor em uso por outro cadastro")
    public void excluir(@PathVariable Integer id) {
        service.excluir(id);
    }
}
