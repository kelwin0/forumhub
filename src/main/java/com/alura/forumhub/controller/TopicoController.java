package com.alura.forumhub.controller;

import com.alura.forumhub.dto.*;
import com.alura.forumhub.entity.*;
import com.alura.forumhub.repository.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;



@RestController
@RequestMapping("/topicos")
public class TopicoController {

    @Autowired private TopicoRepository topicoRepository;
    @Autowired private UsuarioRepository usuarioRepository;

    @PostMapping
    @Transactional
    public ResponseEntity cadastrar(@RequestBody @Valid DadosCadastroTopico dados,
                                    UriComponentsBuilder uriBuilder) {
        if (topicoRepository.existsByTituloAndMensagem(dados.titulo(), dados.mensagem())) {
            return ResponseEntity.badRequest().body("Ja existe um topico com esse titulo e mensagem.");
        }
        var autor = (Usuario) usuarioRepository.findByEmail(dados.emailAutor());
        if (autor == null) return ResponseEntity.badRequest().body("Autor nao encontrado.");

        var topico = new Topico(dados, autor);
        topicoRepository.save(topico);

        var uri = uriBuilder.path("/topicos/{id}").buildAndExpand(topico.getId()).toUri();
        return ResponseEntity.created(uri).body(new DadosDetalhamentoTopico(topico));
    }

    @GetMapping
    public ResponseEntity<Page<DadosListagemTopico>> listar(
            @PageableDefault(size = 10, sort = "dataCriacao") Pageable paginacao) {
        var page = topicoRepository.findAll(paginacao).map(DadosListagemTopico::new);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    public ResponseEntity detalhar(@PathVariable Long id) {
        var optional = topicoRepository.findById(id);
        if (!optional.isPresent()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(new DadosDetalhamentoTopico(optional.get()));
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity atualizar(@PathVariable Long id,
                                    @RequestBody DadosAtualizacaoTopico dados) {
        var optional = topicoRepository.findById(id);
        if (!optional.isPresent()) return ResponseEntity.notFound().build();
        Topico topico = optional.get();
        topico.atualizarInformacoes(dados);
        return ResponseEntity.ok(new DadosDetalhamentoTopico(topico));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity excluir(@PathVariable Long id) {
        var optional = topicoRepository.findById(id);
        if (!optional.isPresent()) return ResponseEntity.notFound().build();
        topicoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}