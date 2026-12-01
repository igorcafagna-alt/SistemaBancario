CREATE TABLE cliente (
    id   SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf  VARCHAR(14)  NOT NULL UNIQUE
);

CREATE TABLE conta (
    numero     SERIAL PRIMARY KEY,
    tipo       VARCHAR(20)    NOT NULL,
    saldo      NUMERIC(12, 2) NOT NULL DEFAULT 0,
    cliente_id INT            NOT NULL REFERENCES cliente (id)
);

CREATE TABLE movimentacao (
    id           SERIAL PRIMARY KEY,
    conta_numero INT            NOT NULL REFERENCES conta (numero) ON DELETE CASCADE,
    tipo         VARCHAR(10)    NOT NULL,
    valor        NUMERIC(12, 2) NOT NULL,
    data         TIMESTAMP      NOT NULL DEFAULT NOW()
);
