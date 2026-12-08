package br.com.lavacao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados de entrada para cadastrar/atualizar um veículo")
public class VeiculoRequestDTO {

    @Schema(example = "QRS4T56")
    @NotBlank(message = "A placa é obrigatória")
    @Pattern(regexp = "^[A-Za-z]{3}-?\\d[A-Za-z0-9]\\d{2}$",
            message = "Placa inválida. Use o padrão antigo (ABC-1234) ou Mercosul (ABC1D23)")
    private String placa;

    @Schema(example = "Cliente pediu enceramento")
    @Size(max = 255, message = "As observações devem ter no máximo 255 caracteres")
    private String observacoes;

    @Schema(example = "1")
    @NotNull(message = "O id do modelo é obrigatório")
    private Integer modeloId;

    @Schema(example = "2")
    @NotNull(message = "O id da cor é obrigatório")
    private Integer corId;

    @Schema(example = "1")
    @NotNull(message = "O id do cliente (proprietário) é obrigatório")
    private Integer clienteId;
}
