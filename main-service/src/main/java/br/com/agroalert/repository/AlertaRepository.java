package br.com.agroalert.repository;

import br.com.agroalert.model.Alerta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertaRepository extends JpaRepository<Alerta, Long> {
    Page<Alerta> findByPropriedadeId(Long propriedadeId, Pageable pageable);
    Page<Alerta> findByPropriedadeIdAndLido(Long propriedadeId, Boolean lido, Pageable pageable);
    long countByPropriedadeIdAndLidoFalse(Long propriedadeId);

    @Query("SELECT a FROM Alerta a WHERE a.propriedade.agricultor.id = :agricultorId " +
            "ORDER BY a.dtGeracao DESC")
    Page<Alerta> findByAgricultorId(@Param("agricultorId") Long agricultorId, Pageable pageable);

    @Modifying
    @Query("UPDATE Alerta a SET a.lido = true WHERE a.propriedade.id = :propriedadeId AND a.lido = false")
    int marcarTodosComoLido(@Param("propriedadeId") Long propriedadeId);

    @Query("SELECT a FROM Alerta a WHERE a.propriedade.id = :propriedadeId " +
            "AND a.nivelRisco = :nivelRisco ORDER BY a.dtGeracao DESC")
    List<Alerta> findByPropriedadeIdAndNivelRisco(
            @Param("propriedadeId") Long propriedadeId,
            @Param("nivelRisco") Alerta.NivelRisco nivelRisco);
}
