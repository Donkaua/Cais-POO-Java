package br.edu.recife.cais.web;

import br.edu.recife.cais.domain.PerfilPesquisador;
import br.edu.recife.cais.domain.enums.Visibilidade;
import br.edu.recife.cais.security.AuthContext;
import br.edu.recife.cais.service.PerfilService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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
            @NotBlank String instituicao,
            @NotBlank String areaConhecimento,
            String linkLattes) {
    }

    public record VisibilidadeRequest(Visibilidade resumo, Visibilidade contato, Visibilidade producao) {
    }

    @PostMapping
    public ResponseEntity<PerfilPesquisador> criar(
            @RequestBody @jakarta.validation.Valid CriarPerfilRequest req) {
        PerfilPesquisador perfil = perfilService.criar(
                authContext.idAtual(), req.instituicao(), req.areaConhecimento(), req.linkLattes());
        return ResponseEntity.status(HttpStatus.CREATED).body(perfil);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PerfilPesquisador> ver(@PathVariable Long id, Authentication authentication) {
        br.edu.recife.cais.domain.enums.TipoConta tipoVisitante = null;
        if (authentication != null && authentication.isAuthenticated()
                && authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().startsWith("ROLE_")
                                && !a.getAuthority().equals("ROLE_ANONYMOUS"))) {
            try {
                tipoVisitante = authContext.tipoContaAtual();
            } catch (RuntimeException ignored) {
                tipoVisitante = null;
            }
        }
        return ResponseEntity.ok(perfilService.visaoParaVisitante(id, tipoVisitante));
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
