package br.edu.recife.cais.repository;

import br.edu.recife.cais.model.Nda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NdaRepository extends JpaRepository<Nda, Long> {

    Optional<Nda> findByIdContato(Long idContato);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select n from Nda n where n.idContato = :id")
    Optional<Nda> bloquearPorContato(@org.springframework.data.repository.query.Param("id") Long id);
}
