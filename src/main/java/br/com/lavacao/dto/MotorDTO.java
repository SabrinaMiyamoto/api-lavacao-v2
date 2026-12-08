package br.com.lavacao.dto;

import br.com.lavacao.model.ETipoCombustivel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MotorDTO {

    @Schema(example = "116")
    @NotNull(message = "A potência do motor é obrigatória")
    @Positive(message = "A potência do motor deve ser maior que zero")
    @Max(value = 2000, message = "A potência do motor deve ser no máximo 2000 cv")
    private Integer potencia;

    @Schema(example = "FLEX")
    @NotNull(message = "O tipo de combustível é obrigatório (GASOLINA, ETANOL, FLEX, DIESEL, GNV ou OUTRO)")
    private ETipoCombustivel tipoCombustivel;
}
