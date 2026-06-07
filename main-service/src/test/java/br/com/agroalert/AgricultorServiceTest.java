package br.com.agroalert;

import br.com.agroalert.dto.AgricultorDTO;
import br.com.agroalert.exception.ResourceNotFoundException;
import br.com.agroalert.model.Agricultor;
import br.com.agroalert.repository.AgricultorRepository;
import br.com.agroalert.service.AgricultorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do AgricultorService")
class AgricultorServiceTest {

    @Mock
    private AgricultorRepository agricultorRepository;

    @InjectMocks
    private AgricultorService agricultorService;

    private Agricultor agricultor;

    @BeforeEach
    void setUp() {
        agricultor = Agricultor.builder()
                .id(1L)
                .nome("João Silva")
                .email("joao@teste.com")
                .senha("senha_hash")
                .telefone("(11) 99999-9999")
                .dtCadastro(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Deve retornar agricultor ao buscar por ID existente")
    void deveBuscarAgricultorPorId() {
        when(agricultorRepository.findById(1L)).thenReturn(Optional.of(agricultor));

        AgricultorDTO resultado = agricultorService.buscarPorId(1L);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getNome()).isEqualTo("João Silva");
        assertThat(resultado.getEmail()).isEqualTo("joao@teste.com");
        verify(agricultorRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando agricultor não existe")
    void deveLancarExcecaoQuandoAgricultorNaoEncontrado() {
        when(agricultorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> agricultorService.buscarPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");

        verify(agricultorRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Deve listar agricultores paginados")
    void deveListarAgricultores() {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Agricultor> paginaMock = new PageImpl<>(List.of(agricultor));
        when(agricultorRepository.findAll(pageable)).thenReturn(paginaMock);

        Page<AgricultorDTO> resultado = agricultorService.listarTodos(pageable);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getContent()).hasSize(1);
        assertThat(resultado.getContent().get(0).getNome()).isEqualTo("João Silva");
    }

    @Test
    @DisplayName("Deve deletar agricultor ao desativar")
    void deveDesativarAgricultor() {
        when(agricultorRepository.findById(1L)).thenReturn(Optional.of(agricultor));

        agricultorService.desativar(1L);

        verify(agricultorRepository).delete(agricultor);
    }
}