package br.com.lavacao.dto;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClienteResponseDTO {
    private Integer id;
    private String nome;
    private String celular;
    private String email;
    private LocalDate dataCadastro;
}
