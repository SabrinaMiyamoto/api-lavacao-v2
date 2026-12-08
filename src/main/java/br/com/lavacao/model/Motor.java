package br.com.lavacao.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Motor é uma composição de Modelo (losango preenchido no diagrama):
 * só existe junto com o modelo, por isso é @Embeddable e fica na tabela "modelo".
 */
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Motor {

    @Column(name = "potencia")
    private int potencia;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_combustivel", length = 20)
    private ETipoCombustivel tipoCombustivel;
}
