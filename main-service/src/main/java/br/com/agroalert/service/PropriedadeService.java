package br.com.agroalert.service;

import br.com.agroalert.dto.PropriedadeDTO;
import br.com.agroalert.exception.ResourceNotFoundException;
import br.com.agroalert.exception.UnauthorizedException;
import br.com.agroalert.model.Agricultor;
import br.com.agroalert.model.Propriedade;
import br.com.agroalert.repository.AgricultorRepository;
import br.com.agroalert.repository.AlertaRepository;
import br.com.agroalert.repository.PropriedadeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PropriedadeService {

    private final PropriedadeRepository propriedadeRepository;
    private final AgricultorRepository agricultorRepository;
    private final AlertaRepository alertaRepository;

    public Page<PropriedadeDTO> listarPorAgricultor(Long agricultorId, Pageable pageable) {
        return propriedadeRepository.findByAgricultorId(agricultorId, pageable)
                .map(this::toDTO);
    }

    public PropriedadeDTO buscarPorId(Long id) {
        return toDTO(buscarEntidade(id));
    }

    @Transactional
    public PropriedadeDTO criar(Long agricultorId, PropriedadeDTO dto) {
        Agricultor agricultor = agricultorRepository.findById(agricultorId)
                .orElseThrow(() -> new ResourceNotFoundException("Agricultor", agricultorId));

        Propriedade propriedade = Propriedade.builder()
                .nome(dto.getNome())
                .lat(dto.getLat())
                .lon(dto.getLon())
                .areaHa(dto.getAreaHa())
                .cultura(dto.getCultura())
                .agricultor(agricultor)
                .build();

        return toDTO(propriedadeRepository.save(propriedade));
    }

    @Transactional
    public PropriedadeDTO atualizar(Long id, PropriedadeDTO dto, Long agricultorId) {
        Propriedade propriedade = buscarEntidade(id);
        validarProprietario(propriedade, agricultorId);

        propriedade.setNome(dto.getNome());
        propriedade.setLat(dto.getLat());
        propriedade.setLon(dto.getLon());
        propriedade.setAreaHa(dto.getAreaHa());
        propriedade.setCultura(dto.getCultura());

        return toDTO(propriedadeRepository.save(propriedade));
    }

    @Transactional
    public void excluir(Long id, Long agricultorId) {
        Propriedade propriedade = buscarEntidade(id);
        validarProprietario(propriedade, agricultorId);
        propriedadeRepository.delete(propriedade);
    }

    private Propriedade buscarEntidade(Long id) {
        return propriedadeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Propriedade", id));
    }

    private void validarProprietario(Propriedade propriedade, Long agricultorId) {
        if (!propriedade.getAgricultor().getId().equals(agricultorId)) {
            throw new UnauthorizedException("Você não tem permissão para modificar esta propriedade");
        }
    }

    public PropriedadeDTO toDTO(Propriedade p) {
        long alertasNaoLidos = alertaRepository.countByPropriedadeIdAndLidoFalse(p.getId());
        return PropriedadeDTO.builder()
                .id(p.getId())
                .nome(p.getNome())
                .lat(p.getLat())
                .lon(p.getLon())
                .areaHa(p.getAreaHa())
                .cultura(p.getCultura())
                .agricultorId(p.getAgricultor().getId())
                .agricultorNome(p.getAgricultor().getNome())
                .alertasNaoLidos((int) alertasNaoLidos)
                .build();
    }
}
