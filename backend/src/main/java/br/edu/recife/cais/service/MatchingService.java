package br.edu.recife.cais.service;

import br.edu.recife.cais.model.Demanda;
import br.edu.recife.cais.model.Match;
import br.edu.recife.cais.model.PerfilPesquisador;
import br.edu.recife.cais.model.Projeto;
import br.edu.recife.cais.exception.RecursoNaoEncontradoException;
import br.edu.recife.cais.repository.MatchRepository;
import br.edu.recife.cais.repository.PerfilPesquisadorRepository;
import br.edu.recife.cais.repository.ProjetoRepository;
import br.edu.recife.cais.interfaces.ServicoIA;

import br.edu.recife.cais.structures.Ordenacao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Estória 6 — Motor de matching: score de compatibilidade +
 * justificativa gerada por IA. Ranking independente de
 * conteúdo impulsionado/pago (RF14).
 */
@Service
public class MatchingService {

    private final MatchRepository matchRepository;
    private final ProjetoRepository projetoRepository;
    private final PerfilPesquisadorRepository perfilRepository;
    private final ServicoIA ia;
    private final DemandaService demandaService;
    private final br.edu.recife.cais.security.AuthContext authContext;

    public MatchingService(MatchRepository matchRepository, ProjetoRepository projetoRepository,
                           PerfilPesquisadorRepository perfilRepository, ServicoIA ia,
                           DemandaService demandaService, br.edu.recife.cais.security.AuthContext authContext) {
        this.matchRepository = matchRepository;
        this.projetoRepository = projetoRepository;
        this.perfilRepository = perfilRepository;
        this.ia = ia;
        this.demandaService = demandaService;
        this.authContext = authContext;
    }

    /** Score independente de impulsionamento. */
    public BigDecimal calcularScore(List<String> odsDemanda, String areaDemanda,
                                    List<String> odsSolucao, String areaSolucao) {
        return br.edu.recife.cais.model.ScoreCompatibilidade.calcular(odsDemanda, areaDemanda, odsSolucao, areaSolucao);
    }

    @Transactional
    public List<Match> gerarMatches(Long idDemanda) {
        Demanda demanda = demandaService.bloquear(idDemanda);
        exigirDonoDemanda(demanda);
        if (demanda.getStatus() != br.edu.recife.cais.model.enums.StatusDemanda.ATIVA)
            throw new br.edu.recife.cais.exception.ConflitoException("Demanda precisa estar ativa.");
        List<Match> existentes = matchRepository.findByIdDemanda(idDemanda);
        List<Match> gerados = new ArrayList<>();
        var visitante = authContext.atual();
        for (Projeto p : projetoRepository.findByStatusPublicacao(br.edu.recife.cais.model.enums.StatusPublicacao.PUBLICADO)) {
            PerfilPesquisador perfil = perfilRepository.findById(p.getIdPerfil()).orElse(null);
            if (perfil != null && br.edu.recife.cais.model.dto.PerfilResposta.permite(perfil.getVisibilidadeProducao(), visitante, perfil.getIdUsuario()))
                atualizarCandidato(demanda, p, p.getTitulo(), p.getId(), null, existentes, gerados);
        }
        for (PerfilPesquisador p : perfilRepository.findAll()) {
            if (br.edu.recife.cais.model.dto.PerfilResposta.permite(p.getVisibilidadeProducao(), visitante, p.getIdUsuario()))
                atualizarCandidato(demanda, p, "Perfil " + p.getInstituicao(), null, p.getId(), existentes, gerados);
        }
        return ranking(gerados);
    }

    private void atualizarCandidato(Demanda d, br.edu.recife.cais.interfaces.Matchable candidato, String titulo,
            Long projeto, Long perfil, List<Match> existentes, List<Match> gerados) {
        BigDecimal score = calcularScore(d.getTagsOds(), d.getAreaConhecimento(), candidato.getTagsOds(), candidato.getAreaConhecimento());
        Match anterior = existentes.stream().filter(m -> java.util.Objects.equals(projeto, m.getIdProjeto())
                && java.util.Objects.equals(perfil, m.getIdPerfil())).findFirst().orElse(null);
        if (anterior == null && score.doubleValue() < 40) return;
        String justificativa = ia.gerarJustificativaMatch(d.getTitulo(), d.getAreaConhecimento(), titulo,
                candidato.getAreaConhecimento(), br.edu.recife.cais.model.ScoreCompatibilidade.intersecao(d.getTagsOds(), candidato.getTagsOds()));
        if (anterior == null) anterior = new Match(d.getId(), projeto, perfil, score, justificativa);
        else anterior.atualizar(score, justificativa);
        Match salvo = matchRepository.save(anterior);
        if (score.doubleValue() >= 40) gerados.add(salvo);
    }

    public Long donoDemanda(Match match) { return demandaService.buscar(match.getIdDemanda()).getIdUsuario(); }

    public Long donoCandidato(Match match) {
        Long idPerfil = match.getIdPerfil();
        if (idPerfil == null) idPerfil = projetoRepository.findById(match.getIdProjeto())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Projeto nao encontrado.")).getIdPerfil();
        return perfilRepository.findById(idPerfil).orElseThrow(() -> new RecursoNaoEncontradoException("Perfil nao encontrado.")).getIdUsuario();
    }

    private void exigirDonoDemanda(Demanda d) {
        if (!d.getIdUsuario().equals(authContext.idAtual()))
            throw new br.edu.recife.cais.exception.AcessoNegadoException("Apenas o dono da demanda pode acessar o ranking.");
    }

    private boolean candidatoVisivel(Match m) {
        var visitante = authContext.atual();
        Projeto p = m.getIdProjeto() == null ? null : projetoRepository.findById(m.getIdProjeto()).orElse(null);
        if (m.getIdProjeto() != null && (p == null || p.getStatusPublicacao() != br.edu.recife.cais.model.enums.StatusPublicacao.PUBLICADO)) return false;
        Long id = p == null ? m.getIdPerfil() : p.getIdPerfil();
        return perfilRepository.findById(id).map(pf -> br.edu.recife.cais.model.dto.PerfilResposta.permite(
                pf.getVisibilidadeProducao(), visitante, pf.getIdUsuario())).orElse(false);
    }

    /** Ranking por score decrescente — quicksort (Estrutura de Dados). */
    public List<Match> ranking(List<Match> matches) {
        List<Match> ordenados = new ArrayList<>(matches);
        Ordenacao.quicksort(ordenados, Comparator.comparing(
                Match::getScoreCompatibilidade).reversed());
        return ordenados;
    }

    public List<Match> porDemanda(Long idDemanda) {
        exigirDonoDemanda(demandaService.buscar(idDemanda));
        return ranking(matchRepository.findByIdDemanda(idDemanda).stream()
                .filter(m -> m.getScoreCompatibilidade().doubleValue() >= 40 && candidatoVisivel(m)).toList());
    }

    public Match buscar(Long id) {
        Match m = matchRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Match nao encontrado: " + id));
        Long atual = authContext.idAtual();
        if (!donoDemanda(m).equals(atual) && !donoCandidato(m).equals(atual))
            throw new br.edu.recife.cais.exception.AcessoNegadoException("Match restrito as partes.");
        return m;
    }

    // ---------- Consultas/regras para o controller ----------

    public boolean demandaAtiva(Long idDemanda) {
        return demandaService.buscar(idDemanda).getStatus()
                == br.edu.recife.cais.model.enums.StatusDemanda.ATIVA;
    }

    public br.edu.recife.cais.model.Demanda demanda(Long idDemanda) {
        return demandaService.buscar(idDemanda);
    }

    public boolean souDonoDemanda(Match match) {
        return donoDemanda(match).equals(authContext.idAtual());
    }

    public boolean souDonoCandidato(Match match) {
        return donoCandidato(match).equals(authContext.idAtual());
    }

    /** Persistência pura de matches. */
    @org.springframework.transaction.annotation.Transactional
    public Match salvar(Match match) {
        return matchRepository.save(match);
    }
}
