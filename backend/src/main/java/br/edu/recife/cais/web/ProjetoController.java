package br.edu.recife.cais.web;

import br.edu.recife.cais.domain.Projeto;
import br.edu.recife.cais.service.ContatoService;
import br.edu.recife.cais.service.ProjetoService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/projetos")
public class ProjetoController {

    private final ProjetoService projetoService;
    private final ContatoService contatoService;

    public ProjetoController(ProjetoService projetoService, ContatoService contatoService) {
        this.projetoService = projetoService;
        this.contatoService = contatoService;
    }

    public record CriarProjetoRequest(
            @NotBlank String titulo,
            @NotBlank String resumoAcademico,
            @NotBlank String areaConhecimento,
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
        return projetoService.buscar(id);
    }

    @GetMapping
    public java.util.List<Projeto> listarPublicados() {
        return projetoService.publicados();
    }

    @GetMapping("/{id}/detalhes")
    public Projeto detalhesProtegidos(@PathVariable Long id) {
        return contatoService.detalhesComNda(id);
    }

    @PutMapping("/{id}/tags")
    public Projeto atualizarTags(@PathVariable Long id, @RequestBody Set<String> tags) {
        return projetoService.atualizarTags(id, tags);
    }

    @PostMapping("/{id}/publicar")
    public Projeto publicar(@PathVariable Long id) {
        return projetoService.publicar(id);
    }

    @GetMapping("/perfil/{idPerfil}")
    public java.util.List<Projeto> porPerfil(@PathVariable Long idPerfil) {
        return projetoService.porPerfil(idPerfil);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        projetoService.buscar(id);
        projetoService.removerProjetoSeAutor(id);
        return ResponseEntity.noContent().build();
    }
}
