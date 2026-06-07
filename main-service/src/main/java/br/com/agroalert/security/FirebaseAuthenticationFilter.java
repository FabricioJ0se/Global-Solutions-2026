package br.com.agroalert.security;

import br.com.agroalert.model.Agricultor;
import br.com.agroalert.repository.AgricultorRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro que valida tokens Firebase (idToken) enviados no header Authorization.
 * Fluxo: cliente autentica via Firebase SDK → obtém idToken → envia no header
 * "Authorization: Firebase <idToken>" → este filtro valida e autentica na sessão Spring.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class FirebaseAuthenticationFilter extends OncePerRequestFilter {

    private final AgricultorRepository agricultorRepository;

    private static final String FIREBASE_PREFIX = "Firebase ";

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith(FIREBASE_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String idToken = authHeader.substring(FIREBASE_PREFIX.length());

        try {
            FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(idToken);
            String firebaseUid = decodedToken.getUid();
            String email = decodedToken.getEmail();

            if (SecurityContextHolder.getContext().getAuthentication() == null) {
                Agricultor agricultor = agricultorRepository
                        .findByFirebaseUid(firebaseUid)
                        .or(() -> agricultorRepository.findByEmail(email))
                        .orElse(null);

                if (agricultor != null && agricultor.isEnabled()) {
                    // Sincroniza o firebaseUid caso ainda não esteja gravado
                    if (agricultor.getFirebaseUid() == null) {
                        agricultor.setFirebaseUid(firebaseUid);
                        agricultorRepository.save(agricultor);
                    }

                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    agricultor,
                                    null,
                                    agricultor.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    log.debug("Firebase auth OK para uid={}", firebaseUid);
                } else {
                    log.warn("Token Firebase válido mas agricultor não encontrado: uid={}, email={}", firebaseUid, email);
                }
            }
        } catch (FirebaseAuthException e) {
            log.warn("Token Firebase inválido ou expirado: {}", e.getMessage());
        }

        filterChain.doFilter(request, response);
    }
}
