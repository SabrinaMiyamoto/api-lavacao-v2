package br.com.lavacao.dto;

import br.com.lavacao.model.ECategoria;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ModeloResponseDTO {
    private Integer id;
    private String descricao;
    private ECategoria categoria;
    private MotorDTO motor;
    private MarcaResponseDTO marca;
}
