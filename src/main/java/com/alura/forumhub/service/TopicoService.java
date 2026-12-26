package com.alura.forumhub.service;

import com.alura.forumhub.dto.*;
import com.alura.forumhub.entity.Topico;
import com.alura.forumhub.entity.Usuario;
import com.alura.forumhub.repository.TopicoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
@Transactional(readOnly = true)
public class TopicoService {
    private static final Set<String> ORDENACAO = Set.of("id", "titulo", "curso", "status", "dataCriacao");
    private final TopicoRepository topicos;

    public TopicoService(TopicoRepository topicos) {
        this.topicos = topicos;
    }

    @Transactional
    public DadosDetalhamentoTopico cadastrar(DadosCadastroTopico dados, Usuario autor) {
        var topico = topicos.saveAndFlush(new Topico(dados, autor));
        return new DadosDetalhamentoTopico(topico);
    }

    public Page<DadosListagemTopico> listar(Pageable paginacao) {
        if (paginacao.getSort().stream().anyMatch(ordem -> !ORDENACAO.contains(ordem.getProperty()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Campo de ordenação inválido.");
        }
        return topicos.findAll(paginacao).map(DadosListagemTopico::new);
    }

    public DadosDetalhamentoTopico detalhar(Long id) {
        return new DadosDetalhamentoTopico(buscar(id));
    }

    @Transactional
    public DadosDetalhamentoTopico atualizar(Long id, DadosAtualizacaoTopico dados, Usuario usuario) {
        Topico topico = buscarDoAutor(id, usuario);
        if (dados.semAlteracoes()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe ao menos um campo para atualizar.");
        }
        topico.atualizarInformacoes(dados);
        topicos.flush();
        return new DadosDetalhamentoTopico(topico);
    }

    @Transactional
    public void excluir(Long id, Usuario usuario) {
        topicos.delete(buscarDoAutor(id, usuario));
    }

    private Topico buscar(Long id) {
        return topicos.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Tópico não encontrado."));
    }

    private Topico buscarDoAutor(Long id, Usuario usuario) {
        var topico = buscar(id);
        if (!topico.getAutor().getId().equals(usuario.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Somente o autor pode alterar ou excluir o tópico.");
        }
        return topico;
    }
}
