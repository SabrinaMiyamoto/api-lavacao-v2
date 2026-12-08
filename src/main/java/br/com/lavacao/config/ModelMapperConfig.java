package br.com.lavacao.config;

import br.com.lavacao.dto.ClienteRequestDTO;
import br.com.lavacao.dto.ModeloRequestDTO;
import br.com.lavacao.dto.VeiculoRequestDTO;
import br.com.lavacao.model.Cliente;
import br.com.lavacao.model.Modelo;
import br.com.lavacao.model.Veiculo;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration()
                .setMatchingStrategy(MatchingStrategies.STRICT)
                .setSkipNullEnabled(false);

        // Os relacionamentos (marca, modelo, cor, proprietário) são buscados no banco
        // pelos services a partir dos ids; o ModelMapper só copia os campos simples.
        mapper.typeMap(ModeloRequestDTO.class, Modelo.class)
                .addMappings(m -> {
                    m.skip(Modelo::setId);
                    m.skip(Modelo::setMarca);
                });
        mapper.typeMap(VeiculoRequestDTO.class, Veiculo.class)
                .addMappings(m -> {
                    m.skip(Veiculo::setId);
                    m.skip(Veiculo::setModelo);
                    m.skip(Veiculo::setCor);
                    m.skip(Veiculo::setProprietario);
                });
        mapper.typeMap(ClienteRequestDTO.class, Cliente.class)
                .addMappings(m -> {
                    m.skip(Cliente::setId);
                    m.skip(Cliente::setDataCadastro);
                });
        return mapper;
    }
}
