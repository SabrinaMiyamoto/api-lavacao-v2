package br.com.lavacao.service;

import br.com.lavacao.dto.ModeloRequestDTO;
import br.com.lavacao.dto.ModeloResponseDTO;
import br.com.lavacao.exception.RecursoNaoEncontradoException;
import br.com.lavacao.exception.RegraNegocioException;
import br.com.lavacao.model.Modelo;
import br.com.lavacao.model.Motor;
import br.com.lavacao.repository.ModeloRepository;
import br.com.lavacao.repository.VeiculoRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ModeloService {

    private final ModeloRepository modeloRepository;
    private final VeiculoRepository veiculoRepository;
    private final MarcaService marcaService;
    private final ModelMapper modelMapper;

    @Transactional
    public ModeloResponseDTO criar(ModeloRequestDTO dto) {
        Modelo modelo = new Modelo();
        preencher(modelo, dto);
        return toDTO(modeloRepository.save(modelo));
    }

    @Transactional(readOnly = true)
    public ModeloResponseDTO buscarPorId(Integer id) {
        return toDTO(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public List<ModeloResponseDTO> listar() {
        return modeloRepository.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional
    public ModeloResponseDTO atualizar(Integer id, ModeloRequestDTO dto) {
        Modelo modelo = buscarEntidade(id);
        preencher(modelo, dto);
        return toDTO(modeloRepository.save(modelo));
    }

    @Transactional
    public void excluir(Integer id) {
        Modelo modelo = buscarEntidade(id);
        if (veiculoRepository.existsByModeloId(id)) {
            throw new RegraNegocioException("Não é possível excluir o modelo: existem veículos vinculados a ele");
        }
        modeloRepository.delete(modelo);
    }

    public Modelo buscarEntidade(Integer id) {
        return modeloRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Modelo", id));
    }

    private void preencher(Modelo modelo, ModeloRequestDTO dto) {
        modelMapper.map(dto, modelo);                      // descricao, categoria
        modelo.setMotor(modelMapper.map(dto.getMotor(), Motor.class)); // composição: motor novo
        modelo.setDescricao(modelo.getDescricao().trim());
        modelo.setMarca(marcaService.buscarEntidade(dto.getMarcaId()));
    }

    private ModeloResponseDTO toDTO(Modelo modelo) {
        return modelMapper.map(modelo, ModeloResponseDTO.class);
    }
}
