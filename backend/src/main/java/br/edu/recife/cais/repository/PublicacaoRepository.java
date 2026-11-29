package br.edu.recife.cais.repository;

import br.edu.recife.cais.model.Publicacao;
import br.edu.recife.cais.model.enums.StatusModeracao;
import br.edu.recife.cais.model.enums.TipoConteudo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PublicacaoRepository extends JpaRepository<Publicacao, Long> {

    List<Publicacao> findByTipoConteudo(TipoConteudo tipoConteudo);

    List<Publicacao> findByStatusModeracao(StatusModeracao statusModeracao);

    List<Publicacao> findByIdUsuario(Long idUsuario);
}
