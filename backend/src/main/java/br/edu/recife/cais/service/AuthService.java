package br.edu.recife.cais.service;

import br.edu.recife.cais.domain.Usuario;
import br.edu.recife.cais.domain.enums.TipoConta;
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
        if (usuarioRepository.existsByEmail(email)) {
            throw new ConflitoException("Ja existe usuario com este email.");
        }
        Usuario usuario = new Usuario(nome, email, passwordEncoder.encode(senha), tipoConta);
        usuarioRepository.save(usuario);
        String token = jwtService.gerarToken(usuario.getId(), usuario.getEmail(), usuario.getTipoConta());
        return new RegistroResult(usuario.getId(), token, usuario.getTipoConta());
    }

    public RegistroResult login(String email, String senha) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado."));
        if (!passwordEncoder.matches(senha, usuario.getSenhaHash())) {
            throw new org.springframework.security.authentication.BadCredentialsException("Senha invalida.");
        }
        String token = jwtService.gerarToken(usuario.getId(), usuario.getEmail(), usuario.getTipoConta());
        return new RegistroResult(usuario.getId(), token, usuario.getTipoConta());
    }

    public record RegistroResult(Long idUsuario, String token, TipoConta tipoConta) {
    }
}
