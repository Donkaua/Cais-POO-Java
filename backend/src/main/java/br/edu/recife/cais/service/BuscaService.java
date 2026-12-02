package br.edu.recife.cais.service;

import br.edu.recife.cais.model.*;
import br.edu.recife.cais.model.enums.*;
import br.edu.recife.cais.repository.*;
import br.edu.recife.cais.security.AuthContext;
import br.edu.recife.cais.model.dto.PerfilResposta;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class BuscaService {
    private final ProjetoRepository projetoRepository;
    private final DemandaRepository demandaRepository;
    private final PerfilPesquisadorRepository perfilRepository;
    private final PublicacaoRepository publicacaoRepository;
    private final UsuarioRepository usuarioRepository;
    private final AuthContext authContext;

    public BuscaService(ProjetoRepository projetoRepository, DemandaRepository demandaRepository,
            PerfilPesquisadorRepository perfilRepository, PublicacaoRepository publicacaoRepository,
            UsuarioRepository usuarioRepository, AuthContext authContext) {
        this.projetoRepository = projetoRepository;
        this.demandaRepository = demandaRepository;
        this.perfilRepository = perfilRepository;
        this.publicacaoRepository = publicacaoRepository;
        this.usuarioRepository = usuarioRepository;
        this.authContext = authContext;
    }

    public record ResultadoBusca(List<Projeto> projetos, List<Demanda> demandas,
            List<PerfilResposta> perfis, List<Publicacao> publicacoes) {}

    public ResultadoBusca buscar(String termo, String ods, String area, String instituicao, String tipoConteudo) {
        String tipo = normalizar(tipoConteudo).toUpperCase(Locale.ROOT);
        if (!tipo.isEmpty() && !List.of("PROJETO", "PESQUISA", "PERFIL", "DEMANDA", "EDITAL", "VAGA", "BOLSA", "PUBLICACAO").contains(tipo))
            throw new IllegalArgumentException("Tipo de conteudo invalido.");
        String tag = normalizar(ods).isEmpty() ? null : Ods.normalizar(ods);
        var visitante = authContext.opcional();
        Map<Long, PerfilPesquisador> porId = perfilRepository.findAll().stream()
                .collect(Collectors.toMap(PerfilPesquisador::getId, Function.identity()));
        List<Projeto> projetos = aceita(tipo, "PROJETO", "PESQUISA") ? projetoRepository
                .findByStatusPublicacao(StatusPublicacao.PUBLICADO).stream().filter(p -> {
                    PerfilPesquisador pf = porId.get(p.getIdPerfil());
                    return pf != null && PerfilResposta.permite(pf.getVisibilidadeProducao(), visitante, pf.getIdUsuario())
                        && contem(pf.getInstituicao(), instituicao) && igual(p.getAreaConhecimento(), area)
                        && (tag == null || p.getTagsOdsSet().contains(tag))
                        && (contem(p.getTitulo(), termo) || contem(p.getResumoAcademico(), termo));
                }).toList() : List.of();
        List<Demanda> demandas = aceita(tipo, "DEMANDA", "EDITAL", "VAGA", "BOLSA") && normalizar(instituicao).isEmpty()
                ? demandaRepository.findByStatus(StatusDemanda.ATIVA).stream()
                    .filter(d -> (tipo.isEmpty() || tipo.equals("DEMANDA") || d.getTipoDemanda().name().equals(tipo))
                        && igual(d.getAreaConhecimento(), area) && (tag == null || d.getTagsOdsSet().contains(tag))
                        && (contem(d.getTitulo(), termo) || contem(d.getDescricao(), termo))).toList() : List.of();
        List<PerfilResposta> perfis = aceita(tipo, "PERFIL") ? porId.values().stream()
                .filter(p -> PerfilResposta.permite(p.getVisibilidadeProducao(), visitante, p.getIdUsuario()))
                .filter(p -> contem(p.getInstituicao(), instituicao) && igual(p.getAreaConhecimento(), area)
                        && (tag == null || p.getTagsOdsSet().contains(tag)))
                .map(p -> PerfilResposta.de(p, visitante))
                .filter(p -> contem(p.instituicao(), termo) || contem(p.areaConhecimento(), termo)
                        || contem(p.resumoPublico(), termo) || usuarioRepository.findById(p.idUsuario())
                            .map(u -> contem(u.getNome(), termo)).orElse(false)).toList() : List.of();
        List<Publicacao> publicacoes = aceita(tipo, "PUBLICACAO", "PESQUISA", "EDITAL", "VAGA", "BOLSA", "DEMANDA")
                && tag == null && normalizar(area).isEmpty() && normalizar(instituicao).isEmpty()
                ? publicacaoRepository.findByStatusModeracao(StatusModeracao.APROVADO).stream()
                    .filter(p -> (tipo.isEmpty() || tipo.equals("PUBLICACAO") || p.getTipoConteudo().name().equals(tipo))
                        && (contem(p.getTitulo(), termo) || contem(p.getConteudo(), termo))).toList() : List.of();
        return new ResultadoBusca(projetos, demandas, perfis, publicacoes);
    }
    private boolean aceita(String tipo, String... tipos) { return tipo.isEmpty() || List.of(tipos).contains(tipo); }
    private boolean contem(String valor, String filtro) { return normalizar(valor).contains(normalizar(filtro)); }
    private boolean igual(String valor, String filtro) { return normalizar(filtro).isEmpty() || normalizar(valor).equals(normalizar(filtro)); }
    private String normalizar(String valor) { return valor == null ? "" : valor.trim().toLowerCase(Locale.ROOT); }
}
