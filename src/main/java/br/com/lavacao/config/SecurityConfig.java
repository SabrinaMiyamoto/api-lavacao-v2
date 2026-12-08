package br.com.lavacao.config;

import br.com.lavacao.exception.ErroResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Autenticação HTTP Basic com dois perfis:
 * - ADMIN: pode consultar, criar, alterar e excluir;
 * - USER : só pode consultar (GET).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String[] PUBLICO = {
            "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/h2-console/**"
    };
    private static final String[] API = {
            "/clientes/**", "/marcas/**", "/modelos/**", "/veiculos/**", "/cores/**"
    };

    private final ObjectMapper objectMapper;

    public SecurityConfig(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable) // API stateless, sem cookies de sessão
                .headers(h -> h.frameOptions(f -> f.sameOrigin())) // permite o console do H2
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PUBLICO).permitAll()
                        .requestMatchers(HttpMethod.GET, API).hasAnyRole("USER", "ADMIN")
                        .requestMatchers(API).hasRole("ADMIN")
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults())
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) -> {
                            res.setHeader("WWW-Authenticate", "Basic realm=\"lavacao-api\"");
                            escreverErro(req, res, HttpStatus.UNAUTHORIZED,
                                    "Autenticação necessária. Informe usuário e senha (HTTP Basic)");
                        })
                        .accessDeniedHandler((req, res, ex) -> escreverErro(req, res, HttpStatus.FORBIDDEN,
                                "Acesso negado: seu usuário não tem permissão para esta operação")));
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername("admin").password(encoder.encode("admin123")).roles("ADMIN").build(),
                User.withUsername("usuario").password(encoder.encode("usuario123")).roles("USER").build());
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private void escreverErro(HttpServletRequest req, HttpServletResponse res,
                              HttpStatus status, String mensagem) throws IOException {
        ErroResponse corpo = ErroResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .erro(status.getReasonPhrase())
                .mensagem(mensagem)
                .caminho(req.getRequestURI())
                .build();
        res.setStatus(status.value());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(res.getOutputStream(), corpo);
    }
}
