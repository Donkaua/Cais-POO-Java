package br.edu.recife.cais.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.exception.ConflitoException;
import br.edu.recife.cais.exception.RegraNegocioException;
import br.edu.recife.cais.model.PerfilPesquisador;
import br.edu.recife.cais.model.dto.PerfilResposta;
import br.edu.recife.cais.model.enums.Visibilidade;
import br.edu.recife.cais.security.AuthContext;
import br.edu.recife.cais.service.PerfilService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

/**
 * Perfil do pesquisador (Estória 1).
 * Regras de dono, papel PESQUISADOR e resumo são aplicadas NESTE controller.
 */
@Tag(name = "Perfis", description = "Perfil do pesquisador, resumo revisado e visibilidade")
@RestController
@RequestMapping("/api/perfis")
public class PerfilController {

    private final PerfilService perfilService;
    private final AuthContext authContext;

    public PerfilController(PerfilService perfilService, AuthContext authContext) {
        this.perfilService = perfilService;
        this.authContext = authContext;
    }

    @io.swagger.v3.oas.annotations.media.Schema(description = "DTO da API")
    public record CriarPerfilRequest(
            @NotBlank @jakarta.validation.constraints.Size(max = 150) String instituicao,
            @NotBlank @jakarta.validation.constraints.Size(max = 120) String areaConhecimento,
            @jakarta.validation.constraints.Size(max = 255) String linkLattes, Set<String> tagsOds) {
    }

    @io.swagger.v3.oas.annotations.media.Schema(description = "DTO da API")
    public record VisibilidadeRequest(Visibilidade resumo, Visibilidade contato, Visibilidade producao) {
    }

    @Operation(summary = "Criar perfil de pesquisador")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso criado"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PostMapping
    public ResponseEntity<PerfilPesquisador> criar(
            @RequestBody @jakarta.validation.Valid CriarPerfilRequest req) {
        Long idUsuario = authContext.idAtual();

        // REGRA: apenas contas PESQUISADOR criam perfil de pesquisador
        if (!perfilService.ehPesquisador(idUsuario)) {
            throw new AcessoNegadoException(
                    "Apenas contas PESQUISADOR podem criar perfil de pesquisador.");
        }
        // REGRA: um usuário só pode ter um perfil
        if (perfilService.usuarioJaTemPerfil(idUsuario)) {
            throw new ConflitoException("Este usuario ja possui perfil de pesquisador.");
        }

        PerfilPesquisador perfil = perfilService.criar(
                idUsuario, req.instituicao(), req.areaConhecimento(), req.linkLattes(), req.tagsOds());
        return ResponseEntity.status(HttpStatus.CREATED).body(perfil);
    }

    @Operation(summary = "Visualizar perfil com visibilidade")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/{id}")
    public PerfilResposta ver(@PathVariable Long id) {
        return PerfilResposta.de(perfilService.buscar(id), authContext.opcional());
    }

    @io.swagger.v3.oas.annotations.media.Schema(description = "DTO da API")
    public record AtualizarPerfilRequest(
            @NotBlank @jakarta.validation.constraints.Size(max = 150) String instituicao,
            @NotBlank @jakarta.validation.constraints.Size(max = 120) String areaConhecimento,
            @jakarta.validation.constraints.Size(max = 255) String linkLattes,
            @jakarta.validation.constraints.NotEmpty Set<String> tagsOds) {}

    @Operation(summary = "Atualizar dados do perfil (dono)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PutMapping("/{id}")
    public PerfilPesquisador atualizar(@PathVariable Long id,
            @RequestBody @jakarta.validation.Valid AtualizarPerfilRequest req) {
        Long idUsuario = authContext.idAtual();
        PerfilPesquisador perfil = perfilService.buscar(id);
        // REGRA: apenas o dono pode alterar o perfil
        if (!perfilService.souDono(perfil, idUsuario)) {
            throw new AcessoNegadoException("Apenas o dono do perfil pode altera-lo.");
        }
        // REGRA: instituição e área são obrigatórias
        if (req.instituicao() == null || req.instituicao().isBlank()
                || req.areaConhecimento() == null || req.areaConhecimento().isBlank()) {
            throw new IllegalArgumentException("Instituicao e area sao obrigatorias.");
        }
        return perfilService.atualizarDados(id, idUsuario, req.instituicao(),
                req.areaConhecimento(), req.linkLattes(), req.tagsOds());
    }

    @Operation(summary = "Atualizar resumo publico (dono)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PutMapping("/{id}/resumo")
    public PerfilPesquisador atualizarResumo(@PathVariable Long id, @RequestBody String novoResumo) {
        Long idUsuario = authContext.idAtual();
        PerfilPesquisador perfil = perfilService.buscar(id);
        // REGRA: apenas o dono pode alterar o resumo
        if (!perfilService.souDono(perfil, idUsuario)) {
            throw new AcessoNegadoException("Apenas o dono do perfil pode altera-lo.");
        }
        // REGRA: resumo não pode ser vazio e respeita 2000 caracteres
        if (!perfilService.resumoValido(novoResumo)) {
            throw new RegraNegocioException("O resumo nao pode ser vazio.");
        }
        return perfilService.atualizarResumo(id, idUsuario, novoResumo);
    }

    @Operation(summary = "Aprovar resumo sugerido pela IA")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PostMapping("/{id}/resumo/aprovar")
    public PerfilPesquisador aprovarResumoIa(@PathVariable Long id) {
        Long idUsuario = authContext.idAtual();
        PerfilPesquisador perfil = perfilService.buscar(id);
        // REGRA: apenas o dono pode aprovar o resumo sugerido pela IA
        if (!perfilService.souDono(perfil, idUsuario)) {
            throw new AcessoNegadoException("Apenas o dono do perfil pode altera-lo.");
        }
        // REGRA: só aprova se houver resumo sugerido pela IA
        if (!perfilService.temResumoSugeridoIa(perfil)) {
            throw new RegraNegocioException("Nao ha resumo sugerido pela IA para aprovar.");
        }
        return perfilService.aprovarResumoIa(id, idUsuario);
    }

    @Operation(summary = "Alterar visibilidade campo a campo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PatchMapping("/{id}/visibilidade")
    public PerfilPesquisador visibilidade(@PathVariable Long id,
                                          @RequestBody VisibilidadeRequest req) {
        Long idUsuario = authContext.idAtual();
        PerfilPesquisador perfil = perfilService.buscar(id);
        // REGRA: apenas o dono altera a visibilidade campo a campo
        if (!perfilService.souDono(perfil, idUsuario)) {
            throw new AcessoNegadoException("Apenas o dono do perfil pode altera-lo.");
        }
        return perfilService.atualizarVisibilidade(id, idUsuario,
                req.resumo(), req.contato(), req.producao());
    }
}
