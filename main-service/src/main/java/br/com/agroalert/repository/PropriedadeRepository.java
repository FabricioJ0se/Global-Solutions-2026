package br.com.agroalert.repository;

import br.com.agroalert.model.Propriedade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropriedadeRepository extends JpaRepository<Propriedade, Long> {
    Page<Propriedade> findByAgricultorId(Long agricultorId, Pageable pageable);
    List<Propriedade> findByAgricultorId(Long agricultorId);

    @Query("SELECT p FROM Propriedade p WHERE p.agricultor.id = :agricultorId " +
            "AND LOWER(p.cultura) LIKE LOWER(CONCAT('%', :cultura, '%'))")
    Page<Propriedade> findByAgricultorIdAndCulturaContaining(
            @Param("agricultorId") Long agricultorId,
            @Param("cultura") String cultura,
            Pageable pageable);
}