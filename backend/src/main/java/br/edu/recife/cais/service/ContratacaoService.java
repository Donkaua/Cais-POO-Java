package br.edu.recife.cais.service;

import br.edu.recife.cais.domain.Contratacao;
import br.edu.recife.cais.domain.Match;
import br.edu.recife.cais.domain.enums.StatusContratacao;
import br.edu.recife.cais.domain.enums.TipoOportunidade;
import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.exception.ConflitoException;
import br.edu.recife.cais.exception.RecursoNaoEncontradoException;
import br.edu.recife.cais.repository.ContratacaoRepository;
import br.edu.recife.cais.security.AuthContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Estória 8 — Candidatura, convite e contratação vinculada a um match válido.
 */
@Service
public class ContratacaoService {

    private final ContratacaoRepository contratacaoRepository;
    private final MatchingService matchingService;
    private final AuthContext authContext;

    public ContratacaoService(ContratacaoRepository contratacaoRepository,
                              MatchingService matchingService, AuthContext authContext) {
        this.contratacaoRepository = contratacaoRepository;
        this.matchingService = matchingService;
        this.authContext = authContext;
    }

    @Transactional
    public Contratacao abrir(Long idMatch, TipoOportunidade tipo) {
        var usuario = authContext.atual();
        if (usuario.tipoConta() != br.edu.recife.cais.domain.enums.TipoConta.EMPRESA
                && usuario.tipoConta() != br.edu.recife.cais.domain.enums.TipoConta.GOVERNO
                && usuario.tipoConta() != br.edu.recife.cais.domain.enums.TipoConta.INSTITUICAO) {
            throw new AcessoNegadoException(
                    "Apenas EMPRESA, GOVERNO ou INSTITUICAO podem abrir contratacoes.");
        }
        if (tipo == null) {
            throw new br.edu.recife.cais.exception.RegraNegocioException(
                    "Tipo de oportunidade e obrigatorio.");
        }
        // validação de match válido (404 se inexistente)
        Match match = matchingService.buscar(idMatch);

        boolean jaAberta = contratacaoRepository.findByIdMatch(idMatch).stream()
                .anyMatch(c -> c.getStatus() != StatusContratacao.ENCERRADA);
        if (jaAberta) {
            throw new ConflitoException("Ja existe contratacao em andamento para este match.");
        }
        return contratacaoRepository.save(new Contratacao(match.getId(), tipo));
    }

    /**
     * Pesquisador responde candidatura a uma contratação aberta.
     */
    @Transactional
    public Contratacao candidatar(Long idContratacao) {
        Contratacao contratacao = buscar(idContratacao);
        if (contratacao.getStatus() != StatusContratacao.ABERTA
                && contratacao.getStatus() != StatusContratacao.CANDIDATURA_ABERTA) {
            throw new ConflitoException("Contratacao nao aceita candidaturas neste status.");
        }
        contratacao.setStatus(StatusContratacao.EM_NEGOCIACAO);
        return contratacaoRepository.save(contratacao);
    }

    @Transactional
    public Contratacao registrarDesfecho(Long idContratacao, String desfecho) {
        Contratacao contratacao = buscar(idContratacao);
        if (!List.of("PARCERIA", "PILOTO", "NEGOCIO_FECHADO", "SEM_INTERESSE").contains(desfecho)) {
            throw new RecursoNaoEncontradoException("Desfecho invalido: " + desfecho);
        }
        contratacao.registrarDesfecho(desfecho);
        return contratacaoRepository.save(contratacao);
    }

    public Contratacao buscar(Long id) {
        return contratacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Contratacao nao encontrada: " + id));
    }

    public List<Contratacao> porMatch(Long idMatch) {
        return contratacaoRepository.findByIdMatch(idMatch);
    }
}
