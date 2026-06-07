package br.com.agroalert.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import lombok.*;

public class AuthDTOs {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class LoginRequest {
        @NotBlank(message = "Email é obrigatório")
        @Email(message = "Email inválido")
        private String email;

        @NotBlank(message = "Senha é obrigatória")
        @Size(min = 6, message = "Senha deve ter ao menos 6 caracteres")
        private String senha;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RegisterRequest {
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 150)
        private String nome;

        @NotBlank @Email
        private String email;

        @NotBlank @Size(min = 6, max = 100)
        private String senha;

        @Size(max = 20)
        private String telefone;

        /** Token FCM para push notifications (opcional no cadastro) */
        @Size(max = 500)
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
        private String idToken;

        /** Dados extras para primeiro acesso (auto-registro) */
        @Size(max = 150)
        private String nome;

        @Size(max = 20)
        private String telefone;

        @Size(max = 500)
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
