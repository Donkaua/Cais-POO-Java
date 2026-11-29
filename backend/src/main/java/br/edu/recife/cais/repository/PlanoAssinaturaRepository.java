package br.edu.recife.cais.repository;

import br.edu.recife.cais.domain.PlanoAssinatura;
import br.edu.recife.cais.domain.enums.StatusAssinatura;
import br.edu.recife.cais.domain.enums.TipoPlano;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlanoAssinaturaRepository extends JpaRepository<PlanoAssinatura, Long> {

    List<PlanoAssinatura> findByIdAssinante(Long idAssinante);

    List<PlanoAssinatura> findByTipoPlanoAndStatus(TipoPlano tipoPlano, StatusAssinatura status);
}
