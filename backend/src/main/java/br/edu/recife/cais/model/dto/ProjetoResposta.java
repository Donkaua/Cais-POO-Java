package br.edu.recife.cais.model.dto;
import br.edu.recife.cais.model.Projeto;
import br.edu.recife.cais.model.enums.StatusPublicacao;
import java.time.LocalDateTime;
import java.util.List;

public record ProjetoResposta(Long id, Long idPerfil, String titulo, String resumoAcademico,
        String resumoMercadologicoIa, String detalhesTecnicos, String areaConhecimento,
        StatusPublicacao statusPublicacao, LocalDateTime dataCadastro, List<String> tagsOds) {
    public static ProjetoResposta de(Projeto p, boolean detalhes) {
        return new ProjetoResposta(p.getId(), p.getIdPerfil(), p.getTitulo(), p.getResumoAcademico(),
            p.getResumoMercadologicoIa(), detalhes ? p.getDetalhesTecnicos() : null,
            p.getAreaConhecimento(), p.getStatusPublicacao(), p.getDataCadastro(), p.getTagsOds());
    }
}
