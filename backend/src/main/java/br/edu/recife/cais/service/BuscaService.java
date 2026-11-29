package br.edu.recife.cais.service;

import br.edu.recife.cais.domain.Demanda;
import br.edu.recife.cais.domain.PerfilPesquisador;
import br.edu.recife.cais.domain.Projeto;
import br.edu.recife.cais.domain.enums.TipoConta;
import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.exception.RecursoNaoEncontradoException;
import br.edu.recife.cais.exception.RegraNegocioException;
import br.edu.recife.cais.repository.DemandaRepository;
import br.edu.recife.cais.repository.PerfilPesquisadorRepository;
import br.edu.recife.cais.repository.ProjetoRepository;
import br.edu.recife.cais.security.AuthContext;
import br.edu.recife.cais.service.ia.ServicoIAMock;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Estória 4 — Busca e filtros combinados
 * (termo + ODS + área + instituição + tipo de conteúdo),
 * respeitando regras de visibilidade.
 */
@Service
public class BuscaService {

    private final ProjetoRepository projetoRepository;
    private final DemandaRepository demandaRepository;
    private final PerfilPesquisadorRepository perfilRepository;
    private final AuthContext authContext;

    public BuscaService(ProjetoRepository projetoRepository, DemandaRepository demandaRepository,
                        PerfilPesquisadorRepository perfilRepository, AuthContext authContext) {
        this.projetoRepository = projetoRepository;
        this.demandaRepository = demandaRepository;
        this.perfilRepository = perfilRepository;
        this.authContext = authContext;
    }

    public record ResultadoBusca(List<Projeto> projetos, List<Demanda> demandas,
                                 List<PerfilPesquisador> perfis) {
    }

    public ResultadoBusca buscar(String termo, String ods, String area,
                                 String instituicao, String tipoConteudo) {
        List<Projeto> projetos = new ArrayList<>();
        List<Demanda> demandas = new ArrayList<>();
        List<PerfilPesquisador> perfis = new ArrayList<>();

        String termoNorm = normalizar(termo);

        // Projetos (só publicados — visibilidade do conteúdo)
        List<Projeto> candidatos = projetoRepository.findByStatusPublicacao(
                br.edu.recife.cais.domain.enums.StatusPublicacao.PUBLICADO);
        for (Projeto p : candidatos) {
            boolean okTermo = termoNorm.isEmpty()
                    || p.getTitulo().toLowerCase(Locale.ROOT).contains(termoNorm)
                    || p.getResumoAcademico().toLowerCase(Locale.ROOT).contains(termoNorm);
            boolean okArea = area == null || area.isBlank()
                    || p.getAreaConhecimento().equalsIgnoreCase(area);
            boolean okOds = ods == null || ods.isBlank()
                    || p.getTagsOdsSet().contains(ods.toUpperCase(Locale.ROOT));
            if (okTermo && okArea && okOds) {
                projetos.add(p);
            }
        }

        // Demandas ativas
        if (tipoConteudo == null || tipoConteudo.isBlank()
                || tipoConteudo.equalsIgnoreCase("DEMANDA")) {
            for (Demanda d : demandaRepository.findByStatus(
                    br.edu.recife.cais.domain.enums.StatusDemanda.ATIVA)) {
                boolean okTermo = termoNorm.isEmpty()
                        || d.getTitulo().toLowerCase(Locale.ROOT).contains(termoNorm)
                        || d.getDescricao().toLowerCase(Locale.ROOT).contains(termoNorm);
                boolean okArea = area == null || area.isBlank()
                        || d.getAreaConhecimento().equalsIgnoreCase(area);
                boolean okOds = ods == null || ods.isBlank()
                        || d.getTagsOdsSet().contains(ods.toUpperCase(Locale.ROOT));
                if (okTermo && okArea && okOds) {
                    demandas.add(d);
                }
            }
        }

        // Perfis — respeita visibilidade de produção por tipo de visitante
        TipoConta visitante = tipoContaVisitante();
        boolean podeVerProducao = visitante == TipoConta.EMPRESA
                || visitante == TipoConta.GOVERNO
                || visitante == TipoConta.INSTITUICAO
                || visitante == TipoConta.ADMIN;
        List<PerfilPesquisador> candidatosPerfil = instituicao == null || instituicao.isBlank()
                ? perfilRepository.findAll()
                : perfilRepository.findByInstituicaoContainingIgnoreCase(instituicao);
        for (PerfilPesquisador pf : candidatosPerfil) {
            boolean okTermo = termoNorm.isEmpty()
                    || pf.getInstituicao().toLowerCase(Locale.ROOT).contains(termoNorm);
            boolean okArea = area == null || area.isBlank()
                    || pf.getAreaConhecimento().equalsIgnoreCase(area);
            boolean okVisivel = pf.getVisibilidadeProducao() == br.edu.recife.cais.domain.enums.Visibilidade.PUBLICO
                    || (podeVerProducao && pf.getVisibilidadeProducao()
                           == br.edu.recife.cais.domain.enums.Visibilidade.RECRUTADOR);
            if (okTermo && okArea && okVisivel) {
                perfis.add(pf);
            }
        }

        return new ResultadoBusca(projetos, demandas, perfis);
    }

    private TipoConta tipoContaVisitante() {
        try {
            return authContext.tipoContaAtual();
        } catch (AcessoNegadoException e) {
            return null; // anônimo
        }
    }

    private String normalizar(String termo) {
        return termo == null ? "" : termo.trim().toLowerCase(Locale.ROOT);
    }
}
