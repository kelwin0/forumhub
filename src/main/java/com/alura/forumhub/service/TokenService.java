package com.alura.forumhub.service;

import com.alura.forumhub.entity.Usuario;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

@Service
public class TokenService {
    private static final String EMISSOR = "forumhub-api";
    private static final Duration VALIDADE = Duration.ofHours(2);
    private final Algorithm algoritmo;
    private final JWTVerifier verificador;

    public TokenService(@Value("${api.security.token.secret}") String segredo) {
        if (segredo == null || segredo.isBlank() || segredo.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("Defina JWT_SECRET com ao menos 32 bytes aleatórios.");
        }
        algoritmo = Algorithm.HMAC256(segredo);
        verificador = JWT.require(algoritmo).withIssuer(EMISSOR)
                .withClaimPresence("exp").withClaimPresence("sub").build();
    }

    public String gerarToken(Usuario usuario) {
        Instant agora = Instant.now();
        return JWT.create().withIssuer(EMISSOR).withSubject(usuario.getId().toString())
                .withIssuedAt(agora).withExpiresAt(agora.plus(VALIDADE)).sign(algoritmo);
    }

    public Optional<Long> identificarUsuario(String token) {
        try {
            var jwt = verificador.verify(token);
            if (jwt.getExpiresAtAsInstant() == null) return Optional.empty();
            return Optional.of(Long.valueOf(jwt.getSubject()));
        } catch (JWTVerificationException | NumberFormatException e) {
            return Optional.empty();
        }
    }
}
