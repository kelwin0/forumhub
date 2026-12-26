package com.alura.forumhub.service;

import com.alura.forumhub.entity.Usuario;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TokenServiceTest {
    private final String chave = UUID.randomUUID().toString();
    private final TokenService service = new TokenService(chave);

    @Test
    void valeDuasHorasAPartirDoInstanteDeEmissao() {
        Usuario autor = mock(Usuario.class);
        when(autor.getId()).thenReturn(42L);
        Instant antes = Instant.now().minusSeconds(1);
        String token = service.gerarToken(autor);
        var conteudo = JWT.decode(token);
        assertFalse(conteudo.getIssuedAtAsInstant().isBefore(antes));
        assertEquals(conteudo.getIssuedAtAsInstant().plusSeconds(7200), conteudo.getExpiresAtAsInstant());
        assertEquals(42L, service.identificarUsuario(token).orElseThrow());
    }

    @Test
    void rejeitaTokenExpiradoOuSemValidade() {
        var algoritmo = Algorithm.HMAC256(chave);
        var jwt = JWT.create().withIssuer("forumhub-api").withSubject("7");
        assertTrue(service.identificarUsuario(jwt.sign(algoritmo)).isEmpty());
        assertTrue(service.identificarUsuario(jwt.withExpiresAt(Instant.now().minusSeconds(60)).sign(algoritmo)).isEmpty());
    }

    @Test
    void recusaConfiguracaoSemSegredoAdequado() {
        assertThrows(IllegalArgumentException.class, () -> new TokenService("curto"));
        assertThrows(IllegalArgumentException.class, () -> new TokenService(" ".repeat(32)));
    }
}
