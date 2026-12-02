package br.edu.recife.cais.controller;

import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.exception.ConflitoException;
import br.edu.recife.cais.exception.RegraNegocioException;
import br.edu.recife.cais.model.Impulsionamento;
import br.edu.recife.cais.model.Kpi;
import br.edu.recife.cais.model.LogModeracao;
import br.edu.recife.cais.model.PlanoAssinatura;
import br.edu.recife.cais.model.Publicacao;
import br.edu.recife.cais.model.enums.DecisaoModeracao;
import br.edu.recife.cais.model.enums.TipoConta;
import br.edu.recife.cais.model.enums.TipoPlano;
import br.edu.recife.cais.security.AuthContext;
import br.edu.recife.cais.service.KpiService;
import br.edu.recife.cais.service.ModeracaoService;
import br.edu.recife.cais.service.MonetizacaoService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Endpoints administrativos: KPIs (Estória 9),
 * moderação/governança (Estória 10) e monetização (Estória 11).
 * Regras de papel, assinatura e impulsionamento são aplicadas NESTE controller.
 */
@RestController
@RequestMapping("/api")
public class AdminModeracaoMonetizacaoController {

    private final KpiService kpiService;
    private final ModeracaoService moderacaoService;
    private final MonetizacaoService monetizacaoService;
    private final br.edu.recife.cais.service.PublicacaoService publicacaoService;
    private final AuthContext authContext;

    public AdminModeracaoMonetizacaoController(KpiService kpiService,
                                               ModeracaoService moderacaoService,
                                               MonetizacaoService monetizacaoService,
                                               br.edu.recife.cais.service.PublicacaoService publicacaoService,
                                               AuthContext authContext) {
        this.kpiService = kpiService;
        this.moderacaoService = moderacaoService;
        this.monetizacaoService = monetizacaoService;
        this.publicacaoService = publicacaoService;
        this.authContext = authContext;
    }

    // ---------- KPIs (Estória 9) ----------

    @PostMapping("/admin/kpis/recalcular")
    public List<Kpi> recalcularKpis() {
        return kpiService.recalcular();
    }

    @GetMapping("/admin/kpis")
    public List<Kpi> kpis(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(required = false) String segmento) {
        return kpiService.consultar(inicio, fim, segmento);
    }

    // ---------- Moderação e governança (Estória 10) ----------

    @GetMapping("/moderacao/fila")
    public List<Publicacao> fila() {
        // REGRA: moderação restrita ao Comitê (ADMIN)
        moderacaoService.verificarComite();
        return moderacaoService.filaPendente();
    }

    @GetMapping("/moderacao/proximo")
    public ResponseEntity<Publicacao> proximo() {
        // REGRA: moderação restrita ao Comitê (ADMIN)
        moderacaoService.verificarComite();
        Long id = moderacaoService.proximoDaFila();
        if (id == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(publicacaoService.buscar(id));
    }

    public record DecisaoRequest(DecisaoModeracao decisao, String observacao) {
    }

    @PostMapping("/moderacao/{idPublicacao}/decisao")
    public LogModeracao decidir(@PathVariable Long idPublicacao,
                                @RequestBody DecisaoRequest req) {
        // REGRA: moderação restrita ao Comitê (ADMIN)
        moderacaoService.verificarComite();
        // REGRA: decisão humana é obrigatória
        if (req.decisao() == null) {
            throw new IllegalArgumentException("Decisao obrigatoria.");
        }
        // REGRA: observação limitada a 1000 caracteres
        if (req.observacao() != null && req.observacao().length() > 1000) {
            throw new IllegalArgumentException("Observacao excede 1000 caracteres.");
        }
        return moderacaoService.decidir(idPublicacao, req.decisao(), req.observacao());
    }

    @PostMapping("/moderacao/{idPublicacao}/ia")
    public LogModeracao moderarComIa(@PathVariable Long idPublicacao) {
        // REGRA: moderação restrita ao Comitê (ADMIN)
        moderacaoService.verificarComite();
        return moderacaoService.moderarComIa(idPublicacao);
    }

    @GetMapping("/moderacao/auditoria")
    public List<LogModeracao> auditoria(@RequestParam(required = false) Long conteudo) {
        // REGRA: auditoria restrita ao Comitê (ADMIN)
        moderacaoService.verificarComite();
        return moderacaoService.auditoria(conteudo);
    }

    // ---------- Monetização (Estória 11) ----------

    public record PlanoRequest(TipoPlano tipo) {
    }

    @PostMapping("/planos")
    public ResponseEntity<PlanoAssinatura> contratar(@RequestBody PlanoRequest req) {
        Long idAssinante = authContext.idAtual();
        // REGRA: tipo de plano é obrigatório
        if (req.tipo() == null) {
            throw new IllegalArgumentException("Tipo de plano obrigatorio.");
        }
        // REGRA: não pode haver assinatura ativa duplicada do mesmo plano
        if (monetizacaoService.planoJaAtivo(idAssinante, req.tipo())) {
            throw new RegraNegocioException("Ja existe assinatura ativa deste plano.");
        }
        PlanoAssinatura plano = new PlanoAssinatura(req.tipo(), idAssinante);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(monetizacaoService.salvarPlano(plano));
    }

    @GetMapping("/planos")
    public List<PlanoAssinatura> meusPlanos() {
        return monetizacaoService.meusPlanos();
    }

    @DeleteMapping("/planos/{id}")
    public ResponseEntity<Void> cancelarPlano(@PathVariable Long id) {
        PlanoAssinatura plano = monetizacaoService.buscarPlano(id);
        // REGRA: apenas o assinante pode cancelar o plano
        if (!monetizacaoService.souAssinante(plano)) {
            throw new AcessoNegadoException("Apenas o assinante pode cancelar o plano.");
        }
        monetizacaoService.cancelarPlano(plano);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/impulsionamentos")
    public ResponseEntity<Impulsionamento> impulsionar(@RequestParam Long publicacao) {
        var usuario = authContext.atual();
        // REGRA: exige plano PLUS ativo ou conta INSTITUICAO
        boolean plusAtivo = monetizacaoService.temPlanoPlusAtivo(usuario.id());
        if (!plusAtivo && usuario.tipoConta() != TipoConta.INSTITUICAO) {
            throw new AcessoNegadoException(
                    "Impulsionar exige plano PLUS ativo ou conta INSTITUICAO.");
        }

        Publicacao pub = monetizacaoService.buscarPublicacao(publicacao);
        // REGRA: apenas o autor pode impulsionar a própria publicação
        if (!pub.getIdUsuario().equals(usuario.id())) {
            throw new AcessoNegadoException("Apenas o autor pode impulsionar a publicacao.");
        }
        // REGRA: publicação já impulsionada não pode ser reimpulsionada
        if (monetizacaoService.jaImpulsionada(publicacao)) {
            throw new RegraNegocioException("Publicacao ja esta impulsionada.");
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(monetizacaoService.salvarImpulsionamento(publicacao));
    }

    @GetMapping("/impulsionamentos")
    public List<Impulsionamento> impulsionamentos() {
        return monetizacaoService.ativos();
    }

    @PatchMapping("/impulsionamentos/{id}/encerrar")
    public Impulsionamento encerrar(@PathVariable Long id) {
        Impulsionamento imp = monetizacaoService.buscarImpulsionamento(id);
        Publicacao pub = monetizacaoService.publicacaoDoImpulsionamento(imp);
        // REGRA: apenas o autor ou administrador pode encerrar
        if (!monetizacaoService.souAutorOuAdmin(pub)) {
            throw new AcessoNegadoException("Apenas o autor ou administrador pode encerrar.");
        }
        return monetizacaoService.encerrar(imp);
    }
}
