package br.com.lavacao.dto;

import br.com.lavacao.model.ECategoria;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados de entrada para cadastrar/atualizar um modelo")
public class ModeloRequestDTO {

    @Schema(example = "Corolla 2.0")
    @NotBlank(message = "A descrição do modelo é obrigatória")
    @Size(max = 80, message = "A descrição do modelo deve ter no máximo 80 caracteres")
    private String descricao;

    @Schema(example = "MEDIO")
    @NotNull(message = "A categoria é obrigatória (PEQUENO, MEDIO, GRANDE, MOTO ou PADRAO)")
    private ECategoria categoria;

    @Valid
    @NotNull(message = "Os dados do motor são obrigatórios")
    private MotorDTO motor;

    @Schema(example = "1")
    @NotNull(message = "O id da marca é obrigatório")
    private Integer marcaId;
}
