package br.com.agroalert.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "AGR_AGRICULTOR", uniqueConstraints = {
        @UniqueConstraint(columnNames = "email", name = "uk_agr_agricultor_email")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Agricultor implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_agr_agricultor")
    @SequenceGenerator(name = "seq_agr_agricultor", sequenceName = "SEQ_AGR_AGRICULTOR", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @Column(name = "email", nullable = false, length = 150)
    private String email;

    @Column(name = "senha", nullable = false, length = 255)
    private String senha;

    @Column(name = "telefone", length = 20)
    private String telefone;

    @Column(name = "dt_cadastro", nullable = false, updatable = false)
    private LocalDateTime dtCadastro;

    @Column(name = "push_token", length = 512)
    private String pushToken;

    @Column(name = "firebase_uid", length = 128, unique = true)
    private String firebaseUid;

    @OneToMany(mappedBy = "agricultor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Propriedade> propriedades;

    @OneToMany(mappedBy = "agricultor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<HistoricoAcesso> historicos;

    @PrePersist
    public void prePersist() {
        if (this.dtCadastro == null) {
            this.dtCadastro = LocalDateTime.now();
        }
    }

    // --- UserDetails ---

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_AGRICULTOR"));
    }

    @Override
    public String getPassword() {
        return this.senha;
    }

    @Override
    public String getUsername() {
        return this.email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}