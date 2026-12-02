package br.edu.recife.cais.repository;

import br.edu.recife.cais.model.Match;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MatchRepository extends JpaRepository<Match, Long> {

    List<Match> findByIdDemanda(Long idDemanda);

    List<Match> findByIdProjeto(Long idProjeto);

    List<Match> findByIdPerfil(Long idPerfil);
}
