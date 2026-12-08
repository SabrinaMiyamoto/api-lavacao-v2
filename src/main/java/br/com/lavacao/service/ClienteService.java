package br.com.lavacao.service;

import br.com.lavacao.dto.ClienteRequestDTO;
import br.com.lavacao.dto.ClienteResponseDTO;
import br.com.lavacao.exception.RecursoNaoEncontradoException;
import br.com.lavacao.exception.RegraNegocioException;
import br.com.lavacao.model.Cliente;
import br.com.lavacao.repository.ClienteRepository;
import br.com.lavacao.repository.VeiculoRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final VeiculoRepository veiculoRepository;
    private final ModelMapper modelMapper;

    @Transactional
    public ClienteResponseDTO criar(ClienteRequestDTO dto) {
        if (clienteRepository.existsByEmailIgnoreCase(dto.getEmail())) {
            throw new RegraNegocioException("Já existe um cliente com o e-mail '" + dto.getEmail() + "'");
        }
        Cliente cliente = modelMapper.map(dto, Cliente.class);
        cliente.setDataCadastro(LocalDate.now()); // definida pelo sistema
        return toDTO(clienteRepository.save(cliente));
    }

    @Transactional(readOnly = true)
    public ClienteResponseDTO buscarPorId(Integer id) {
        return toDTO(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> listar() {
        return clienteRepository.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional
    public ClienteResponseDTO atualizar(Integer id, ClienteRequestDTO dto) {
        Cliente cliente = buscarEntidade(id);
        if (clienteRepository.existsByEmailIgnoreCaseAndIdNot(dto.getEmail(), id)) {
            throw new RegraNegocioException("Já existe outro cliente com o e-mail '" + dto.getEmail() + "'");
        }
        modelMapper.map(dto, cliente); // dataCadastro é preservada
        return toDTO(clienteRepository.save(cliente));
    }

    @Transactional
    public void excluir(Integer id) {
        Cliente cliente = buscarEntidade(id);
        if (veiculoRepository.existsByProprietarioId(id)) {
            throw new RegraNegocioException("Não é possível excluir o cliente: ele é proprietário de veículos cadastrados");
        }
        clienteRepository.delete(cliente);
    }

    public Cliente buscarEntidade(Integer id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", id));
    }

    private ClienteResponseDTO toDTO(Cliente cliente) {
        return modelMapper.map(cliente, ClienteResponseDTO.class);
    }
}
