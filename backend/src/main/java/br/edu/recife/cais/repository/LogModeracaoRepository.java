package br.edu.recife.cais.repository;

import br.edu.recife.cais.domain.LogModeracao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LogModeracaoRepository extends JpaRepository<LogModeracao, Long> {

    List<LogModeracao> findByIdConteudo(Long idConteudo);

    List<LogModeracao> findByResponsavel(Long responsavel);
}
