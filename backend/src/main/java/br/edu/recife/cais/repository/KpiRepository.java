package br.edu.recife.cais.repository;

import br.edu.recife.cais.domain.Kpi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface KpiRepository extends JpaRepository<Kpi, Long> {

    List<Kpi> findByPeriodo(LocalDate periodo);

    List<Kpi> findByPeriodoBetween(LocalDate inicio, LocalDate fim);

    List<Kpi> findBySegmento(String segmento);
}
