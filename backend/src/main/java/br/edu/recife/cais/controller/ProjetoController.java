package br.edu.recife.cais.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.exception.RegraNegocioException;
import br.edu.recife.cais.model.Projeto;
import br.edu.recife.cais.model.dto.ProjetoResposta;
import br.edu.recife.cais.security.AuthContext;
import br.edu.recife.cais.service.ContatoService;
import br.edu.recife.cais.service.ProjetoService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

/**
 * CRUD e fluxos de projeto (Estória 2).
 * Regras de dono/publicação/NDA são aplicadas NESTE controller.
 */
@Tag(name = "Projetos", description = "CRUD de projetos, publicacao e detalhes protegidos por NDA")
@RestController
@RequestMapping("/api/projetos")
public class ProjetoController {

    private final ProjetoService projetoService;
    private final ContatoService contatoService;
    private final AuthContext authContext;

    public ProjetoController(ProjetoService projetoService, ContatoService contatoService,
                             AuthContext authContext) {
        this.projetoService = projetoService;
        this.contatoService = contatoService;
        this.authContext = authContext;
    }

    @io.swagger.v3.oas.annotations.media.Schema(description = "DTO da API")
    public record CriarProjetoRequest(
            @NotBlank @jakarta.validation.constraints.Size(max = 200) String titulo,
            @NotBlank @jakarta.validation.constraints.Size(max = 4000) String resumoAcademico,
            @NotBlank @jakarta.validation.constraints.Size(max = 120) String areaConhecimento,
            Set<String> tagsOds) {
    }

    @Operation(summary = "Criar projeto de pesquisa")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso criado"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PostMapping
    public ResponseEntity<Projeto> criar(
            @RequestBody @jakarta.validation.Valid CriarProjetoRequest req) {
        Projeto projeto = projetoService.criar(req.titulo(), req.resumoAcademico(),
                req.areaConhecimento(), req.tagsOds());
        return ResponseEntity.status(HttpStatus.CREATED).body(projeto);
    }

    @Operation(summary = "Consultar projeto visivel")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/{id}")
    public Projeto buscar(@PathVariable Long id) {
        return projetoService.consultar(id);
    }

    @Operation(summary = "Listar projetos publicados")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping
    public java.util.List<Projeto> listarPublicados() {
        return projetoService.publicados();
    }

    @Operation(summary = "Ver detalhes tecnicos (NDA)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/{id}/detalhes")
    public ProjetoResposta detalhesProtegidos(@PathVariable Long id) {
        // REGRA: detalhes técnicos exigem autor ou NDA bilateral assinado
        Long visitante = authContext.idAtual();
        if (!contatoService.autorizadoDetalhes(id, visitante)) {
            throw new AcessoNegadoException(
                    "Detalhes exigem NDA assinado pelas duas partes do projeto.");
        }
        return contatoService.detalhesAutorizados(id);
    }

    @io.swagger.v3.oas.annotations.media.Schema(description = "DTO da API")
    public record DetalhesRequest(@jakarta.validation.constraints.Size(max = 4000) String detalhesTecnicos) {}

    @Operation(summary = "Atualizar detalhes tecnicos (dono)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PutMapping("/{id}/detalhes")
    public Projeto atualizarDetalhes(@PathVariable Long id,
            @RequestBody @jakarta.validation.Valid DetalhesRequest req) {
        Projeto projeto = projetoService.buscar(id);
        // REGRA: apenas o autor pode alterar detalhes
        projetoService.exigirDono(projeto);
        // REGRA: detalhes técnicos limitados a 4000 caracteres
        if (req.detalhesTecnicos() != null && req.detalhesTecnicos().length() > 4000) {
            throw new IllegalArgumentException("Detalhes excedem 4000 caracteres.");
        }
        return projetoService.atualizarDetalhes(id, req.detalhesTecnicos());
    }

    @Operation(summary = "Atualizar projeto (dono)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PutMapping("/{id}")
    public Projeto atualizar(@PathVariable Long id,
            @RequestBody @jakarta.validation.Valid CriarProjetoRequest req) {
        Projeto projeto = projetoService.buscar(id);
        // REGRA: apenas o autor pode alterar o projeto
        projetoService.exigirDono(projeto);
        return projetoService.atualizar(id, req.titulo(), req.resumoAcademico(),
                req.areaConhecimento(), req.tagsOds());
    }

    @Operation(summary = "Atualizar tags ODS (dono)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PutMapping("/{id}/tags")
    public Projeto atualizarTags(@PathVariable Long id, @RequestBody Set<String> tags) {
        Projeto projeto = projetoService.buscar(id);
        // REGRA: apenas o autor pode alterar tags ODS
        projetoService.exigirDono(projeto);
        return projetoService.atualizarTags(id, tags);
    }

    @Operation(summary = "Publicar projeto (dono)")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso criado"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PostMapping("/{id}/publicar")
    public Projeto publicar(@PathVariable Long id) {
        Projeto projeto = projetoService.buscar(id);
        // REGRA: apenas o autor pode publicar
        projetoService.exigirDono(projeto);
        // REGRA: resumo acadêmico é obrigatório para publicar
        if (!projetoService.resumoPreenchido(projeto)) {
            throw new RegraNegocioException("Resumo academico obrigatorio para publicar.");
        }
        projeto.setStatusPublicacao(br.edu.recife.cais.model.enums.StatusPublicacao.PUBLICADO);
        return projetoService.salvar(projeto);
    }

    @Operation(summary = "Listar projetos por perfil")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/perfil/{idPerfil}")
    public java.util.List<Projeto> porPerfil(@PathVariable Long idPerfil) {
        return projetoService.porPerfil(idPerfil);
    }

    @Operation(summary = "Remover projeto (dono ou ADMIN)")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Sem conteudo"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        Projeto projeto = projetoService.buscar(id);
        // REGRA: apenas o dono ou administrador pode remover
        if (!projetoService.souDonoOuAdmin(projeto)) {
            throw new AcessoNegadoException("Apenas o dono ou administrador pode remover o projeto.");
        }
        projetoService.remover(projeto);
        return ResponseEntity.noContent().build();
    }
}
