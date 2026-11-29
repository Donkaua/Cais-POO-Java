package br.edu.recife.cais.repository;

import br.edu.recife.cais.domain.Nda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NdaRepository extends JpaRepository<Nda, Long> {

    Optional<Nda> findByIdContato(Long idContato);
}
