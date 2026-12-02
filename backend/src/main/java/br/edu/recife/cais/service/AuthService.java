package br.edu.recife.cais.service;

import br.edu.recife.cais.model.Usuario;
import br.edu.recife.cais.model.enums.TipoConta;
import br.edu.recife.cais.exception.ConflitoException;
import br.edu.recife.cais.exception.RecursoNaoEncontradoException;
import br.edu.recife.cais.repository.UsuarioRepository;
import br.edu.recife.cais.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public RegistroResult registrar(String nome, String email, String senha, TipoConta tipoConta) {
        if (tipoConta == null || tipoConta == TipoConta.ADMIN) {
            throw new br.edu.recife.cais.exception.AcessoNegadoException("Cadastro publico nao permite conta ADMIN.");
        }
        if (senha.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Senha excede 72 bytes do BCrypt.");
        }
        email = email.trim().toLowerCase(java.util.Locale.ROOT);
        if (usuarioRepository.existsByEmail(email)) {
            throw new ConflitoException("Ja existe usuario com este email.");
        }
        Usuario usuario = new Usuario(nome, email, passwordEncoder.encode(senha), tipoConta);
        usuarioRepository.save(usuario);
        String token = jwtService.gerarToken(usuario.getId(), usuario.getEmail(), usuario.getTipoConta());
        return new RegistroResult(usuario.getId(), token, usuario.getTipoConta());
    }

    public RegistroResult login(String email, String senha) {
        if (senha.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw new org.springframework.security.authentication.BadCredentialsException("Credenciais invalidas.");
        Usuario usuario = usuarioRepository.findByEmail(email.trim().toLowerCase(java.util.Locale.ROOT))
                .orElseThrow(() -> new org.springframework.security.authentication.BadCredentialsException("Credenciais invalidas."));
        if (!passwordEncoder.matches(senha, usuario.getSenhaHash())) {
            throw new org.springframework.security.authentication.BadCredentialsException("Senha invalida.");
        }
        String token = jwtService.gerarToken(usuario.getId(), usuario.getEmail(), usuario.getTipoConta());
        return new RegistroResult(usuario.getId(), token, usuario.getTipoConta());
    }

    public record RegistroResult(Long idUsuario, String token, TipoConta tipoConta) {
    }

    // ---------- Consultas para regras de negócio no controller ----------

    public boolean emailJaCadastrado(String email) {
        return usuarioRepository.existsByEmail(email.trim().toLowerCase(java.util.Locale.ROOT));
    }

    public boolean senhaExcedeBcrypt(String senha) {
        return senha.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72;
    }

    /** Persistência pura — regras de fluxo ficam no controller. */
    @Transactional
    public RegistroResult criarUsuario(String nome, String email, String senha, TipoConta tipoConta) {
        email = email.trim().toLowerCase(java.util.Locale.ROOT);
        Usuario usuario = new Usuario(nome, email, passwordEncoder.encode(senha), tipoConta);
        usuarioRepository.save(usuario);
        String token = jwtService.gerarToken(usuario.getId(), usuario.getEmail(), usuario.getTipoConta());
        return new RegistroResult(usuario.getId(), token, usuario.getTipoConta());
    }
}
