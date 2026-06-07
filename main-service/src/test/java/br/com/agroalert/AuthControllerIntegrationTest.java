package br.com.agroalert;

import br.com.agroalert.controller.AuthController;
import br.com.agroalert.dto.AuthDTOs.LoginRequest;
import br.com.agroalert.dto.AuthDTOs.RegisterRequest;
import br.com.agroalert.dto.AuthDTOs.TokenResponse;
import br.com.agroalert.exception.BusinessException;
import br.com.agroalert.exception.GlobalExceptionHandler;
import br.com.agroalert.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@ContextConfiguration(classes = {
        AuthController.class,
        GlobalExceptionHandler.class,
        AuthControllerIntegrationTest.TestSecurityConfig.class
})
@DisplayName("Testes de integração - Auth")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @Configuration
    static class TestSecurityConfig {
        @Bean
        public SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception {
            http
                    .csrf(AbstractHttpConfigurer::disable)
                    .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
            return http.build();
        }
    }

    private TokenResponse tokenResponseMock() {
        return TokenResponse.builder()
                .token("jwt-token-mock")
                .tipo("Bearer")
                .expiresIn(86400000L)
                .nome("Maria Teste")
                .email("maria.integracao@teste.com")
                .build();
    }

    @Test
    @DisplayName("POST /auth/register - deve cadastrar agricultor e retornar token")
    void deveRegistrarAgricultor() throws Exception {
        when(authService.register(any())).thenReturn(tokenResponseMock());

        RegisterRequest request = RegisterRequest.builder()
                .nome("Maria Teste")
                .email("maria.integracao@teste.com")
                .senha("senha123")
                .telefone("(11) 88888-8888")
                .build();

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sucesso").value(true))
                .andExpect(jsonPath("$.dados.token").value("jwt-token-mock"))
                .andExpect(jsonPath("$.dados.tipo").value("Bearer"))
                .andExpect(jsonPath("$.dados.nome").value("Maria Teste"));
    }

    @Test
    @DisplayName("POST /auth/register - deve validar campos obrigatórios")
    void deveValidarCamposObrigatorios() throws Exception {
        RegisterRequest requestInvalido = new RegisterRequest();

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestInvalido)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /auth/login - deve retornar token com credenciais válidas")
    void deveLogarComCredenciaisValidas() throws Exception {
        when(authService.login(any())).thenReturn(tokenResponseMock());

        LoginRequest request = new LoginRequest("maria.integracao@teste.com", "senha123");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sucesso").value(true))
                .andExpect(jsonPath("$.dados.token").value("jwt-token-mock"));
    }

    @Test
    @DisplayName("POST /auth/login - deve retornar erro com credenciais inválidas")
    void deveRejeitarCredenciaisInvalidas() throws Exception {
        // Simula exceção de autenticação que o Spring Security lança (não BusinessException)
        when(authService.login(any()))
                .thenThrow(new org.springframework.security.authentication.BadCredentialsException("Credenciais inválidas"));

        LoginRequest request = new LoginRequest("naoexiste@email.com", "senhaerrada");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}