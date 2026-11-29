package br.edu.recife.cais.repository;

import br.edu.recife.cais.model.Impulsionamento;
import br.edu.recife.cais.model.enums.StatusImpulsionamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ImpulsionamentoRepository extends JpaRepository<Impulsionamento, Long> {

    List<Impulsionamento> findByIdPublicacao(Long idPublicacao);

    List<Impulsionamento> findByStatus(StatusImpulsionamento status);
}
