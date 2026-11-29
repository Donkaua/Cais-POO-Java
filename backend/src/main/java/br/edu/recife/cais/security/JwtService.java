package br.edu.recife.cais.security;

import br.edu.recife.cais.domain.enums.TipoConta;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey chave;
    private final long expiracaoMs;

    public JwtService(@Value("${app.jwt.secret}") String segredo,
                      @Value("${app.jwt.expiration-ms}") long expiracaoMs) {
        this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
        this.expiracaoMs = expiracaoMs;
    }

    public String gerarToken(Long idUsuario, String email, TipoConta tipoConta) {
        Date agora = new Date();
        return Jwts.builder()
                .setSubject(String.valueOf(idUsuario))
                .claim("email", email)
                .claim("tipo_conta", tipoConta.name())
                .setIssuedAt(agora)
                .setExpiration(new Date(agora.getTime() + expiracaoMs))
                .signWith(chave, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims extrairClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(chave)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public Long extrairIdUsuario(String token) {
        return Long.valueOf(extrairClaims(token).getSubject());
    }

    public TipoConta extrairTipoConta(String token) {
        return TipoConta.valueOf(extrairClaims(token).get("tipo_conta", String.class));
    }

    public boolean tokenValido(String token) {
        try {
            return extrairClaims(token).getExpiration().after(new Date());
        } catch (Exception e) {
            return false;
        }
    }
}
