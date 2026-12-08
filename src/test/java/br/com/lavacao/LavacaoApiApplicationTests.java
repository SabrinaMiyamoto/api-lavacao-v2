package br.com.lavacao;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LavacaoApiApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void listarVeiculosComUsuario() throws Exception {
        mvc.perform(get("/veiculos").with(httpBasic("usuario", "usuario123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].placa").value("ABC1D23"));
    }

    @Test
    void semAutenticacaoRetorna401() throws Exception {
        mvc.perform(get("/clientes")).andExpect(status().isUnauthorized());
    }

    @Test
    void usuarioComumNaoPodeCriar() throws Exception {
        mvc.perform(post("/marcas").with(httpBasic("usuario", "usuario123"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"Ford\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void validacaoDeCliente() throws Exception {
        mvc.perform(post("/clientes").with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"\",\"email\":\"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos").isArray());
    }

    @Test
    void consultaInexistenteRetorna404() throws Exception {
        mvc.perform(get("/modelos/999").with(httpBasic("admin", "admin123")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Modelo com id 999 não encontrado(a)"));
    }
}
