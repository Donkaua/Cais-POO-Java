package br.edu.recife.cais.service;

import br.edu.recife.cais.model.Impulsionamento;
import br.edu.recife.cais.model.PlanoAssinatura;
import br.edu.recife.cais.model.enums.StatusImpulsionamento;
import br.edu.recife.cais.model.enums.TipoConta;
import br.edu.recife.cais.model.enums.TipoPlano;
import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.exception.RegraNegocioException;
import br.edu.recife.cais.repository.ImpulsionamentoRepository;
import br.edu.recife.cais.repository.PlanoAssinaturaRepository;
import br.edu.recife.cais.repository.PublicacaoRepository;
import br.edu.recife.cais.security.AuthContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Estória 11 — Monetização: planos e impulsionamento.
 * Pagamento NUNCA altera o score de match (separação técnica):
 * este serviço não tem qualquer acesso ao MatchingService.
 */
@Service
public class MonetizacaoService {

    private final PlanoAssinaturaRepository planoRepository;
    private final ImpulsionamentoRepository impulsionamentoRepository;
    private final PublicacaoRepository publicacaoRepository;
    private final AuthContext authContext;

    public MonetizacaoService(PlanoAssinaturaRepository planoRepository,
                              ImpulsionamentoRepository impulsionamentoRepository,
                              PublicacaoRepository publicacaoRepository,
                              AuthContext authContext) {
        this.planoRepository = planoRepository;
        this.impulsionamentoRepository = impulsionamentoRepository;
        this.publicacaoRepository = publicacaoRepository;
        this.authContext = authContext;
    }

    @Transactional
    public PlanoAssinatura contratar(TipoPlano tipoPlano) {
        Long idAssinante = authContext.idAtual();
        if (tipoPlano == null) throw new IllegalArgumentException("Tipo de plano obrigatorio.");
        boolean jaAtivo = planoRepository.findByIdAssinante(idAssinante).stream()
                .anyMatch(p -> p.getTipoPlano() == tipoPlano && p.ativo());
        if (jaAtivo) {
            throw new RegraNegocioException("Ja existe assinatura ativa deste plano.");
        }
        return planoRepository.save(new PlanoAssinatura(tipoPlano, idAssinante));
    }

    @Transactional
    public PlanoAssinatura cancelar(Long idPlano) {
        PlanoAssinatura plano = planoRepository.findById(idPlano)
                .orElseThrow(() -> new br.edu.recife.cais.exception.RecursoNaoEncontradoException(
                        "Plano nao encontrado."));
        if (!plano.getIdAssinante().equals(authContext.idAtual())) {
            throw new AcessoNegadoException("Apenas o assinante pode cancelar o plano.");
        }
        plano.cancelar();
        return planoRepository.save(plano);
    }

    public List<PlanoAssinatura> meusPlanos() {
        return planoRepository.findByIdAssinante(authContext.idAtual());
    }

    /**
     * Impulsiona publicação — exige que o autor tenha plano PLUS ativo
     * ou conta institucional. Conteúdo fica marcado como patrocinado
     * via a própria entidade Impulsionamento (identificação obrigatória).
     */
    @Transactional
    public Impulsionamento impulsionar(Long idPublicacao) {
        var usuario = authContext.atual();
        boolean plusAtivo = planoRepository.findByIdAssinante(usuario.id()).stream()
                .anyMatch(p -> p.getTipoPlano() == TipoPlano.PLUS && p.ativo());

        if (!plusAtivo && usuario.tipoConta() != TipoConta.INSTITUICAO) {
            throw new AcessoNegadoException(
                    "Impulsionar exige plano PLUS ativo ou conta INSTITUICAO.");
        }

        var publicacao = publicacaoRepository.findById(idPublicacao)
                .orElseThrow(() -> new br.edu.recife.cais.exception.RecursoNaoEncontradoException(
                        "Publicacao nao encontrada."));

        if (!publicacao.getIdUsuario().equals(usuario.id())) {
            throw new AcessoNegadoException("Apenas o autor pode impulsionar a publicacao.");
        }

        boolean jaAtivo = impulsionamentoRepository.findByIdPublicacao(idPublicacao).stream()
                .anyMatch(Impulsionamento::ativo);
        if (jaAtivo) {
            throw new RegraNegocioException("Publicacao ja esta impulsionada.");
        }

        return impulsionamentoRepository.save(new Impulsionamento(idPublicacao));
    }

    @Transactional
    public Impulsionamento encerrarImpulsionamento(Long idImpulsionamento) {
        Impulsionamento imp = impulsionamentoRepository.findById(idImpulsionamento)
                .orElseThrow(() -> new br.edu.recife.cais.exception.RecursoNaoEncontradoException(
                        "Impulsionamento nao encontrado."));
        var autor = publicacaoRepository.findById(imp.getIdPublicacao()).orElseThrow(() ->
                new br.edu.recife.cais.exception.RecursoNaoEncontradoException("Publicacao nao encontrada."));
        if (!autor.getIdUsuario().equals(authContext.idAtual()) && authContext.tipoContaAtual() != TipoConta.ADMIN)
            throw new AcessoNegadoException("Apenas o autor ou administrador pode encerrar.");
        imp.encerrar();
        return impulsionamentoRepository.save(imp);
    }

    public List<Impulsionamento> ativos() {
        return impulsionamentoRepository.findByStatus(StatusImpulsionamento.ATIVO);
    }

    // ---------- Consultas para regras de negócio no controller ----------

    public boolean planoJaAtivo(Long idAssinante, TipoPlano tipoPlano) {
        return planoRepository.findByIdAssinante(idAssinante).stream()
                .anyMatch(p -> p.getTipoPlano() == tipoPlano && p.ativo());
    }

    public boolean temPlanoPlusAtivo(Long idUsuario) {
        return planoRepository.findByIdAssinante(idUsuario).stream()
                .anyMatch(p -> p.getTipoPlano() == TipoPlano.PLUS && p.ativo());
    }

    public PlanoAssinatura buscarPlano(Long idPlano) {
        return planoRepository.findById(idPlano)
                .orElseThrow(() -> new br.edu.recife.cais.exception.RecursoNaoEncontradoException(
                        "Plano nao encontrado."));
    }

    public boolean souAssinante(PlanoAssinatura plano) {
        return plano.getIdAssinante().equals(authContext.idAtual());
    }

    public br.edu.recife.cais.model.Publicacao buscarPublicacao(Long idPublicacao) {
        return publicacaoRepository.findById(idPublicacao)
                .orElseThrow(() -> new br.edu.recife.cais.exception.RecursoNaoEncontradoException(
                        "Publicacao nao encontrada."));
    }

    public boolean jaImpulsionada(Long idPublicacao) {
        return impulsionamentoRepository.findByIdPublicacao(idPublicacao).stream()
                .anyMatch(Impulsionamento::ativo);
    }

    public Impulsionamento buscarImpulsionamento(Long id) {
        return impulsionamentoRepository.findById(id)
                .orElseThrow(() -> new br.edu.recife.cais.exception.RecursoNaoEncontradoException(
                        "Impulsionamento nao encontrado."));
    }

    public br.edu.recife.cais.model.Publicacao publicacaoDoImpulsionamento(Impulsionamento imp) {
        return publicacaoRepository.findById(imp.getIdPublicacao()).orElseThrow(() ->
                new br.edu.recife.cais.exception.RecursoNaoEncontradoException("Publicacao nao encontrada."));
    }

    public boolean souAutorOuAdmin(br.edu.recife.cais.model.Publicacao publicacao) {
        return publicacao.getIdUsuario().equals(authContext.idAtual())
                || authContext.tipoContaAtual() == TipoConta.ADMIN;
    }

    /** Persistência pura — regras de fluxo ficam no controller. */
    @Transactional
    public PlanoAssinatura salvarPlano(PlanoAssinatura plano) {
        return planoRepository.save(plano);
    }

    @Transactional
    public PlanoAssinatura cancelarPlano(PlanoAssinatura plano) {
        plano.cancelar();
        return planoRepository.save(plano);
    }

    @Transactional
    public Impulsionamento salvarImpulsionamento(Long idPublicacao) {
        return impulsionamentoRepository.save(new Impulsionamento(idPublicacao));
    }

    @Transactional
    public Impulsionamento encerrar(Impulsionamento imp) {
        imp.encerrar();
        return impulsionamentoRepository.save(imp);
    }
}
