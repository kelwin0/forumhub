package com.alura.forumhub.dto;

import org.springframework.data.domain.Page;
import java.util.List;

public record PaginaTopicos(List<DadosListagemTopico> content, int number, int size,
                            long totalElements, int totalPages, int numberOfElements,
                            boolean first, boolean last, boolean empty) {
    public PaginaTopicos(Page<DadosListagemTopico> pagina) {
        this(pagina.getContent(), pagina.getNumber(), pagina.getSize(), pagina.getTotalElements(),
                pagina.getTotalPages(), pagina.getNumberOfElements(), pagina.isFirst(), pagina.isLast(),
                pagina.isEmpty());
    }
}
