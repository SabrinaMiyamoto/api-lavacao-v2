package br.com.lavacao.service;

import br.com.lavacao.dto.VeiculoRequestDTO;
import br.com.lavacao.dto.VeiculoResponseDTO;
import br.com.lavacao.exception.RecursoNaoEncontradoException;
import br.com.lavacao.exception.RegraNegocioException;
import br.com.lavacao.model.Veiculo;
import br.com.lavacao.repository.VeiculoRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VeiculoService {

    private final VeiculoRepository veiculoRepository;
    private final ModeloService modeloService;
    private final CorService corService;
    private final ClienteService clienteService;
    private final ModelMapper modelMapper;

    @Transactional
    public VeiculoResponseDTO criar(VeiculoRequestDTO dto) {
        String placa = normalizarPlaca(dto.getPlaca());
        if (veiculoRepository.existsByPlacaIgnoreCase(placa)) {
            throw new RegraNegocioException("Já existe um veículo com a placa " + placa);
        }
        Veiculo veiculo = new Veiculo();
        preencher(veiculo, dto, placa);
        return toDTO(veiculoRepository.save(veiculo));
    }

    @Transactional(readOnly = true)
    public VeiculoResponseDTO buscarPorId(Integer id) {
        return toDTO(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public List<VeiculoResponseDTO> listar() {
        return veiculoRepository.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional
    public VeiculoResponseDTO atualizar(Integer id, VeiculoRequestDTO dto) {
        Veiculo veiculo = buscarEntidade(id);
        String placa = normalizarPlaca(dto.getPlaca());
        if (veiculoRepository.existsByPlacaIgnoreCaseAndIdNot(placa, id)) {
            throw new RegraNegocioException("Já existe outro veículo com a placa " + placa);
        }
        preencher(veiculo, dto, placa);
        return toDTO(veiculoRepository.save(veiculo));
    }

    @Transactional
    public void excluir(Integer id) {
        veiculoRepository.delete(buscarEntidade(id));
    }

    private Veiculo buscarEntidade(Integer id) {
        return veiculoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo", id));
    }

    private void preencher(Veiculo veiculo, VeiculoRequestDTO dto, String placa) {
        modelMapper.map(dto, veiculo); // placa, observacoes
        veiculo.setPlaca(placa);
        veiculo.setModelo(modeloService.buscarEntidade(dto.getModeloId()));
        veiculo.setCor(corService.buscarEntidade(dto.getCorId()));
        veiculo.setProprietario(clienteService.buscarEntidade(dto.getClienteId()));
    }

    /** Guarda a placa sempre em maiúsculas e sem hífen (ABC-1234 -> ABC1234). */
    private String normalizarPlaca(String placa) {
        return placa.trim().replace("-", "").toUpperCase();
    }

    private VeiculoResponseDTO toDTO(Veiculo veiculo) {
        return modelMapper.map(veiculo, VeiculoResponseDTO.class);
    }
}
