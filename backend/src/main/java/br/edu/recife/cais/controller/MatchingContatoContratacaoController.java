package br.edu.recife.cais.controller;

import br.edu.recife.cais.model.Contato;
import br.edu.recife.cais.model.Contratacao;
import br.edu.recife.cais.model.Match;
import br.edu.recife.cais.model.Nda;
import br.edu.recife.cais.model.enums.StatusNda;
import br.edu.recife.cais.model.enums.TipoOportunidade;
import br.edu.recife.cais.security.AuthContext;
import br.edu.recife.cais.service.ContatoService;
import br.edu.recife.cais.service.ContratacaoService;
import br.edu.recife.cais.service.MatchingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class MatchingContatoContratacaoController {

    private final MatchingService matchingService;
    private final ContatoService contatoService;
    private final ContratacaoService contratacaoService;
    private final AuthContext authContext;

    public MatchingContatoContratacaoController(MatchingService matchingService,
                                                ContatoService contatoService,
                                                ContratacaoService contratacaoService,
                                                AuthContext authContext) {
        this.matchingService = matchingService;
        this.contatoService = contatoService;
        this.contratacaoService = contratacaoService;
        this.authContext = authContext;
    }

    // ---------- Matches (Estória 6) ----------

    @PostMapping("/demandas/{idDemanda}/matches")
    public List<Match> gerarMatches(@PathVariable Long idDemanda) {
        return matchingService.gerarMatches(idDemanda);
    }

    @GetMapping("/demandas/{idDemanda}/matches")
    public List<Match> listarMatches(@PathVariable Long idDemanda) {
        return matchingService.porDemanda(idDemanda);
    }

    @GetMapping("/matches/{id}")
    public Match buscarMatch(@PathVariable Long id) {
        return matchingService.buscar(id);
    }

    // ---------- Contato e NDA (Estória 7) ----------

    public record ContatoRequest(Long idDestino, Long idMatch, boolean exigeNda) {
    }

    @PostMapping("/contatos")
    public ResponseEntity<Contato> solicitarContato(@RequestBody ContatoRequest req) {
        Contato contato = contatoService.solicitar(req.idDestino(), req.idMatch(), req.exigeNda());
        return ResponseEntity.status(HttpStatus.CREATED).body(contato);
    }

    @GetMapping("/contatos")
    public List<Contato> meusContatos() {
        return contatoService.doUsuario(authContext.idAtual());
    }

    @GetMapping("/contatos/{id}")
    public Contato buscarContato(@PathVariable Long id) {
        return contatoService.buscar(id);
    }

    @PostMapping("/contatos/{id}/nda")
    public Nda assinarNda(@PathVariable Long id) {
        return contatoService.assinar(id);
    }

    @GetMapping("/contatos/{id}/nda")
    public ResponseEntity<Nda> statusNda(@PathVariable Long id) {
        Contato contato = contatoService.buscar(id);
        if (contato.getStatusNda() == StatusNda.NAO_EXIGIDO) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(contatoService.buscarNda(id));
    }

    // ---------- Contratação (Estória 8) ----------

    public record ContratacaoRequest(Long idMatch, TipoOportunidade tipo) {
    }

    @PostMapping("/contratacoes")
    public ResponseEntity<Contratacao> abrir(@RequestBody ContratacaoRequest req) {
        Contratacao c = contratacaoService.abrir(req.idMatch(), req.tipo());
        return ResponseEntity.status(HttpStatus.CREATED).body(c);
    }

    @GetMapping("/contratacoes/{id}")
    public Contratacao buscarContratacao(@PathVariable Long id) {
        return contratacaoService.buscar(id);
    }

    @GetMapping("/matches/{idMatch}/contratacoes")
    public List<Contratacao> porMatch(@PathVariable Long idMatch) {
        return contratacaoService.porMatch(idMatch);
    }

    @PostMapping("/contratacoes/{id}/candidatar")
    public Contratacao candidatar(@PathVariable Long id) {
        return contratacaoService.candidatar(id);
    }

    @PatchMapping("/contratacoes/{id}/desfecho")
    public Contratacao desfecho(@PathVariable Long id, @RequestParam String valor) {
        return contratacaoService.registrarDesfecho(id, valor);
    }
}
