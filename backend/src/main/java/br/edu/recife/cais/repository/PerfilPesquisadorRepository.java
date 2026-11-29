package br.edu.recife.cais.repository;

import br.edu.recife.cais.domain.PerfilPesquisador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PerfilPesquisadorRepository extends JpaRepository<PerfilPesquisador, Long> {

    Optional<PerfilPesquisador> findByIdUsuario(Long idUsuario);

    List<PerfilPesquisador> findByInstituicaoContainingIgnoreCase(String instituicao);

    List<PerfilPesquisador> findByAreaConhecimentoIgnoreCase(String areaConhecimento);
}
