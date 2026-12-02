package br.edu.recife.cais.controller;

import br.edu.recife.cais.model.enums.TipoConta;
import br.edu.recife.cais.repository.UsuarioRepository;
import br.edu.recife.cais.security.AuthContext;
import br.edu.recife.cais.service.AuthService;
import br.edu.recife.cais.exception.RecursoNaoEncontradoException;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final AuthContext authContext;
    private final UsuarioRepository usuarioRepository;

    public AuthController(AuthService authService, AuthContext authContext,
                          UsuarioRepository usuarioRepository) {
        this.authService = authService;
        this.authContext = authContext;
        this.usuarioRepository = usuarioRepository;
    }

    public record RegistroRequest(
            @NotBlank @Size(max = 150) String nome,
            @NotBlank @Email @Size(max = 200) String email,
            @NotBlank @Size(min = 6, max = 100) String senha,
            @NotNull TipoConta tipoConta) {
    }

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String senha) {
    }

    public record TokenResponse(String token, Long idUsuario, TipoConta tipoConta) {
    }

    public record MeResponse(Long idUsuario, String nome, String email, TipoConta tipoConta) {
    }

    @GetMapping("/me")
    public MeResponse me() {
        var atual = authContext.atual();
        var usuario = usuarioRepository.findById(atual.id())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado."));
        return new MeResponse(usuario.getId(), usuario.getNome(), usuario.getEmail(),
                usuario.getTipoConta());
    }

    @PostMapping("/register")
    public ResponseEntity<TokenResponse> registrar(@RequestBody @jakarta.validation.Valid RegistroRequest req) {
        var resultado = authService.registrar(req.nome(), req.email(), req.senha(), req.tipoConta());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new TokenResponse(resultado.token(), resultado.idUsuario(), resultado.tipoConta()));
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody @jakarta.validation.Valid LoginRequest req) {
        var resultado = authService.login(req.email(), req.senha());
        return ResponseEntity.ok(new TokenResponse(resultado.token(), resultado.idUsuario(), resultado.tipoConta()));
    }
}
