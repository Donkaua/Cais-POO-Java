package br.edu.recife.cais.model.dto;
import br.edu.recife.cais.model.PerfilPesquisador;
import br.edu.recife.cais.model.enums.Visibilidade;
import br.edu.recife.cais.model.enums.TipoConta;
import br.edu.recife.cais.security.AuthContext;
import java.util.List;

public record PerfilResposta(Long id, Long idUsuario, String instituicao, String areaConhecimento,
                            String linkLattes, String resumoPublico, String resumoSugeridoIa,
                            boolean resumoAprovado, Visibilidade visibilidadeResumo,
                            Visibilidade visibilidadeContato, Visibilidade visibilidadeProducao,
                            List<String> tagsOds) {
    public static boolean permite(Visibilidade v, AuthContext.UsuarioAtual visitante, Long dono) {
        if (visitante != null && dono.equals(visitante.id())) return true;
        return v == Visibilidade.PUBLICO || (v == Visibilidade.RECRUTADOR && visitante != null
                && (visitante.tipoConta() == TipoConta.EMPRESA || visitante.tipoConta() == TipoConta.GOVERNO
                    || visitante.tipoConta() == TipoConta.INSTITUICAO));
    }
    public static PerfilResposta de(PerfilPesquisador p, AuthContext.UsuarioAtual visitante) {
        boolean dono = visitante != null && p.getIdUsuario().equals(visitante.id());
        return new PerfilResposta(p.getId(), p.getIdUsuario(), p.getInstituicao(), p.getAreaConhecimento(),
            permite(p.getVisibilidadeContato(), visitante, p.getIdUsuario()) ? p.getLinkLattes() : null,
            (dono || p.isResumoAprovado()) && permite(p.getVisibilidadeResumo(), visitante, p.getIdUsuario()) ? p.getResumoPublico() : null,
            dono ? p.getResumoSugeridoIa() : null, p.isResumoAprovado(), p.getVisibilidadeResumo(),
            p.getVisibilidadeContato(), p.getVisibilidadeProducao(),
            permite(p.getVisibilidadeProducao(), visitante, p.getIdUsuario()) ? p.getTagsOds() : List.of());
    }
}
