package br.edu.recife.cais.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.exception.ConflitoException;
import br.edu.recife.cais.exception.RegraNegocioException;
import br.edu.recife.cais.model.Contato;
import br.edu.recife.cais.model.Contratacao;
import br.edu.recife.cais.model.Match;
import br.edu.recife.cais.model.Nda;
import br.edu.recife.cais.model.enums.StatusContratacao;
import br.edu.recife.cais.model.enums.StatusNda;
import br.edu.recife.cais.model.enums.TipoConta;
import br.edu.recife.cais.model.enums.TipoOportunidade;
import br.edu.recife.cais.security.AuthContext;
import br.edu.recife.cais.service.ContatoService;
import br.edu.recife.cais.service.ContratacaoService;
import br.edu.recife.cais.service.MatchingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Fluxos de matching, contato/NDA e contratação (Estórias 6–8).
 * As regras de negócio do fluxo são aplicadas NESTE controller;
 * os services respondem pela persistência (@Transactional).
 */
@Tag(name = "Matching, Contato e Contratacao", description = "Geracao de matches, contato com NDA e fluxo de contratacao")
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

    @Operation(summary = "Gerar matches para uma demanda ativa")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso criado"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PostMapping("/demandas/{idDemanda}/matches")
    public List<Match> gerarMatches(@PathVariable Long idDemanda) {
        // REGRA: só o dono pode gerar matches e a demanda precisa estar ATIVA
        if (!matchingService.demandaAtiva(idDemanda)) {
            throw new ConflitoException("Demanda precisa estar ativa.");
        }
        return matchingService.gerarMatches(idDemanda);
    }

    @Operation(summary = "Listar matches da demanda")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/demandas/{idDemanda}/matches")
    public List<Match> listarMatches(@PathVariable Long idDemanda) {
        return matchingService.porDemanda(idDemanda);
    }

    @Operation(summary = "Consultar match")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/matches/{id}")
    public Match buscarMatch(@PathVariable Long id) {
        return matchingService.buscar(id);
    }

    // ---------- Contato e NDA (Estória 7) ----------

    @io.swagger.v3.oas.annotations.media.Schema(description = "DTO da API")
    public record ContatoRequest(Long idDestino, Long idMatch, boolean exigeNda) {
    }

    @Operation(summary = "Solicitar contato (opcional NDA)")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso criado"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PostMapping("/contatos")
    public ResponseEntity<Contato> solicitarContato(@RequestBody ContatoRequest req) {
        Long idOrigem = authContext.idAtual();

        // REGRA: destino é obrigatório e não pode ser o próprio usuário
        if (req.idDestino() == null) {
            throw new RegraNegocioException("Informe o usuario de destino do contato.");
        }
        if (idOrigem.equals(req.idDestino())) {
            throw new RegraNegocioException("Nao e possivel contatar a si mesmo.");
        }
        if (!contatoService.destinoExiste(req.idDestino())) {
            throw new br.edu.recife.cais.exception.RecursoNaoEncontradoException("Destino inexistente.");
        }

        boolean exigeNda = req.exigeNda();
        if (req.idMatch() != null) {
            // REGRA: contato por match deve envolver as partes do match
            if (!contatoService.partesDoMatch(req.idMatch(), idOrigem, req.idDestino())) {
                throw new AcessoNegadoException("Contato deve envolver as partes do match.");
            }
            // REGRA: match de projeto sempre exige NDA
            if (contatoService.match(req.idMatch()).getIdProjeto() != null) {
                exigeNda = true;
            }
        }

        Contato contato = new Contato(idOrigem, req.idDestino(), req.idMatch());
        Contato salvo = contatoService.salvarContato(contato, exigeNda);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @Operation(summary = "Listar contatos do usuario")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/contatos")
    public List<Contato> meusContatos() {
        return contatoService.doUsuario(authContext.idAtual());
    }

    @Operation(summary = "Consultar contato")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/contatos/{id}")
    public Contato buscarContato(@PathVariable Long id) {
        return contatoService.buscar(id);
    }

    @Operation(summary = "Assinar NDA do contato")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso criado"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PostMapping("/contatos/{id}/nda")
    public Nda assinarNda(@PathVariable Long id) {
        Contato contato = contatoService.buscarSemRegra(id);
        // REGRA: apenas as partes do contato podem assinar o NDA
        if (!contatoService.ehParteDoContato(id, authContext.idAtual())) {
            throw new AcessoNegadoException("Apenas as partes do contato podem assinar o NDA.");
        }
        return contatoService.assinarNda(contato, authContext.idAtual());
    }

    @Operation(summary = "Consultar status do NDA")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/contatos/{id}/nda")
    public ResponseEntity<Nda> statusNda(@PathVariable Long id) {
        Contato contato = contatoService.buscar(id);
        if (contato.getStatusNda() == StatusNda.NAO_EXIGIDO) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(contatoService.buscarNda(id));
    }

    // ---------- Contratação (Estória 8) ----------

    @io.swagger.v3.oas.annotations.media.Schema(description = "DTO da API")
    public record ContratacaoRequest(Long idMatch, TipoOportunidade tipo) {
    }

    @Operation(summary = "Abrir contratacao vinculada ao match")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso criado"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PostMapping("/contratacoes")
    public ResponseEntity<Contratacao> abrir(@RequestBody ContratacaoRequest req) {
        var usuario = authContext.atual();

        // REGRA: apenas EMPRESA, GOVERNO ou INSTITUICAO abrem contratação
        if (usuario.tipoConta() != TipoConta.EMPRESA
                && usuario.tipoConta() != TipoConta.GOVERNO
                && usuario.tipoConta() != TipoConta.INSTITUICAO) {
            throw new AcessoNegadoException(
                    "Apenas EMPRESA, GOVERNO ou INSTITUICAO podem abrir contratacoes.");
        }
        // REGRA: tipo de oportunidade é obrigatório
        if (req.tipo() == null) {
            throw new RegraNegocioException("Tipo de oportunidade e obrigatorio.");
        }

        // REGRA: match deve existir e o usuário deve ser dono da demanda
        Match match = matchingService.buscar(req.idMatch());
        if (!matchingService.souDonoDemanda(match)) {
            throw new AcessoNegadoException("Apenas o dono da demanda pode abrir contratacao.");
        }
        // REGRA: não pode haver contratação em andamento para o mesmo match
        if (contratacaoService.jaAberta(req.idMatch())) {
            throw new ConflitoException("Ja existe contratacao em andamento para este match.");
        }

        Contratacao salva = contratacaoService.salvar(new Contratacao(match.getId(), req.tipo()));
        return ResponseEntity.status(HttpStatus.CREATED).body(salva);
    }

    @Operation(summary = "Consultar contratacao")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/contratacoes/{id}")
    public Contratacao buscarContratacao(@PathVariable Long id) {
        return contratacaoService.buscar(id);
    }

    @Operation(summary = "Listar contratacoes do match")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/matches/{idMatch}/contratacoes")
    public List<Contratacao> porMatch(@PathVariable Long idMatch) {
        return contratacaoService.porMatch(idMatch);
    }

    @Operation(summary = "Candidatar-se a contratacao")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso criado"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PostMapping("/contratacoes/{id}/candidatar")
    public Contratacao candidatar(@PathVariable Long id) {
        Contratacao contratacao = contratacaoService.buscar(id);
        Match match = matchingService.buscar(contratacao.getIdMatch());

        // REGRA: apenas o candidato do match pode se candidatar
        if (!matchingService.souDonoCandidato(match)) {
            throw new AcessoNegadoException("Apenas o candidato pode se candidatar.");
        }
        // REGRA: match de projeto exige NDA assinado antes da negociação
        if (match.getIdProjeto() != null
                && !contratacaoService.ndaAssinadoParaMatch(match.getId())) {
            throw new ConflitoException("Assine o NDA antes de iniciar a negociacao.");
        }
        // REGRA: contratação deve estar aberta para candidaturas
        if (contratacao.getStatus() != StatusContratacao.ABERTA
                && contratacao.getStatus() != StatusContratacao.CANDIDATURA_ABERTA) {
            throw new ConflitoException("Contratacao nao aceita candidaturas neste status.");
        }

        return contratacaoService.gravarCandidatura(contratacao);
    }

    @Operation(summary = "Registrar desfecho da contratacao")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PatchMapping("/contratacoes/{id}/desfecho")
    public Contratacao desfecho(@PathVariable Long id, @RequestParam String valor) {
        Contratacao contratacao = contratacaoService.buscar(id);
        Match match = matchingService.buscar(contratacao.getIdMatch());

        // REGRA: apenas o dono da demanda registra o desfecho
        if (!matchingService.souDonoDemanda(match)) {
            throw new AcessoNegadoException("Apenas o dono da demanda registra o desfecho.");
        }
        // REGRA: contratação precisa estar em negociação
        if (contratacao.getStatus() != StatusContratacao.EM_NEGOCIACAO) {
            throw new ConflitoException("Contratacao precisa estar em negociacao.");
        }
        // REGRA: desfecho deve ser um valor válido do fluxo
        if (!List.of("PARCERIA", "PILOTO", "NEGOCIO_FECHADO", "SEM_INTERESSE").contains(valor)) {
            throw new IllegalArgumentException("Desfecho invalido: " + valor);
        }

        return contratacaoService.gravarDesfecho(contratacao, valor);
    }
}
