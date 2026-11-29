package br.edu.recife.cais.repository;

import br.edu.recife.cais.domain.Demanda;
import br.edu.recife.cais.domain.enums.StatusDemanda;
import br.edu.recife.cais.domain.enums.TipoDemanda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DemandaRepository extends JpaRepository<Demanda, Long> {

    List<Demanda> findByStatus(StatusDemanda status);

    List<Demanda> findByIdUsuario(Long idUsuario);

    List<Demanda> findByTipoDemanda(TipoDemanda tipoDemanda);
}
