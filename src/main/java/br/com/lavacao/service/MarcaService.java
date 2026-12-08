package br.com.lavacao.service;

import br.com.lavacao.dto.MarcaRequestDTO;
import br.com.lavacao.dto.MarcaResponseDTO;
import br.com.lavacao.exception.RecursoNaoEncontradoException;
import br.com.lavacao.exception.RegraNegocioException;
import br.com.lavacao.model.Marca;
import br.com.lavacao.repository.MarcaRepository;
import br.com.lavacao.repository.ModeloRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MarcaService {

    private final MarcaRepository marcaRepository;
    private final ModeloRepository modeloRepository;
    private final ModelMapper modelMapper;

    @Transactional
    public MarcaResponseDTO criar(MarcaRequestDTO dto) {
        if (marcaRepository.existsByNomeIgnoreCase(dto.getNome().trim())) {
            throw new RegraNegocioException("Já existe uma marca com o nome '" + dto.getNome().trim() + "'");
        }
        Marca marca = modelMapper.map(dto, Marca.class);
        marca.setNome(marca.getNome().trim());
        return toDTO(marcaRepository.save(marca));
    }

    @Transactional(readOnly = true)
    public MarcaResponseDTO buscarPorId(Integer id) {
        return toDTO(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public List<MarcaResponseDTO> listar() {
        return marcaRepository.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional
    public MarcaResponseDTO atualizar(Integer id, MarcaRequestDTO dto) {
        Marca marca = buscarEntidade(id);
        if (marcaRepository.existsByNomeIgnoreCaseAndIdNot(dto.getNome().trim(), id)) {
            throw new RegraNegocioException("Já existe outra marca com o nome '" + dto.getNome().trim() + "'");
        }
        modelMapper.map(dto, marca);
        marca.setNome(marca.getNome().trim());
        return toDTO(marcaRepository.save(marca));
    }

    @Transactional
    public void excluir(Integer id) {
        Marca marca = buscarEntidade(id);
        if (modeloRepository.existsByMarcaId(id)) {
            throw new RegraNegocioException("Não é possível excluir a marca: existem modelos vinculados a ela");
        }
        marcaRepository.delete(marca);
    }

    /** Usado também pelo ModeloService. */
    public Marca buscarEntidade(Integer id) {
        return marcaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Marca", id));
    }

    private MarcaResponseDTO toDTO(Marca marca) {
        return modelMapper.map(marca, MarcaResponseDTO.class);
    }
}
