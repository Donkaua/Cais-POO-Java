package br.edu.recife.cais.service;

import br.edu.recife.cais.model.LogModeracao;
import br.edu.recife.cais.model.Publicacao;
import br.edu.recife.cais.model.enums.DecisaoModeracao;
import br.edu.recife.cais.model.enums.ResultadoIa;
import br.edu.recife.cais.model.enums.StatusModeracao;
import br.edu.recife.cais.model.enums.TipoConta;
import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.repository.LogModeracaoRepository;
import br.edu.recife.cais.repository.PublicacaoRepository;
import br.edu.recife.cais.security.AuthContext;
import br.edu.recife.cais.interfaces.ServicoIA;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Estória 10 — Moderação assistida por IA, decisão humana e
 * trilha de auditoria (LOG_MODERACAO). A lista de sinalizados é persistida.
 */
@Service
public class ModeracaoService {

    private final PublicacaoRepository publicacaoRepository;
    private final LogModeracaoRepository logRepository;
    private final ServicoIA ia;
    private final AuthContext authContext;

    public ModeracaoService(PublicacaoRepository publicacaoRepository,
                            LogModeracaoRepository logRepository, ServicoIA ia,
                            AuthContext authContext) {
        this.publicacaoRepository = publicacaoRepository;
        this.logRepository = logRepository;
        this.ia = ia;
        this.authContext = authContext;
    }

    private void exigirComite() {
        TipoConta tipo = authContext.tipoContaAtual();
        if (tipo != TipoConta.ADMIN) {
            throw new AcessoNegadoException(
                    "Moderação restrita ao Comitê (ADMIN).");
        }
    }

    /** Regra de negócio exposta para o controller. */
    public void verificarComite() {
        exigirComite();
    }

    /** Fila de moderação: retira sinalizados na ordem FIFO. */
    public List<Publicacao> filaPendente() {
        exigirComite();
        return publicacaoRepository.findByStatusModeracao(StatusModeracao.SINALIZADO).stream()
                .sorted(java.util.Comparator.comparing(Publicacao::getDataPublicacao).thenComparing(Publicacao::getId)).toList();
    }

    @Transactional
    public LogModeracao decidir(Long idPublicacao, DecisaoModeracao decisao, String observacao) {
        exigirComite();
        Publicacao publicacao = publicacaoRepository.findById(idPublicacao)
                .orElseThrow(() -> new br.edu.recife.cais.exception.RecursoNaoEncontradoException(
                        "Publicacao nao encontrada."));

        if (decisao == null) throw new IllegalArgumentException("Decisao obrigatoria.");
        if (observacao != null && observacao.length() > 1000) throw new IllegalArgumentException("Observacao excede 1000 caracteres.");
        publicacao.setStatusModeracao(decisao == DecisaoModeracao.PENDENTE ? StatusModeracao.SINALIZADO
                : decisao == DecisaoModeracao.APROVADO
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

        ServicoIA.ResultadoModeracaoIA resultado =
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

    /** A ordem persistida evita divergencias entre memoria e banco. */
    public Long proximoDaFila() {
        return filaPendente().stream().findFirst().map(Publicacao::getId).orElse(null);
    }
}
