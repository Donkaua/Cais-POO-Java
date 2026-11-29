package br.edu.recife.cais.service;

import br.edu.recife.cais.domain.Publicacao;
import br.edu.recife.cais.domain.enums.StatusModeracao;
import br.edu.recife.cais.domain.enums.TipoConta;
import br.edu.recife.cais.domain.enums.TipoConteudo;
import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.exception.RecursoNaoEncontradoException;
import br.edu.recife.cais.repository.PublicacaoRepository;
import br.edu.recife.cais.security.AuthContext;
import br.edu.recife.cais.service.ia.ServicoIAMock;
import br.edu.recife.cais.structures.Fila;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Estória 3 — Publicação no feed segmentado.
 * Regras: seções fixas, papel da conta, moderação automática por IA.
 * A fila de moderação usa a estrutura Fila (Estrutura de Dados).
 */
@Service
public class PublicacaoService {

    public static final Fila<Long> FILA_MODERACAO = new Fila<>();

    private final PublicacaoRepository publicacaoRepository;
    private final ServicoIAMock ia;
    private final AuthContext authContext;

    public PublicacaoService(PublicacaoRepository publicacaoRepository,
                             ServicoIAMock ia, AuthContext authContext) {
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

        ServicoIAMock.ResultadoModeracaoIA resultado = ia.moderar(titulo, conteudo);
        if (resultado.sinalizar()) {
            publicacao.setStatusModeracao(StatusModeracao.SINALIZADO);
        } else {
            publicacao.setStatusModeracao(StatusModeracao.APROVADO);
        }

        Publicacao salva = publicacaoRepository.save(publicacao);
        if (resultado.sinalizar()) {
            FILA_MODERACAO.enfileirar(salva.getId());
        }
        return salva;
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
}
