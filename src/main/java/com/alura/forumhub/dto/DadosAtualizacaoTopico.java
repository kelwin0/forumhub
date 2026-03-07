package com.alura.forumhub.dto;

import com.alura.forumhub.entity.StatusTopico;

public record DadosAtualizacaoTopico(
        String titulo, String mensagem, String curso, StatusTopico status
) {}