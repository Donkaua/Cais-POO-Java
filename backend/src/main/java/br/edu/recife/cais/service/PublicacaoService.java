package br.edu.recife.cais.service;

import br.edu.recife.cais.model.Publicacao;
import br.edu.recife.cais.model.enums.StatusModeracao;
import br.edu.recife.cais.model.enums.TipoConta;
import br.edu.recife.cais.model.enums.TipoConteudo;
import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.exception.RecursoNaoEncontradoException;
import br.edu.recife.cais.repository.PublicacaoRepository;
import br.edu.recife.cais.security.AuthContext;
import br.edu.recife.cais.interfaces.ServicoIA;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Estória 3 — Publicação no feed segmentado.
 * Regras: seções fixas, papel da conta, moderação automática por IA.
 * A moderação consulta as publicações sinalizadas no banco.
 */
@Service
public class PublicacaoService {

    private final PublicacaoRepository publicacaoRepository;
    private final ServicoIA ia;
    private final AuthContext authContext;

    public PublicacaoService(PublicacaoRepository publicacaoRepository,
                             ServicoIA ia, AuthContext authContext) {
        this.publicacaoRepository = publicacaoRepository;
        this.ia = ia;
        this.authContext = authContext;
    }

    @Transactional
    public Publicacao publicar(TipoConteudo tipoConteudo, String titulo, String conteudo) {
        var usuario = authContext.atual();

        Publicacao publicacao = new Publicacao(usuario.id(), tipoConteudo, titulo, conteudo);

        if (!publicacao.podeCriar(usuario.tipoConta())) {
            throw new AcessoNegadoException(
                    "Conta " + usuario.tipoConta() + " nao pode publicar na seção "
                    + publicacao.getSecaoFeed() + ".");
        }

        ServicoIA.ResultadoModeracaoIA resultado = ia.moderar(titulo, conteudo);
        if (resultado.sinalizar()) {
            publicacao.setStatusModeracao(StatusModeracao.SINALIZADO);
        } else {
            publicacao.setStatusModeracao(StatusModeracao.APROVADO);
        }

        Publicacao salva = publicacaoRepository.save(publicacao);
        return salva;
    }

    public List<Publicacao> aprovadas() {
        return publicacaoRepository.findByStatusModeracao(StatusModeracao.APROVADO);
    }

    public Publicacao consultar(Long id) {
        Publicacao p = buscar(id);
        var visitante = authContext.opcional();
        if (p.getStatusModeracao() != StatusModeracao.APROVADO && (visitante == null
                || (!p.getIdUsuario().equals(visitante.id()) && visitante.tipoConta() != TipoConta.ADMIN)))
            throw new AcessoNegadoException("Publicacao indisponivel.");
        return p;
    }

    public List<Publicacao> porSecao(TipoConteudo tipoConteudo) {
        return publicacaoRepository.findByTipoConteudo(tipoConteudo).stream()
                .filter(p -> p.getStatusModeracao() == StatusModeracao.APROVADO)
                .toList();
    }

    public List<Publicacao> pendentesDeModeracao() {
        return publicacaoRepository.findByStatusModeracao(StatusModeracao.SINALIZADO);
    }

    public Publicacao buscar(Long id) {
        return publicacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Publicacao nao encontrada: " + id));
    }

    @Transactional
    public Publicacao remover(Long id) {
        Publicacao publicacao = buscar(id);
        if (!publicacao.getIdUsuario().equals(authContext.idAtual())
                && authContext.tipoContaAtual() != TipoConta.ADMIN) {
            throw new AcessoNegadoException("Apenas o autor ou administrador pode remover a publicacao.");
        }
        publicacaoRepository.delete(publicacao);
        return publicacao;
    }

    // ---------- Consultas/regras para o controller ----------

    public boolean podePublicar(TipoConteudo tipoConteudo, TipoConta tipoConta) {
        return new Publicacao(0L, tipoConteudo, "t", "c").podeCriar(tipoConta);
    }

    public boolean souAutorOuAdmin(Publicacao publicacao) {
        return publicacao.getIdUsuario().equals(authContext.idAtual())
                || authContext.tipoContaAtual() == TipoConta.ADMIN;
    }

    /** Persistência pura — regras de fluxo ficam no controller. */
    @Transactional
    public Publicacao salvar(Publicacao publicacao) {
        return publicacaoRepository.save(publicacao);
    }

    @Transactional
    public void excluir(Publicacao publicacao) {
        publicacaoRepository.delete(publicacao);
    }

    /** Aplica resultado da IA simulada na publicação (moderação automática). */
    public void aplicarModeracaoIa(Publicacao publicacao, String titulo, String conteudo) {
        ServicoIA.ResultadoModeracaoIA resultado = ia.moderar(titulo, conteudo);
        publicacao.setStatusModeracao(resultado.sinalizar()
                ? StatusModeracao.SINALIZADO : StatusModeracao.APROVADO);
    }
}
