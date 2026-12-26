package com.alura.forumhub.service;

import com.alura.forumhub.dto.DadosAtualizacaoTopico;
import com.alura.forumhub.dto.DadosCadastroTopico;
import com.alura.forumhub.entity.StatusTopico;
import com.alura.forumhub.entity.Topico;
import com.alura.forumhub.entity.Usuario;
import com.alura.forumhub.repository.TopicoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TopicoServiceTest {
    private final TopicoRepository repo = mock(TopicoRepository.class);
    private final TopicoService service = new TopicoService(repo);
    private final Usuario autor = mock(Usuario.class);
    private final Topico topico = new Topico(new DadosCadastroTopico(" Java ", "Exercício", "ONE"), autor);

    @BeforeEach
    void preparar() {
        when(autor.getId()).thenReturn(1L);
        when(repo.findById(10L)).thenReturn(Optional.of(topico));
    }

    @Test
    void atualizacaoParcialMantemCamposOmitidos() {
        var dados = new DadosAtualizacaoTopico(null, null, null, StatusTopico.FECHADO);
        var resultado = service.atualizar(10L, dados, autor);
        assertEquals("Java", resultado.titulo());
        assertEquals("Exercício", resultado.mensagem());
        assertEquals(StatusTopico.FECHADO, resultado.status());
        verify(repo).flush();
    }

    @Test
    void somenteAutorPodeAlterarOuExcluir() {
        Usuario outro = mock(Usuario.class);
        when(outro.getId()).thenReturn(2L);
        var mudanca = new DadosAtualizacaoTopico("Novo", null, null, null);
        var editar = assertThrows(ResponseStatusException.class, () -> service.atualizar(10L, mudanca, outro));
        var excluir = assertThrows(ResponseStatusException.class, () -> service.excluir(10L, outro));
        assertEquals(HttpStatus.FORBIDDEN, editar.getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, excluir.getStatusCode());
        assertEquals("Java", topico.getTitulo());
        verify(repo, never()).delete(any(Topico.class));
    }

    @Test
    void atualizacaoVaziaNaoGrava() {
        var vazio = new DadosAtualizacaoTopico(null, null, null, null);
        var ex = assertThrows(ResponseStatusException.class, () -> service.atualizar(10L, vazio, autor));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(repo, never()).flush();
    }

    @Test
    void reportaTopicoInexistente() {
        var ex = assertThrows(ResponseStatusException.class, () -> service.detalhar(999L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
}
