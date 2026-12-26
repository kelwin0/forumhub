package com.alura.forumhub.infra;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class TratadorDeErros {
    public record Erro(int status, String mensagem, Map<String, String> campos) {}

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Erro> validar(MethodArgumentNotValidException ex) {
        var campos = new LinkedHashMap<String, String>();
        for (var erro : ex.getBindingResult().getFieldErrors()) {
            campos.putIfAbsent(erro.getField(), erro.getDefaultMessage());
        }
        return ResponseEntity.badRequest().body(new Erro(400, "Revise os campos informados.", campos));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Erro> jsonInvalido() {
        return erro(400, "Verifique o JSON, os nomes dos campos e os valores enviados.");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Erro> parametroInvalido() {
        return erro(400, "Parâmetro de requisição inválido.");
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Erro> loginInvalido() {
        return erro(401, "E-mail ou senha inválidos.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Erro> conflito(DataIntegrityViolationException ex) {
        String causa = ex.getMostSpecificCause().getMessage();
        if (causa != null && causa.contains("uk_topicos_conteudo")) {
            return erro(409, "Já existe um tópico com esse título e essa mensagem.");
        }
        if (causa != null && causa.contains("usuarios.email")) {
            return erro(409, "E-mail já cadastrado.");
        }
        return erro(HttpStatus.CONFLICT.value(), "Conflito com um registro existente.");
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Erro> regraDeNegocio(ResponseStatusException ex) {
        return erro(ex.getStatusCode().value(), ex.getReason());
    }

    private ResponseEntity<Erro> erro(int status, String mensagem) {
        return ResponseEntity.status(status).body(new Erro(status, mensagem, Map.of()));
    }
}
