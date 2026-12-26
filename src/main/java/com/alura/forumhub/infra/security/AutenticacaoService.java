package com.alura.forumhub.infra.security;

import com.alura.forumhub.dto.DadosAutenticacao;
import com.alura.forumhub.dto.DadosCadastroUsuario;
import com.alura.forumhub.entity.Usuario;
import com.alura.forumhub.repository.UsuarioRepository;
import com.alura.forumhub.service.TokenService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;

@Service
public class AutenticacaoService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final TokenService tokens;
    private final AuthenticationManager manager;

    public AutenticacaoService(UsuarioRepository usuarios, PasswordEncoder encoder, TokenService tokens,
                               AuthenticationManager manager) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.tokens = tokens;
        this.manager = manager;
    }

    @Transactional
    public Long cadastrar(DadosCadastroUsuario dados) {
        validarTamanho(dados.senha());
        var usuario = new Usuario(dados.nome(), dados.email(), encoder.encode(dados.senha()));
        return usuarios.saveAndFlush(usuario).getId();
    }

    @Transactional(readOnly = true)
    public String autenticar(DadosAutenticacao dados) {
        validarTamanho(dados.senha());
        var credenciais = UsernamePasswordAuthenticationToken.unauthenticated(dados.email(), dados.senha());
        var autenticacao = manager.authenticate(credenciais);
        return tokens.gerarToken((Usuario) autenticacao.getPrincipal());
    }

    private void validarTamanho(String senha) {
        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A senha excede 72 bytes em UTF-8.");
        }
    }
}
