package br.com.lavacao.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentação Swagger disponível em http://localhost:8080/swagger-ui.html */
@Configuration
public class OpenApiConfig {

    private static final String BASIC_AUTH = "basicAuth";

    @Bean
    public OpenAPI lavacaoOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Lavação de Veículos")
                        .version("1.0.0")
                        .description("""
                                API REST para gestão de clientes, veículos, marcas, modelos e cores.

                                **Autenticação:** HTTP Basic. Clique em *Authorize* e use:
                                - `admin` / `admin123` → acesso total (GET, POST, PUT, DELETE)
                                - `usuario` / `usuario123` → somente consultas (GET)
                                """)
                        .contact(new Contact().name("Lavação API")))
                .components(new Components().addSecuritySchemes(BASIC_AUTH,
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")))
                .addSecurityItem(new SecurityRequirement().addList(BASIC_AUTH));
    }
}
