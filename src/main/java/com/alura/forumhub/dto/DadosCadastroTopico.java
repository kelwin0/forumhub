package com.alura.forumhub.dto;

import jakarta.validation.constraints.NotBlank;

public record DadosCadastroTopico(
        @NotBlank(message = "Titulo e obrigatorio") String titulo,
        @NotBlank(message = "Mensagem e obrigatoria") String mensagem,
        @NotBlank(message = "Curso e obrigatorio") String curso,
        @NotBlank(message = "Email do autor e obrigatorio") String emailAutor
) {}