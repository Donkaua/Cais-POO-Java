package br.edu.recife.cais.repository;

import br.edu.recife.cais.model.Demanda;
import br.edu.recife.cais.model.enums.StatusDemanda;
import br.edu.recife.cais.model.enums.TipoDemanda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DemandaRepository extends JpaRepository<Demanda, Long> {

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select d from Demanda d where d.id = :id")
    java.util.Optional<Demanda> bloquearPorId(@org.springframework.data.repository.query.Param("id") Long id);

    List<Demanda> findByStatus(StatusDemanda status);

    List<Demanda> findByIdUsuario(Long idUsuario);

    List<Demanda> findByTipoDemanda(TipoDemanda tipoDemanda);
}
