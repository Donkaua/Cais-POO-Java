package br.edu.recife.cais.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.exception.ConflitoException;
import br.edu.recife.cais.exception.RegraNegocioException;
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

/**
 * Autenticação e cadastro. Regras de registro (papel, e-mail, senha)
 * são aplicadas NESTE controller; o AuthService persiste e emite o token.
 */
@Tag(name = "Autenticacao", description = "Registro, login e sessao do usuario (JWT)")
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

    @io.swagger.v3.oas.annotations.media.Schema(description = "DTO da API")
    public record RegistroRequest(
            @NotBlank @Size(max = 150) String nome,
            @NotBlank @Email @Size(max = 200) String email,
            @NotBlank @Size(min = 6, max = 100) String senha,
            @NotNull TipoConta tipoConta) {
    }

    @io.swagger.v3.oas.annotations.media.Schema(description = "DTO da API")
    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String senha) {
    }

    @io.swagger.v3.oas.annotations.media.Schema(description = "DTO da API")
    public record TokenResponse(String token, Long idUsuario, TipoConta tipoConta) {
    }

    @io.swagger.v3.oas.annotations.media.Schema(description = "DTO da API")
    public record MeResponse(Long idUsuario, String nome, String email, TipoConta tipoConta) {
    }

    @Operation(summary = "Obter usuario autenticado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @GetMapping("/me")
    public MeResponse me() {
        var atual = authContext.atual();
        var usuario = usuarioRepository.findById(atual.id())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado."));
        return new MeResponse(usuario.getId(), usuario.getNome(), usuario.getEmail(),
                usuario.getTipoConta());
    }

    @Operation(summary = "Cadastrar novo usuario")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso criado"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PostMapping("/register")
    public ResponseEntity<TokenResponse> registrar(@RequestBody @jakarta.validation.Valid RegistroRequest req) {
        // REGRA: cadastro público não permite conta ADMIN
        if (req.tipoConta() == null || req.tipoConta() == TipoConta.ADMIN) {
            throw new AcessoNegadoException("Cadastro publico nao permite conta ADMIN.");
        }
        // REGRA: senha respeita limite do BCrypt (72 bytes)
        if (authService.senhaExcedeBcrypt(req.senha())) {
            throw new IllegalArgumentException("Senha excede 72 bytes do BCrypt.");
        }
        // REGRA: e-mail único no sistema
        if (authService.emailJaCadastrado(req.email())) {
            throw new ConflitoException("Ja existe usuario com este email.");
        }

        var resultado = authService.criarUsuario(req.nome(), req.email(), req.senha(), req.tipoConta());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new TokenResponse(resultado.token(), resultado.idUsuario(), resultado.tipoConta()));
    }

    @Operation(summary = "Autenticar e obter token JWT")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados invalidos ou regra de negocio violada"),
        @ApiResponse(responseCode = "401", description = "Nao autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
        @ApiResponse(responseCode = "500", description = "Erro interno")
    })
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody @jakarta.validation.Valid LoginRequest req) {
        // REGRA: credenciais inválidas retornam 401 (BadCredentials)
        var resultado = authService.login(req.email(), req.senha());
        return ResponseEntity.ok(new TokenResponse(resultado.token(), resultado.idUsuario(), resultado.tipoConta()));
    }
}
