package br.com.lavacao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados de entrada para cadastrar/atualizar uma cor")
public class CorRequestDTO {

    @Schema(example = "Verde")
    @NotBlank(message = "O nome da cor é obrigatório")
    @Size(max = 40, message = "O nome da cor deve ter no máximo 40 caracteres")
    private String nome;
}
