package br.edu.recife.cais.service;

import br.edu.recife.cais.domain.LogModeracao;
import br.edu.recife.cais.domain.Publicacao;
import br.edu.recife.cais.domain.enums.DecisaoModeracao;
import br.edu.recife.cais.domain.enums.ResultadoIa;
import br.edu.recife.cais.domain.enums.StatusModeracao;
import br.edu.recife.cais.domain.enums.TipoConta;
import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.repository.LogModeracaoRepository;
import br.edu.recife.cais.repository.PublicacaoRepository;
import br.edu.recife.cais.security.AuthContext;
import br.edu.recife.cais.service.ia.ServicoIAMock;
import br.edu.recife.cais.structures.Fila;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Estória 10 — Moderação assistida por IA, decisão humana e
 * trilha de auditoria (LOG_MODERACAO). A fila de sinalizados
 * utiliza a estrutura Fila da disciplina de Estrutura de Dados.
 */
@Service
public class ModeracaoService {

    private final PublicacaoRepository publicacaoRepository;
    private final LogModeracaoRepository logRepository;
    private final ServicoIAMock ia;
    private final AuthContext authContext;

    public ModeracaoService(PublicacaoRepository publicacaoRepository,
                            LogModeracaoRepository logRepository, ServicoIAMock ia,
                            AuthContext authContext) {
        this.publicacaoRepository = publicacaoRepository;
        this.logRepository = logRepository;
        this.ia = ia;
        this.authContext = authContext;
    }

    private void exigirComite() {
        TipoConta tipo = authContext.tipoContaAtual();
        if (tipo != TipoConta.ADMIN && tipo != TipoConta.INSTITUICAO) {
            throw new AcessoNegadoException(
                    "Moderação restrita ao Comitê (ADMIN/INSTITUICAO).");
        }
    }

    /** Fila de moderação: retira sinalizados na ordem FIFO. */
    public List<Publicacao> filaPendente() {
        exigirComite();
        return publicacaoRepository.findByStatusModeracao(StatusModeracao.SINALIZADO);
    }

    @Transactional
    public LogModeracao decidir(Long idPublicacao, DecisaoModeracao decisao, String observacao) {
        exigirComite();
        Publicacao publicacao = publicacaoRepository.findById(idPublicacao)
                .orElseThrow(() -> new br.edu.recife.cais.exception.RecursoNaoEncontradoException(
                        "Publicacao nao encontrada."));

        publicacao.setStatusModeracao(decisao == DecisaoModeracao.APROVADO
                ? StatusModeracao.APROVADO
                : StatusModeracao.REJEITADO);
        publicacaoRepository.save(publicacao);

        LogModeracao log = new LogModeracao(idPublicacao, ResultadoIa.REVISAO_MANUAL,
                authContext.idAtual(), observacao);
        log.setDecisaoHumana(decisao);
        return logRepository.save(log);
    }

    /** Reavalia conteúdo com a IA mock e registra auditoria. */
    @Transactional
    public LogModeracao moderarComIa(Long idPublicacao) {
        exigirComite();
        Publicacao publicacao = publicacaoRepository.findById(idPublicacao)
                .orElseThrow(() -> new br.edu.recife.cais.exception.RecursoNaoEncontradoException(
                        "Publicacao nao encontrada."));

        ServicoIAMock.ResultadoModeracaoIA resultado =
                ia.moderar(publicacao.getTitulo(), publicacao.getConteudo());

        ResultadoIa resultadoIa = ResultadoIa.valueOf(resultado.resultado());
        LogModeracao log = new LogModeracao(idPublicacao, resultadoIa,
                authContext.idAtual(), "Avaliacao automatica via IA simulada.");

        if (resultado.sinalizar()) {
            publicacao.setStatusModeracao(StatusModeracao.SINALIZADO);
        } else {
            publicacao.setStatusModeracao(StatusModeracao.APROVADO);
        }
        publicacaoRepository.save(publicacao);
        return logRepository.save(log);
    }

    public List<LogModeracao> auditoria(Long idConteudo) {
        exigirComite();
        return idConteudo == null
                ? logRepository.findAll()
                : logRepository.findByIdConteudo(idConteudo);
    }

    /**
     * Consome a fila FIFO de moderação (Estrutura de Dados).
     * Se a fila em memória estiver vazia, hidrata com os sinalizados
     * do banco em ordem de chegada (ex.: após restart ou seeds).
     */
    public Long proximoDaFila() {
        exigirComite();
        Fila<Long> fila = PublicacaoService.FILA_MODERACAO;
        if (fila.estaVazia()) {
            publicacaoRepository.findByStatusModeracao(StatusModeracao.SINALIZADO)
                    .stream()
                    .sorted(java.util.Comparator.comparing(br.edu.recife.cais.domain.Publicacao::getId))
                    .forEach(p -> fila.enfileirar(p.getId()));
        }
        return fila.estaVazia() ? null : fila.consultarInicio();
    }

    @Transactional
    public void removerDaFila() {
        Fila<Long> fila = PublicacaoService.FILA_MODERACAO;
        if (!fila.estaVazia()) {
            fila.desenfileirar();
        }
    }
}
