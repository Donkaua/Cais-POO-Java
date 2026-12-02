package br.edu.recife.cais.controller;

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

    public record CriarProjetoRequest(
            @NotBlank @jakarta.validation.constraints.Size(max = 200) String titulo,
            @NotBlank @jakarta.validation.constraints.Size(max = 4000) String resumoAcademico,
            @NotBlank @jakarta.validation.constraints.Size(max = 120) String areaConhecimento,
            Set<String> tagsOds) {
    }

    @PostMapping
    public ResponseEntity<Projeto> criar(
            @RequestBody @jakarta.validation.Valid CriarProjetoRequest req) {
        Projeto projeto = projetoService.criar(req.titulo(), req.resumoAcademico(),
                req.areaConhecimento(), req.tagsOds());
        return ResponseEntity.status(HttpStatus.CREATED).body(projeto);
    }

    @GetMapping("/{id}")
    public Projeto buscar(@PathVariable Long id) {
        return projetoService.consultar(id);
    }

    @GetMapping
    public java.util.List<Projeto> listarPublicados() {
        return projetoService.publicados();
    }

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

    public record DetalhesRequest(@jakarta.validation.constraints.Size(max = 4000) String detalhesTecnicos) {}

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

    @PutMapping("/{id}")
    public Projeto atualizar(@PathVariable Long id,
            @RequestBody @jakarta.validation.Valid CriarProjetoRequest req) {
        Projeto projeto = projetoService.buscar(id);
        // REGRA: apenas o autor pode alterar o projeto
        projetoService.exigirDono(projeto);
        return projetoService.atualizar(id, req.titulo(), req.resumoAcademico(),
                req.areaConhecimento(), req.tagsOds());
    }

    @PutMapping("/{id}/tags")
    public Projeto atualizarTags(@PathVariable Long id, @RequestBody Set<String> tags) {
        Projeto projeto = projetoService.buscar(id);
        // REGRA: apenas o autor pode alterar tags ODS
        projetoService.exigirDono(projeto);
        return projetoService.atualizarTags(id, tags);
    }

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

    @GetMapping("/perfil/{idPerfil}")
    public java.util.List<Projeto> porPerfil(@PathVariable Long idPerfil) {
        return projetoService.porPerfil(idPerfil);
    }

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
