package br.edu.recife.cais.security;

import br.edu.recife.cais.model.enums.TipoConta;
import br.edu.recife.cais.exception.AcessoNegadoException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Acesso ao usuário autenticado a partir do token JWT.
 */
@Component
public class AuthContext {

    public record UsuarioAtual(Long id, String email, TipoConta tipoConta) {
    }

    public UsuarioAtual atual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof org.springframework.security.authentication.AnonymousAuthenticationToken || auth.getAuthorities().isEmpty()) {
            throw new AcessoNegadoException("Usuario nao autenticado.");
        }
        String email = auth.getName();
        TipoConta tipoConta = auth.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5))
                .findFirst()
                .map(TipoConta::valueOf)
                .orElseThrow(() -> new AcessoNegadoException("Tipo de conta ausente no token."));

        Long id = auth.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .filter(a -> a.startsWith("USER_ID_"))
                .map(a -> Long.valueOf(a.substring(8)))
                .findFirst()
                .orElseThrow(() -> new AcessoNegadoException("Identificador do usuario ausente."));

        return new UsuarioAtual(id, email, tipoConta);
    }

    public UsuarioAtual opcional() {
        try { return atual(); } catch (AcessoNegadoException e) { return null; }
    }

    public Long idAtual() {
        return atual().id();
    }

    public TipoConta tipoContaAtual() {
        return atual().tipoConta();
    }
}
