package br.com.agroalert.repository;

import br.com.agroalert.model.DadoClimatico;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DadoClimaticoRepository extends JpaRepository<DadoClimatico, Long> {
    Page<DadoClimatico> findByPropriedadeId(Long propriedadeId, Pageable pageable);

    @Query("SELECT d FROM DadoClimatico d WHERE d.propriedade.id = :propriedadeId " +
            "AND d.dtColeta BETWEEN :inicio AND :fim ORDER BY d.dtColeta DESC")
    List<DadoClimatico> findByPropriedadeIdAndPeriodo(
            @Param("propriedadeId") Long propriedadeId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);

    Optional<DadoClimatico> findTopByPropriedadeIdOrderByDtColetaDesc(Long propriedadeId);
}