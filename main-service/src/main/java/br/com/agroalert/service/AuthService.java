package br.com.agroalert.service;

import br.com.agroalert.dto.AuthDTOs.*;
import br.com.agroalert.exception.BusinessException;
import br.com.agroalert.model.Agricultor;
import br.com.agroalert.model.HistoricoAcesso;
import br.com.agroalert.repository.AgricultorRepository;
import br.com.agroalert.repository.HistoricoAcessoRepository;
import br.com.agroalert.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AgricultorRepository agricultorRepository;
    private final HistoricoAcessoRepository historicoRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public TokenResponse register(RegisterRequest request) {
        if (agricultorRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email já cadastrado: " + request.getEmail());
        }

        Agricultor agricultor = Agricultor.builder()
                .nome(request.getNome())
                .email(request.getEmail())
                .senha(passwordEncoder.encode(request.getSenha()))
                .telefone(request.getTelefone())
                .pushToken(request.getPushToken())
                .build();

        agricultorRepository.save(agricultor);
        log.info("Novo agricultor cadastrado: {}", request.getEmail());

        String token = jwtUtil.generateToken(agricultor);
        registrarHistorico(agricultor, "REGISTRO");

        return buildTokenResponse(token, agricultor);
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getSenha()));

        Agricultor agricultor = agricultorRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException("Agricultor não encontrado"));

        String token = jwtUtil.generateToken(agricultor);
        registrarHistorico(agricultor, "LOGIN");
        log.info("Login realizado: {}", request.getEmail());

        return buildTokenResponse(token, agricultor);
    }

    private TokenResponse buildTokenResponse(String token, Agricultor agricultor) {
        return TokenResponse.builder()
                .token(token)
                .tipo("Bearer")
                .expiresIn(jwtUtil.getExpirationTime())
                .nome(agricultor.getNome())
                .email(agricultor.getEmail())
                .firebaseUid(agricultor.getFirebaseUid())
                .build();
    }

    private void registrarHistorico(Agricultor agricultor, String acao) {
        HistoricoAcesso historico = HistoricoAcesso.builder()
                .agricultor(agricultor)
                .dtAcesso(LocalDateTime.now())
                .acao(acao)
                .build();
        historicoRepository.save(historico);
    }
}