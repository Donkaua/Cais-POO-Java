package br.edu.recife.cais.service;

import br.edu.recife.cais.domain.Demanda;
import br.edu.recife.cais.domain.Match;
import br.edu.recife.cais.domain.PerfilPesquisador;
import br.edu.recife.cais.domain.Projeto;
import br.edu.recife.cais.exception.RecursoNaoEncontradoException;
import br.edu.recife.cais.repository.MatchRepository;
import br.edu.recife.cais.repository.PerfilPesquisadorRepository;
import br.edu.recife.cais.repository.ProjetoRepository;
import br.edu.recife.cais.service.ia.ServicoIAMock;
import br.edu.recife.cais.structures.Ordenacao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
    private final ServicoIAMock ia;
    private final DemandaService demandaService;

    public MatchingService(MatchRepository matchRepository, ProjetoRepository projetoRepository,
                           PerfilPesquisadorRepository perfilRepository, ServicoIAMock ia,
                           DemandaService demandaService) {
        this.matchRepository = matchRepository;
        this.projetoRepository = projetoRepository;
        this.perfilRepository = perfilRepository;
        this.ia = ia;
        this.demandaService = demandaService;
    }

    /**
     * Calcula score 0–100: 70% overlap de ODS (Jaccard) + 30% igualdade de área.
     * Não considera impulsionamento — separação técnica exigida pelos requisitos.
     */
    public BigDecimal calcularScore(List<String> odsDemanda, String areaDemanda,
                                    List<String> odsSolucao, String areaSolucao) {
        int comuns = ServicoIAMock.intersecao(odsDemanda, odsSolucao).size();
        int total = odsDemanda.size() + odsSolucao.size() - comuns;

        double score = 0;
        if (total > 0) {
            score = 70.0 * comuns / total;
        }
        if (areaDemanda != null && areaSolucao != null
                && areaDemanda.equalsIgnoreCase(areaSolucao)) {
            score += 30;
        }
        return BigDecimal.valueOf(Math.min(100, score)).setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional
    public List<Match> gerarMatches(Long idDemanda) {
        Demanda demanda = demandaService.buscar(idDemanda);
        List<Match> gerados = new ArrayList<>();

        List<String> odsDemanda = demanda.getTagsOds();

        // Demanda × projetos publicados
        for (Projeto projeto : projetoRepository.findByStatusPublicacao(
                br.edu.recife.cais.domain.enums.StatusPublicacao.PUBLICADO)) {
            BigDecimal score = calcularScore(odsDemanda, demanda.getAreaConhecimento(),
                    projeto.getTagsOds(), projeto.getAreaConhecimento());
            if (score.doubleValue() < 40) {
                continue;
            }
            boolean jaExiste = matchRepository.findByIdDemanda(idDemanda).stream()
                    .anyMatch(m -> projeto.getId().equals(m.getIdProjeto()));
            if (jaExiste) {
                continue;
            }
            List<String> comuns = ServicoIAMock.intersecao(odsDemanda, projeto.getTagsOds());
            String justificativa = ia.gerarJustificativaMatch(
                    demanda.getTitulo(), demanda.getAreaConhecimento(),
                    projeto.getTitulo(), projeto.getAreaConhecimento(), comuns);
            gerados.add(matchRepository.save(
                    new Match(idDemanda, projeto.getId(), null, score, justificativa)));
        }

        // Demanda × perfis
        for (PerfilPesquisador perfil : perfilRepository.findAll()) {
            BigDecimal score = calcularScore(odsDemanda, demanda.getAreaConhecimento(),
                    perfil.getTagsOds(), perfil.getAreaConhecimento());
            if (score.doubleValue() < 40) {
                continue;
            }
            boolean jaExiste = matchRepository.findByIdDemanda(idDemanda).stream()
                    .anyMatch(m -> perfil.getId().equals(m.getIdPerfil()));
            if (jaExiste) {
                continue;
            }
            List<String> comuns = ServicoIAMock.intersecao(odsDemanda, perfil.getTagsOds());
            String justificativa = ia.gerarJustificativaMatch(
                    demanda.getTitulo(), demanda.getAreaConhecimento(),
                    "Perfil " + perfil.getInstituicao(), perfil.getAreaConhecimento(), comuns);
            gerados.add(matchRepository.save(
                    new Match(idDemanda, null, perfil.getId(), score, justificativa)));
        }

        return ranking(gerados);
    }

    /** Ranking por score decrescente — quicksort (Estrutura de Dados). */
    public List<Match> ranking(List<Match> matches) {
        List<Match> ordenados = new ArrayList<>(matches);
        Ordenacao.quicksort(ordenados, Comparator.comparing(
                Match::getScoreCompatibilidade).reversed());
        return ordenados;
    }

    public List<Match> porDemanda(Long idDemanda) {
        return ranking(matchRepository.findByIdDemanda(idDemanda));
    }

    public Match buscar(Long id) {
        return matchRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Match nao encontrado: " + id));
    }
}
