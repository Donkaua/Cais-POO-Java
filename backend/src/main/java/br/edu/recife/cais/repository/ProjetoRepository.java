package br.edu.recife.cais.repository;

import br.edu.recife.cais.domain.Projeto;
import br.edu.recife.cais.domain.enums.StatusPublicacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjetoRepository extends JpaRepository<Projeto, Long> {

    List<Projeto> findByIdPerfil(Long idPerfil);

    List<Projeto> findByStatusPublicacao(StatusPublicacao status);

    @Query("SELECT p FROM Projeto p WHERE p.statusPublicacao = 'PUBLICADO' " +
           "AND (LOWER(p.titulo) LIKE LOWER(CONCAT('%', :termo, '%')) " +
           "OR LOWER(p.resumoAcademico) LIKE LOWER(CONCAT('%', :termo, '%')))")
    List<Projeto> buscarPorTermo(@Param("termo") String termo);

    @Query("SELECT p FROM Projeto p WHERE p.statusPublicacao = 'PUBLICADO' " +
           "AND (:area IS NULL OR LOWER(p.areaConhecimento) = LOWER(:area))")
    List<Projeto> buscarPublicadosPorArea(@Param("area") String area);
}
