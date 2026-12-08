package br.com.lavacao.repository;

import br.com.lavacao.model.Veiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VeiculoRepository extends JpaRepository<Veiculo, Integer> {

    boolean existsByPlacaIgnoreCase(String placa);

    boolean existsByPlacaIgnoreCaseAndIdNot(String placa, Integer id);

    boolean existsByModeloId(Integer modeloId);

    boolean existsByCorId(Integer corId);

    boolean existsByProprietarioId(Integer clienteId);
}
