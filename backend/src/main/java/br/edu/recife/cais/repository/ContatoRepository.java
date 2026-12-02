package br.edu.recife.cais.repository;

import br.edu.recife.cais.model.Contato;
import br.edu.recife.cais.model.enums.StatusContato;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContatoRepository extends JpaRepository<Contato, Long> {

    List<Contato> findByIdOrigem(Long idOrigem);

    List<Contato> findByIdDestino(Long idDestino);

    List<Contato> findByStatusContato(StatusContato statusContato);
}
