package com.alura.forumhub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Locale;

public record DadosAutenticacao(
        @NotBlank @Email @Size(max = 100) String email,
        @NotBlank @Size(max = 72) String senha
) {
    public DadosAutenticacao {
        if (email != null) email = email.strip().toLowerCase(Locale.ROOT);
    }
}
