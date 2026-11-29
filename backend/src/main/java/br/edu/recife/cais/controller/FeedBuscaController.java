package br.edu.recife.cais.controller;

import br.edu.recife.cais.model.Demanda;
import br.edu.recife.cais.model.Publicacao;
import br.edu.recife.cais.model.enums.StatusDemanda;
import br.edu.recife.cais.model.enums.TipoConteudo;
import br.edu.recife.cais.model.enums.TipoDemanda;
import br.edu.recife.cais.service.BuscaService;
import br.edu.recife.cais.service.DemandaService;
import br.edu.recife.cais.service.PublicacaoService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api")
public class FeedBuscaController {

    private final PublicacaoService publicacaoService;
    private final DemandaService demandaService;
    private final BuscaService buscaService;

    public FeedBuscaController(PublicacaoService publicacaoService,
                               DemandaService demandaService, BuscaService buscaService) {
        this.publicacaoService = publicacaoService;
        this.demandaService = demandaService;
        this.buscaService = buscaService;
    }

    public record PublicarRequest(
            @NotNull TipoConteudo tipoConteudo,
            @NotBlank @jakarta.validation.constraints.Size(max = 200) String titulo,
            @NotBlank @jakarta.validation.constraints.Size(max = 4000) String conteudo) {
    }

    public record CriarDemandaRequest(
            @NotNull TipoDemanda tipoDemanda,
            @NotBlank @jakarta.validation.constraints.Size(max = 200) String titulo,
            @NotBlank @jakarta.validation.constraints.Size(max = 4000) String descricao,
            @NotBlank @jakarta.validation.constraints.Size(max = 120) String areaConhecimento,
            Set<String> tagsOds) {
    }

    // ---------- Feed segmentado (Estória 3) ----------

    @PostMapping("/publicacoes")
    public ResponseEntity<Publicacao> publicar(
            @RequestBody @jakarta.validation.Valid PublicarRequest req) {
        Publicacao p = publicacaoService.publicar(req.tipoConteudo(), req.titulo(), req.conteudo());
        return ResponseEntity.status(HttpStatus.CREATED).body(p);
    }

    @GetMapping("/feed")
    public List<Publicacao> feed(@RequestParam(required = false) TipoConteudo secao) {
        if (secao != null) {
            return publicacaoService.porSecao(secao);
        }
        return publicacaoService.aprovadas();
    }

    @GetMapping("/feed/{secao}")
    public List<Publicacao> feedPorSecao(@PathVariable TipoConteudo secao) {
        return publicacaoService.porSecao(secao);
    }

    @GetMapping("/publicacoes/{id}")
    public Publicacao buscarPublicacao(@PathVariable Long id) {
        return publicacaoService.consultar(id);
    }

    @DeleteMapping("/publicacoes/{id}")
    public ResponseEntity<Void> removerPublicacao(@PathVariable Long id) {
        publicacaoService.remover(id);
        return ResponseEntity.noContent().build();
    }

    // ---------- Busca e filtros (Estória 4) ----------

    @GetMapping("/busca")
    public BuscaService.ResultadoBusca busca(
            @RequestParam(required = false) String termo,
            @RequestParam(required = false) String ods,
            @RequestParam(required = false) String area,
            @RequestParam(required = false) String instituicao,
            @RequestParam(required = false) String tipo) {
        return buscaService.buscar(termo, ods, area, instituicao, tipo);
    }

    // ---------- Demandas (Estória 5) ----------

    @PostMapping("/demandas")
    public ResponseEntity<Demanda> criarDemanda(
            @RequestBody @jakarta.validation.Valid CriarDemandaRequest req) {
        Demanda d = demandaService.criar(req.tipoDemanda(), req.titulo(), req.descricao(),
                req.areaConhecimento(), req.tagsOds());
        return ResponseEntity.status(HttpStatus.CREATED).body(d);
    }

    @GetMapping("/demandas")
    public List<Demanda> demandas(@RequestParam(required = false) StatusDemanda status) {
        return demandaService.porStatus(status);
    }

    @GetMapping("/demandas/{id}")
    public Demanda buscarDemanda(@PathVariable Long id) {
        return demandaService.buscar(id);
    }

    @PatchMapping("/demandas/{id}/status")
    public Demanda statusDemanda(@PathVariable Long id, @RequestParam StatusDemanda status) {
        return demandaService.alterarStatus(id, status);
    }
}
