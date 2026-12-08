package br.com.lavacao.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VeiculoResponseDTO {
    private Integer id;
    private String placa;
    private String observacoes;
    private ModeloResponseDTO modelo;
    private CorResponseDTO cor;
    private ClienteResponseDTO proprietario;
}
