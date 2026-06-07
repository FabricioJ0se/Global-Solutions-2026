package br.com.agroalert.repository;

import br.com.agroalert.model.Agricultor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AgricultorRepository extends JpaRepository<Agricultor, Long> {
    Optional<Agricultor> findByEmail(String email);
    Optional<Agricultor> findByFirebaseUid(String firebaseUid);
    boolean existsByEmail(String email);
    boolean existsByFirebaseUid(String firebaseUid);
}