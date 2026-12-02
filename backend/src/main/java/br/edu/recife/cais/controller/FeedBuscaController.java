package br.edu.recife.cais.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.exception.RegraNegocioException;
import br.edu.recife.cais.model.Demanda;
import br.edu.recife.cais.model.Publicacao;
import br.edu.recife.cais.model.enums.StatusDemanda;
import br.edu.recife.cais.model.enums.TipoConta;
import br.edu.recife.cais.model.enums.TipoConteudo;
import br.edu.recife.cais.model.enums.TipoDemanda;
import br.edu.recife.cais.security.AuthContext;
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

/**
 * Feed segmentado, busca e demandas (Estórias 3–5).
 * Regras de papel, moderação e status são aplicadas NESTE controller.
 */
@Tag(name = "Feed, Busca e Demandas", description = "Publicacoes no feed segmentado, busca filtrada e cadastro de demandas")
@RestController
@RequestMapping("/api")
public class FeedBuscaController {

    private final PublicacaoService publicacaoService;
    private final DemandaService demandaService;
    private final BuscaService buscaService;
    private final AuthContext authContext;

    public FeedBuscaController(PublicacaoService publicacaoService,
                               DemandaService demandaService, BuscaService buscaService,
                               AuthContext authContext) {
        this.publicacaoService = publicacaoService;
        this.demandaService = demandaService;
        this.buscaService = buscaService;
        this.authContext = authContext;
    }

    @io.swagger.v3.oas.annotations.media.Schema(description = "DTO da API")
    public record PublicarRequest(
            @NotNull TipoConteudo tipoConteudo,
            @NotBlank @jakarta.validation.constraints.Size(max = 200) String titulo,
            @NotBlank @jakarta.validation.constraints.Size(max = 4000) String conteudo) {
    }

    @io.swagger.v3.oas.annotations.media.Schema(description = "DTO da API")
    public record CriarDemandaRequest(
            @NotNull TipoDemanda tipoDemanda,
            @NotBlank @jakarta.validation.constraints.Size(max = 200) String titulo,
            @NotBlank @jakarta.validation.constraints.Size(max = 4000) String descricao,
            @NotBlank @jakarta.validation.constraints.Size(max = 120) String areaConhecimento,
            Set<String> tagsOds) {
    }

    // ---------- Feed segmentado (Estória 3) ----------

    @Operation(summary = "Publicar conteudo no feed")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso criado"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PostMapping("/publicacoes")
    public ResponseEntity<Publicacao> publicar(
            @RequestBody @jakarta.validation.Valid PublicarRequest req) {
        var usuario = authContext.atual();

        // REGRA: papel da conta deve ser compatível com a seção do feed
        if (!publicacaoService.podePublicar(req.tipoConteudo(), usuario.tipoConta())) {
            Publicacao tmp = new Publicacao(usuario.id(), req.tipoConteudo(),
                    req.titulo(), req.conteudo());
            throw new AcessoNegadoException(
                    "Conta " + usuario.tipoConta() + " nao pode publicar na secao "
                    + tmp.getSecaoFeed() + ".");
        }

        // REGRA: moderação automática por IA simulada (spam → SINALIZADO)
        Publicacao publicacao = new Publicacao(usuario.id(), req.tipoConteudo(),
                req.titulo(), req.conteudo());
        publicacaoService.aplicarModeracaoIa(publicacao, req.titulo(), req.conteudo());

        Publicacao salva = publicacaoService.salvar(publicacao);
        return ResponseEntity.status(HttpStatus.CREATED).body(salva);
    }

    @Operation(summary = "Listar feed de publicacoes aprovadas")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/feed")
    public List<Publicacao> feed(@RequestParam(required = false) TipoConteudo secao) {
        if (secao != null) {
            return publicacaoService.porSecao(secao);
        }
        return publicacaoService.aprovadas();
    }

    @Operation(summary = "Listar feed por secao")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/feed/{secao}")
    public List<Publicacao> feedPorSecao(@PathVariable TipoConteudo secao) {
        return publicacaoService.porSecao(secao);
    }

    @Operation(summary = "Consultar publicacao")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/publicacoes/{id}")
    public Publicacao buscarPublicacao(@PathVariable Long id) {
        return publicacaoService.consultar(id);
    }

    @Operation(summary = "Remover publicacao (autor ou ADMIN)")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Sem conteudo"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @DeleteMapping("/publicacoes/{id}")
    public ResponseEntity<Void> removerPublicacao(@PathVariable Long id) {
        Publicacao publicacao = publicacaoService.buscar(id);
        // REGRA: apenas o autor ou administrador remove a publicação
        if (!publicacaoService.souAutorOuAdmin(publicacao)) {
            throw new AcessoNegadoException(
                    "Apenas o autor ou administrador pode remover a publicacao.");
        }
        publicacaoService.excluir(publicacao);
        return ResponseEntity.noContent().build();
    }

    // ---------- Busca e filtros (Estória 4) ----------

    @Operation(summary = "Buscar projetos, perfis e publicacoes com filtros")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/busca")
    public BuscaService.ResultadoBusca busca(
            @RequestParam(required = false) String termo,
            @RequestParam(required = false) String ods,
            @RequestParam(required = false) String area,
            @RequestParam(required = false) String instituicao,
            @RequestParam(required = false) String tipo) {
        // REGRA: busca exige ao menos um critério
        if ((termo == null || termo.isBlank())
                && (ods == null || ods.isBlank())
                && (area == null || area.isBlank())
                && (instituicao == null || instituicao.isBlank())
                && (tipo == null || tipo.isBlank())) {
            throw new RegraNegocioException(
                    "Informe ao menos um criterio de busca (termo, ODS, area, instituicao ou tipo).");
        }
        return buscaService.buscar(termo, ods, area, instituicao, tipo);
    }

    // ---------- Demandas (Estória 5) ----------

    @Operation(summary = "Criar demanda (EMPRESA/GOVERNO)")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso criado"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PostMapping("/demandas")
    public ResponseEntity<Demanda> criarDemanda(
            @RequestBody @jakarta.validation.Valid CriarDemandaRequest req) {
        var usuario = authContext.atual();

        // REGRA: apenas EMPRESA ou GOVERNO cadastram demandas
        if (usuario.tipoConta() != TipoConta.EMPRESA && usuario.tipoConta() != TipoConta.GOVERNO) {
            throw new AcessoNegadoException(
                    "Apenas contas EMPRESA ou GOVERNO podem cadastrar demandas.");
        }
        // REGRA: título e descrição são obrigatórios
        if (!demandaService.tituloValido(req.titulo())) {
            throw new RegraNegocioException("Titulo da demanda e obrigatorio.");
        }
        if (!demandaService.descricaoValida(req.descricao())) {
            throw new RegraNegocioException("Descricao da demanda e obrigatoria.");
        }

        Demanda demanda = new Demanda(usuario.id(), req.tipoDemanda(), req.titulo(),
                req.descricao(), req.areaConhecimento());
        // REGRA: tags ODS sugeridas pela IA simulada + tags do usuário
        demandaService.aplicarTagsIa(demanda, req.descricao(), req.areaConhecimento());
        if (req.tagsOds() != null) {
            req.tagsOds().forEach(demanda::adicionarOds);
        }

        Demanda salva = demandaService.salvar(demanda);
        return ResponseEntity.status(HttpStatus.CREATED).body(salva);
    }

    @Operation(summary = "Listar demandas por status")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/demandas")
    public List<Demanda> demandas(@RequestParam(required = false) StatusDemanda status) {
        return demandaService.porStatus(status);
    }

    @Operation(summary = "Consultar demanda")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/demandas/{id}")
    public Demanda buscarDemanda(@PathVariable Long id) {
        return demandaService.buscar(id);
    }

    @Operation(summary = "Alterar status da demanda (dono)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PatchMapping("/demandas/{id}/status")
    public Demanda statusDemanda(@PathVariable Long id, @RequestParam StatusDemanda status) {
        Demanda demanda = demandaService.buscar(id);
        // REGRA: apenas o dono da demanda altera o status
        if (!demandaService.souDono(demanda)) {
            throw new AcessoNegadoException("Apenas o dono da demanda pode altera-la.");
        }
        demanda.setStatus(status);
        return demandaService.salvar(demanda);
    }
}
