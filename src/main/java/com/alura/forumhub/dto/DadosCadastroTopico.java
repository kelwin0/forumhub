package com.alura.forumhub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DadosCadastroTopico(
        @NotBlank @Size(max = 200) String titulo,
        @NotBlank @Size(max = 16000) String mensagem,
        @NotBlank @Size(max = 100) String curso
) {
    public DadosCadastroTopico {
        if (titulo != null) titulo = titulo.strip();
        if (mensagem != null) mensagem = mensagem.strip();
        if (curso != null) curso = curso.strip();
    }
}
