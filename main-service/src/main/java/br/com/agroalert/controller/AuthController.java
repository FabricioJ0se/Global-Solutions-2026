package br.com.agroalert.controller;

import br.com.agroalert.dto.ApiResponse;
import br.com.agroalert.dto.AuthDTOs.*;
import br.com.agroalert.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Endpoints de login e registro (JWT e Firebase)")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Autenticar com email e senha", description = "Retorna token JWT válido por 24h")
    public ResponseEntity<ApiResponse<TokenResponse>> login(@Valid @RequestBody LoginRequest request) {
        TokenResponse token = authService.login(request);
        return ResponseEntity.ok(ApiResponse.ok("Login realizado com sucesso", token));
    }

    @PostMapping("/register")
    @Operation(summary = "Cadastrar novo agricultor com email e senha")
    public ResponseEntity<ApiResponse<TokenResponse>> register(@Valid @RequestBody RegisterRequest request) {
        TokenResponse token = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Agricultor cadastrado com sucesso", token));
    }

    @PostMapping("/firebase")
    @Operation(
        summary = "Autenticar ou registrar via Firebase",
        description = """
            Valida o Firebase ID Token obtido pelo cliente (SDK Firebase).
            Se o agricultor ainda não existir, é criado automaticamente (auto-registro).
            Retorna um JWT próprio da aplicação para uso nas demais chamadas.
            
            Header alternativo para chamadas subsequentes:
              Authorization: Firebase <idToken>  → autenticação direta pelo token Firebase
              Authorization: Bearer <jwtToken>   → autenticação pelo JWT da aplicação
            """
    )
    public ResponseEntity<ApiResponse<TokenResponse>> loginFirebase(
            @Valid @RequestBody FirebaseLoginRequest request) {
        TokenResponse token = authService.loginComFirebase(request);
        return ResponseEntity.ok(ApiResponse.ok("Autenticação Firebase realizada com sucesso", token));
    }
}
