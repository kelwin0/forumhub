-- Preserva o histórico de autoria e as contas que já trocaram a senha de exemplo.
ALTER TABLE usuarios ADD COLUMN ativo BOOLEAN NOT NULL DEFAULT TRUE;
UPDATE usuarios SET ativo = FALSE
WHERE email = 'aluno@alura.com.br' AND CAST(senha AS BINARY) = '$2a$10$Y50UaMFOxteibQEYLrwuHeehHYfcoafCopUazP12.rqB41bsolF5.';
