package com.alura.forumhub.controller;

import com.alura.forumhub.dto.*;
import com.alura.forumhub.entity.Usuario;
import com.alura.forumhub.service.TopicoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/topicos")
@SecurityRequirement(name = "jwt")
public class TopicoController {
    private final TopicoService service;

    public TopicoController(TopicoService service) {
        this.service = service;
    }

    @PostMapping
    @ApiResponse(responseCode = "201", description = "Tópico criado", useReturnTypeSchema = true)
    public ResponseEntity<DadosDetalhamentoTopico> cadastrar(
            @RequestBody @Valid DadosCadastroTopico dados, @AuthenticationPrincipal Usuario autor,
            UriComponentsBuilder uriBuilder) {
        var topico = service.cadastrar(dados, autor);
        var uri = uriBuilder.path("/topicos/{id}").buildAndExpand(topico.id()).toUri();
        return ResponseEntity.created(uri).body(topico);
    }

    @GetMapping
    public PaginaTopicos listar(
            @ParameterObject @PageableDefault(size = 10, sort = {"dataCriacao", "id"}) Pageable paginacao) {
        return new PaginaTopicos(service.listar(paginacao));
    }

    @GetMapping("/{id}")
    public DadosDetalhamentoTopico detalhar(@PathVariable Long id) {
        return service.detalhar(id);
    }

    @PutMapping("/{id}")
    public DadosDetalhamentoTopico atualizar(@PathVariable Long id, @RequestBody @Valid DadosAtualizacaoTopico dados,
                                             @AuthenticationPrincipal Usuario usuario) {
        return service.atualizar(id, dados, usuario);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        service.excluir(id, usuario);
    }
}
