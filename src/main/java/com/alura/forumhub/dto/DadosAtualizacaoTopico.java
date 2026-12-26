package com.alura.forumhub.dto;

import com.alura.forumhub.entity.StatusTopico;
import jakarta.validation.constraints.Size;

public record DadosAtualizacaoTopico(
        @Size(min = 1, max = 200) String titulo,
        @Size(min = 1, max = 16000) String mensagem,
        @Size(min = 1, max = 100) String curso,
        StatusTopico status
) {
    public DadosAtualizacaoTopico {
        if (titulo != null) titulo = titulo.strip();
        if (mensagem != null) mensagem = mensagem.strip();
        if (curso != null) curso = curso.strip();
    }

    public boolean semAlteracoes() {
        return titulo == null && mensagem == null && curso == null && status == null;
    }
}
