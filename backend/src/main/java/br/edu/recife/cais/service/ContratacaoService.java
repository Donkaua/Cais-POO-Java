package br.edu.recife.cais.service;

import br.edu.recife.cais.model.Contratacao;
import br.edu.recife.cais.model.Match;
import br.edu.recife.cais.model.enums.StatusContratacao;
import br.edu.recife.cais.model.enums.TipoOportunidade;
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
    private final br.edu.recife.cais.repository.ContatoRepository contatoRepository;

    public ContratacaoService(ContratacaoRepository contratacaoRepository,
                              MatchingService matchingService, AuthContext authContext, br.edu.recife.cais.repository.ContatoRepository contatoRepository) {
        this.contratacaoRepository = contratacaoRepository;
        this.matchingService = matchingService;
        this.authContext = authContext;
        this.contatoRepository = contatoRepository;
    }

    @Transactional
    public Contratacao abrir(Long idMatch, TipoOportunidade tipo) {
        var usuario = authContext.atual();
        if (usuario.tipoConta() != br.edu.recife.cais.model.enums.TipoConta.EMPRESA
                && usuario.tipoConta() != br.edu.recife.cais.model.enums.TipoConta.GOVERNO
                && usuario.tipoConta() != br.edu.recife.cais.model.enums.TipoConta.INSTITUICAO) {
            throw new AcessoNegadoException(
                    "Apenas EMPRESA, GOVERNO ou INSTITUICAO podem abrir contratacoes.");
        }
        if (tipo == null) {
            throw new br.edu.recife.cais.exception.RegraNegocioException(
                    "Tipo de oportunidade e obrigatorio.");
        }
        // validação de match válido (404 se inexistente)
        Match match = matchingService.buscar(idMatch);

        if (!matchingService.donoDemanda(match).equals(usuario.id()))
            throw new AcessoNegadoException("Apenas o dono da demanda pode abrir contratacao.");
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
        Match match = matchingService.buscar(contratacao.getIdMatch());
        if (!matchingService.donoCandidato(match).equals(authContext.idAtual()))
            throw new AcessoNegadoException("Apenas o candidato pode se candidatar.");
        if (match.getIdProjeto() != null && contatoRepository.findAll().stream().noneMatch(c -> match.getId().equals(c.getIdMatch())
                && c.getStatusNda() == br.edu.recife.cais.model.enums.StatusNda.ASSINADO))
            throw new ConflitoException("Assine o NDA antes de iniciar a negociacao.");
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
        if (!matchingService.donoDemanda(matchingService.buscar(contratacao.getIdMatch())).equals(authContext.idAtual()))
            throw new AcessoNegadoException("Apenas o dono da demanda registra o desfecho.");
        if (contratacao.getStatus() != StatusContratacao.EM_NEGOCIACAO) throw new ConflitoException("Contratacao precisa estar em negociacao.");
        if (!List.of("PARCERIA", "PILOTO", "NEGOCIO_FECHADO", "SEM_INTERESSE").contains(desfecho)) {
            throw new IllegalArgumentException("Desfecho invalido: " + desfecho);
        }
        contratacao.registrarDesfecho(desfecho);
        return contratacaoRepository.save(contratacao);
    }

    public Contratacao buscar(Long id) {
        Contratacao c = contratacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Contratacao nao encontrada: " + id));
        matchingService.buscar(c.getIdMatch());
        return c;
    }

    public List<Contratacao> porMatch(Long idMatch) {
        matchingService.buscar(idMatch);
        return contratacaoRepository.findByIdMatch(idMatch);
    }

    /** Consulta para regra de negócio no controller: há contratação em andamento no match? */
    public boolean jaAberta(Long idMatch) {
        return contratacaoRepository.findByIdMatch(idMatch).stream()
                .anyMatch(c -> c.getStatus() != StatusContratacao.ENCERRADA);
    }

    /** Consulta para regra de negócio no controller: match de projeto exige NDA assinado. */
    public boolean ndaAssinadoParaMatch(Long idMatch) {
        return contatoRepository.findAll().stream().anyMatch(c ->
                idMatch.equals(c.getIdMatch())
                        && c.getStatusNda() == br.edu.recife.cais.model.enums.StatusNda.ASSINADO);
    }

    /** Persistência pura — regras de fluxo ficam no controller. */
    @Transactional
    public Contratacao salvar(Contratacao contratacao) {
        return contratacaoRepository.save(contratacao);
    }

    /** Persistência pura da transição de candidatura. */
    @Transactional
    public Contratacao gravarCandidatura(Contratacao contratacao) {
        contratacao.setStatus(StatusContratacao.EM_NEGOCIACAO);
        return contratacaoRepository.save(contratacao);
    }

    /** Persistência pura do desfecho. */
    @Transactional
    public Contratacao gravarDesfecho(Contratacao contratacao, String desfecho) {
        contratacao.registrarDesfecho(desfecho);
        return contratacaoRepository.save(contratacao);
    }
}
