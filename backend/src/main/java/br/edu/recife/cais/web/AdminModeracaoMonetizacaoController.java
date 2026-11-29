package br.edu.recife.cais.web;

import br.edu.recife.cais.domain.Impulsionamento;
import br.edu.recife.cais.domain.Kpi;
import br.edu.recife.cais.domain.LogModeracao;
import br.edu.recife.cais.domain.PlanoAssinatura;
import br.edu.recife.cais.domain.Publicacao;
import br.edu.recife.cais.domain.enums.DecisaoModeracao;
import br.edu.recife.cais.domain.enums.TipoPlano;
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
 */
@RestController
@RequestMapping("/api")
public class AdminModeracaoMonetizacaoController {

    private final KpiService kpiService;
    private final ModeracaoService moderacaoService;
    private final MonetizacaoService monetizacaoService;
    private final br.edu.recife.cais.service.PublicacaoService publicacaoService;

    public AdminModeracaoMonetizacaoController(KpiService kpiService,
                                               ModeracaoService moderacaoService,
                                               MonetizacaoService monetizacaoService,
                                               br.edu.recife.cais.service.PublicacaoService publicacaoService) {
        this.kpiService = kpiService;
        this.moderacaoService = moderacaoService;
        this.monetizacaoService = monetizacaoService;
        this.publicacaoService = publicacaoService;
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
        return moderacaoService.filaPendente();
    }

    @GetMapping("/moderacao/proximo")
    public ResponseEntity<Publicacao> proximo() {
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
        LogModeracao log = moderacaoService.decidir(idPublicacao, req.decisao(), req.observacao());
        moderacaoService.removerDaFila();
        return log;
    }

    @PostMapping("/moderacao/{idPublicacao}/ia")
    public LogModeracao moderarComIa(@PathVariable Long idPublicacao) {
        return moderacaoService.moderarComIa(idPublicacao);
    }

    @GetMapping("/moderacao/auditoria")
    public List<LogModeracao> auditoria(@RequestParam(required = false) Long conteudo) {
        return moderacaoService.auditoria(conteudo);
    }

    // ---------- Monetização (Estória 11) ----------

    public record PlanoRequest(TipoPlano tipo) {
    }

    @PostMapping("/planos")
    public ResponseEntity<PlanoAssinatura> contratar(@RequestBody PlanoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(monetizacaoService.contratar(req.tipo()));
    }

    @GetMapping("/planos")
    public List<PlanoAssinatura> meusPlanos() {
        return monetizacaoService.meusPlanos();
    }

    @DeleteMapping("/planos/{id}")
    public ResponseEntity<Void> cancelarPlano(@PathVariable Long id) {
        monetizacaoService.cancelar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/impulsionamentos")
    public ResponseEntity<Impulsionamento> impulsionar(@RequestParam Long publicacao) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(monetizacaoService.impulsionar(publicacao));
    }

    @GetMapping("/impulsionamentos")
    public List<Impulsionamento> impulsionamentos() {
        return monetizacaoService.ativos();
    }

    @PatchMapping("/impulsionamentos/{id}/encerrar")
    public Impulsionamento encerrar(@PathVariable Long id) {
        return monetizacaoService.encerrarImpulsionamento(id);
    }
}
