package br.com.agroalert.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

public class AuthDTOs {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class LoginRequest {
        @NotBlank(message = "Email é obrigatório")
        @Email(message = "Email inválido")
        @Schema(example = "maria@fazenda.com.br")
        private String email;

        @NotBlank(message = "Senha é obrigatória")
        @Size(min = 6, message = "Senha deve ter ao menos 6 caracteres")
        @Schema(example = "senha123")
        private String senha;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RegisterRequest {
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 150)
        @Schema(example = "Maria Campos")
        private String nome;

        @NotBlank @Email
        @Schema(example = "maria@fazenda.com.br")
        private String email;

        @NotBlank @Size(min = 6, max = 100)
        @Schema(example = "senha123")
        private String senha;

        @Size(max = 20)
        @Schema(example = "11999990001")
        private String telefone;

        /** Token FCM para push notifications (opcional no cadastro) */
        @Size(max = 500)
        @Schema(description = "Token FCM para push (opcional)")
        private String pushToken;
    }

    /**
     * Registro/login via Firebase (o cliente já autenticou com Firebase SDK).
     * Envia o idToken do Firebase; o backend valida, cria/atualiza o agricultor
     * e devolve um JWT próprio para as demais chamadas.
     */
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class FirebaseLoginRequest {
        @NotBlank(message = "Firebase ID Token é obrigatório")
        @Schema(example = "<ID_TOKEN_GERADO_PELO_FIREBASE_SDK>")
        private String idToken;

        /** Dados extras para primeiro acesso (auto-registro) */
        @Size(max = 150)
        @Schema(example = "Maria Campos")
        private String nome;

        @Size(max = 20)
        @Schema(example = "11999990001")
        private String telefone;

        @Size(max = 500)
        @Schema(description = "Token FCM para push (opcional)")
        private String pushToken;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class TokenResponse {
        private String token;
        private String tipo;
        private Long expiresIn;
        private String nome;
        private String email;
        private String firebaseUid;
    }
}