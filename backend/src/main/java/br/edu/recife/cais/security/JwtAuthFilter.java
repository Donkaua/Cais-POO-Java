package br.edu.recife.cais.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final br.edu.recife.cais.repository.UsuarioRepository usuarioRepository;

    public JwtAuthFilter(JwtService jwtService, br.edu.recife.cais.repository.UsuarioRepository usuarioRepository) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")
                && SecurityContextHolder.getContext().getAuthentication() == null) {

            String token = header.substring(7);
            if (jwtService.tokenValido(token)) {
                try {
                    Claims claims = jwtService.extrairClaims(token);
                    Long idUsuario = Long.valueOf(claims.getSubject());
                    usuarioRepository.findById(idUsuario).ifPresent(usuario -> {
                        var authentication = new UsernamePasswordAuthenticationToken(usuario.getEmail(), null,
                                List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getTipoConta().name()),
                                        new SimpleGrantedAuthority("USER_ID_" + idUsuario)));
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    });
                } catch (io.jsonwebtoken.JwtException | IllegalArgumentException ex) {
                    SecurityContextHolder.clearContext();
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
