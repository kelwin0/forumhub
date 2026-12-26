package com.alura.forumhub.controller;

import com.alura.forumhub.dto.DadosAutenticacao;
import com.alura.forumhub.dto.DadosCadastroUsuario;
import com.alura.forumhub.infra.security.AutenticacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
public class AutenticacaoController {
    private final AutenticacaoService service;

    public AutenticacaoController(AutenticacaoService service) {
        this.service = service;
    }

    @PostMapping("/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioCriado cadastrar(@RequestBody @Valid DadosCadastroUsuario dados) {
        return new UsuarioCriado(service.cadastrar(dados));
    }

    @PostMapping("/login")
    public DadosTokenJWT efetuarLogin(@RequestBody @Valid DadosAutenticacao dados) {
        return new DadosTokenJWT(service.autenticar(dados));
    }

    public record UsuarioCriado(Long id) {}
    public record DadosTokenJWT(String token) {}
}
