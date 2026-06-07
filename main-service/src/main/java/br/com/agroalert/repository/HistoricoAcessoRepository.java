package br.com.agroalert.repository;

import br.com.agroalert.model.HistoricoAcesso;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface HistoricoAcessoRepository extends JpaRepository<HistoricoAcesso, Long> {
    Page<HistoricoAcesso> findByAgricultorId(Long agricultorId, Pageable pageable);

    @Query("SELECT h FROM HistoricoAcesso h WHERE h.agricultor.id = :agricultorId " +
            "AND h.dtAcesso BETWEEN :inicio AND :fim ORDER BY h.dtAcesso DESC")
    List<HistoricoAcesso> findByAgricultorIdAndPeriodo(
            @Param("agricultorId") Long agricultorId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);
}