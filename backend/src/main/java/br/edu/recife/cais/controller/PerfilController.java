package br.edu.recife.cais.controller;

import br.edu.recife.cais.model.dto.PerfilResposta;

import br.edu.recife.cais.model.PerfilPesquisador;
import br.edu.recife.cais.model.enums.Visibilidade;
import br.edu.recife.cais.security.AuthContext;
import br.edu.recife.cais.service.PerfilService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/perfis")
public class PerfilController {

    private final PerfilService perfilService;
    private final AuthContext authContext;

    public PerfilController(PerfilService perfilService, AuthContext authContext) {
        this.perfilService = perfilService;
        this.authContext = authContext;
    }

    public record CriarPerfilRequest(
            @NotBlank @jakarta.validation.constraints.Size(max = 150) String instituicao,
            @NotBlank @jakarta.validation.constraints.Size(max = 120) String areaConhecimento,
            @jakarta.validation.constraints.Size(max = 255) String linkLattes, Set<String> tagsOds) {
    }

    public record VisibilidadeRequest(Visibilidade resumo, Visibilidade contato, Visibilidade producao) {
    }

    @PostMapping
    public ResponseEntity<PerfilPesquisador> criar(
            @RequestBody @jakarta.validation.Valid CriarPerfilRequest req) {
        PerfilPesquisador perfil = perfilService.criar(
                authContext.idAtual(), req.instituicao(), req.areaConhecimento(), req.linkLattes(), req.tagsOds());
        return ResponseEntity.status(HttpStatus.CREATED).body(perfil);
    }

    @GetMapping("/{id}")
    public PerfilResposta ver(@PathVariable Long id) {
        return PerfilResposta.de(perfilService.buscar(id), authContext.opcional());
    }

    public record AtualizarPerfilRequest(
            @NotBlank @jakarta.validation.constraints.Size(max = 150) String instituicao,
            @NotBlank @jakarta.validation.constraints.Size(max = 120) String areaConhecimento,
            @jakarta.validation.constraints.Size(max = 255) String linkLattes,
            @jakarta.validation.constraints.NotEmpty Set<String> tagsOds) {}

    @PutMapping("/{id}")
    public PerfilPesquisador atualizar(@PathVariable Long id,
            @RequestBody @jakarta.validation.Valid AtualizarPerfilRequest req) {
        return perfilService.atualizarDados(id, authContext.idAtual(), req.instituicao(),
                req.areaConhecimento(), req.linkLattes(), req.tagsOds());
    }

    @PutMapping("/{id}/resumo")
    public PerfilPesquisador atualizarResumo(@PathVariable Long id, @RequestBody String novoResumo) {
        return perfilService.atualizarResumo(id, authContext.idAtual(), novoResumo);
    }

    @PostMapping("/{id}/resumo/aprovar")
    public PerfilPesquisador aprovarResumoIa(@PathVariable Long id) {
        return perfilService.aprovarResumoIa(id, authContext.idAtual());
    }

    @PatchMapping("/{id}/visibilidade")
    public PerfilPesquisador visibilidade(@PathVariable Long id,
                                          @RequestBody VisibilidadeRequest req) {
        return perfilService.atualizarVisibilidade(id, authContext.idAtual(),
                req.resumo(), req.contato(), req.producao());
    }
}
