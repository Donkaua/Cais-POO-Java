package br.edu.recife.cais.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Administracao, Moderacao e Monetizacao", description = "KPIs, fila de moderacao, planos e impulsionamento")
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

    @Operation(summary = "Recalcular KPIs institucionais")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso criado"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PostMapping("/admin/kpis/recalcular")
    public List<Kpi> recalcularKpis() {
        return kpiService.recalcular();
    }

    @Operation(summary = "Consultar KPIs (ADMIN)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/admin/kpis")
    public List<Kpi> kpis(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(required = false) String segmento) {
        return kpiService.consultar(inicio, fim, segmento);
    }

    // ---------- Moderação e governança (Estória 10) ----------

    @Operation(summary = "Fila de moderacao (ADMIN)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/moderacao/fila")
    public List<Publicacao> fila() {
        // REGRA: moderação restrita ao Comitê (ADMIN)
        moderacaoService.verificarComite();
        return moderacaoService.filaPendente();
    }

    @Operation(summary = "Proximo da fila de moderacao")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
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

    @io.swagger.v3.oas.annotations.media.Schema(description = "DTO da API")
    public record DecisaoRequest(DecisaoModeracao decisao, String observacao) {
    }

    @Operation(summary = "Decidir moderacao humana")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso criado"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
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

    @Operation(summary = "Moderar com IA simulada")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso criado"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PostMapping("/moderacao/{idPublicacao}/ia")
    public LogModeracao moderarComIa(@PathVariable Long idPublicacao) {
        // REGRA: moderação restrita ao Comitê (ADMIN)
        moderacaoService.verificarComite();
        return moderacaoService.moderarComIa(idPublicacao);
    }

    @Operation(summary = "Trilha de auditoria de moderacao")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/moderacao/auditoria")
    public List<LogModeracao> auditoria(@RequestParam(required = false) Long conteudo) {
        // REGRA: auditoria restrita ao Comitê (ADMIN)
        moderacaoService.verificarComite();
        return moderacaoService.auditoria(conteudo);
    }

    // ---------- Monetização (Estória 11) ----------

    @io.swagger.v3.oas.annotations.media.Schema(description = "DTO da API")
    public record PlanoRequest(TipoPlano tipo) {
    }

    @Operation(summary = "Contratar plano de assinatura")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso criado"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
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

    @Operation(summary = "Listar planos do usuario")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/planos")
    public List<PlanoAssinatura> meusPlanos() {
        return monetizacaoService.meusPlanos();
    }

    @Operation(summary = "Cancelar plano (assinante)")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Sem conteudo"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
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

    @Operation(summary = "Impulsionar publicacao (PLUS/INSTITUICAO)")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso criado"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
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

    @Operation(summary = "Listar impulsionamentos ativos")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/impulsionamentos")
    public List<Impulsionamento> impulsionamentos() {
        return monetizacaoService.ativos();
    }

    @Operation(summary = "Encerrar impulsionamento (autor/ADMIN)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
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
