package br.com.agroalert.service;

import br.com.agroalert.dto.AgricultorDTO;
import br.com.agroalert.exception.ResourceNotFoundException;
import br.com.agroalert.model.Agricultor;
import br.com.agroalert.repository.AgricultorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AgricultorService implements UserDetailsService {

    private final AgricultorRepository agricultorRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return agricultorRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Agricultor não encontrado: " + email));
    }

    @Transactional(readOnly = true)
    public Page<AgricultorDTO> listarTodos(Pageable pageable) {
        return agricultorRepository.findAll(pageable)
                .map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public AgricultorDTO buscarPorId(Long id) {
        Agricultor agricultor = agricultorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agricultor", id));
        return toDTO(agricultor);
    }

    @Transactional
    public AgricultorDTO atualizar(Long id, AgricultorDTO dto) {
        Agricultor agricultor = agricultorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agricultor", id));
        agricultor.setNome(dto.getNome());
        agricultor.setTelefone(dto.getTelefone());
        return toDTO(agricultorRepository.save(agricultor));
    }

    @Transactional
    public void desativar(Long id) {
        // Coluna ativo não existe no banco — apenas remove o registro
        Agricultor agricultor = agricultorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agricultor", id));
        agricultorRepository.delete(agricultor);
    }

    public AgricultorDTO toDTO(Agricultor agricultor) {
        return AgricultorDTO.builder()
                .id(agricultor.getId())
                .nome(agricultor.getNome())
                .email(agricultor.getEmail())
                .telefone(agricultor.getTelefone())
                .dtCadastro(agricultor.getDtCadastro())
                .totalPropriedades(
                        agricultor.getPropriedades() != null ? agricultor.getPropriedades().size() : 0)
                .build();
    }
}