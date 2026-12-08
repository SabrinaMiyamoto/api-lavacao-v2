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
@Schema(description = "Dados de entrada para cadastrar/atualizar uma marca")
public class MarcaRequestDTO {

    @Schema(example = "Toyota")
    @NotBlank(message = "O nome da marca é obrigatório")
    @Size(max = 60, message = "O nome da marca deve ter no máximo 60 caracteres")
    private String nome;
}
