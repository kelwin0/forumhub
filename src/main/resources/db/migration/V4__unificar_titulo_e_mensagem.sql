-- O MySQL não permite indexar todo um TEXT. A chave considera a mensagem completa.
-- HEX separa o título da mensagem sem ambiguidade quando há ':' nos dois campos.
ALTER TABLE topicos
    ADD COLUMN chave_conteudo BINARY(32) GENERATED ALWAYS AS
        (UNHEX(SHA2(CONCAT(HEX(LOWER(TRIM(titulo))), ':', LOWER(TRIM(mensagem))), 256))) STORED,
    ADD CONSTRAINT uk_topicos_conteudo UNIQUE (chave_conteudo),
    ADD INDEX ix_topicos_data (data_criacao, id);
