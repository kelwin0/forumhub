package com.alura.forumhub.dto;

import com.alura.forumhub.entity.StatusTopico;
import com.alura.forumhub.entity.Topico;
import java.time.LocalDateTime;

public record DadosListagemTopico(Long id, String titulo, String curso,
        LocalDateTime dataCriacao, StatusTopico status) {
    public DadosListagemTopico(Topico topico) {
        this(topico.getId(), topico.getTitulo(), topico.getCurso(),
             topico.getDataCriacao(), topico.getStatus());
    }
}