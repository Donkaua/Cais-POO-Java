package br.edu.recife.cais.repository;

import br.edu.recife.cais.domain.Contratacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContratacaoRepository extends JpaRepository<Contratacao, Long> {

    List<Contratacao> findByIdMatch(Long idMatch);
}
