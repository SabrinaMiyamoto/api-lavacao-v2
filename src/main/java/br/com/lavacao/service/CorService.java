package br.com.lavacao.service;

import br.com.lavacao.dto.CorRequestDTO;
import br.com.lavacao.dto.CorResponseDTO;
import br.com.lavacao.exception.RecursoNaoEncontradoException;
import br.com.lavacao.exception.RegraNegocioException;
import br.com.lavacao.model.Cor;
import br.com.lavacao.repository.CorRepository;
import br.com.lavacao.repository.VeiculoRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CorService {

    private final CorRepository corRepository;
    private final VeiculoRepository veiculoRepository;
    private final ModelMapper modelMapper;

    @Transactional
    public CorResponseDTO criar(CorRequestDTO dto) {
        if (corRepository.existsByNomeIgnoreCase(dto.getNome().trim())) {
            throw new RegraNegocioException("Já existe uma cor com o nome '" + dto.getNome().trim() + "'");
        }
        Cor cor = modelMapper.map(dto, Cor.class);
        cor.setNome(cor.getNome().trim());
        return toDTO(corRepository.save(cor));
    }

    @Transactional(readOnly = true)
    public CorResponseDTO buscarPorId(Integer id) {
        return toDTO(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public List<CorResponseDTO> listar() {
        return corRepository.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional
    public CorResponseDTO atualizar(Integer id, CorRequestDTO dto) {
        Cor cor = buscarEntidade(id);
        if (corRepository.existsByNomeIgnoreCaseAndIdNot(dto.getNome().trim(), id)) {
            throw new RegraNegocioException("Já existe outra cor com o nome '" + dto.getNome().trim() + "'");
        }
        modelMapper.map(dto, cor);
        cor.setNome(cor.getNome().trim());
        return toDTO(corRepository.save(cor));
    }

    @Transactional
    public void excluir(Integer id) {
        Cor cor = buscarEntidade(id);
        if (veiculoRepository.existsByCorId(id)) {
            throw new RegraNegocioException("Não é possível excluir a cor: existem veículos com essa cor");
        }
        corRepository.delete(cor);
    }

    public Cor buscarEntidade(Integer id) {
        return corRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cor", id));
    }

    private CorResponseDTO toDTO(Cor cor) {
        return modelMapper.map(cor, CorResponseDTO.class);
    }
}
