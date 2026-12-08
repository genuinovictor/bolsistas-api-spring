CREATE TABLE bolsista (
    id            BIGSERIAL PRIMARY KEY,
    nome          VARCHAR(120)   NOT NULL,
    cpf           VARCHAR(11)    NOT NULL UNIQUE,
    email         VARCHAR(120)   NOT NULL,
    programa      VARCHAR(80)    NOT NULL,
    lotacao       VARCHAR(80)    NOT NULL,
    valor_mensal  NUMERIC(10, 2) NOT NULL CHECK (valor_mensal > 0),
    data_inicio   DATE           NOT NULL,
    data_fim      DATE           NOT NULL,
    status        VARCHAR(20)    NOT NULL,
    criado_em     TIMESTAMP      NOT NULL,
    versao        BIGINT         NOT NULL DEFAULT 0,
    CONSTRAINT ck_vigencia CHECK (data_fim >= data_inicio)
);

CREATE INDEX idx_bolsista_status ON bolsista (status);
CREATE INDEX idx_bolsista_lotacao ON bolsista (lotacao);

CREATE TABLE pagamento (
    id            BIGSERIAL PRIMARY KEY,
    bolsista_id   BIGINT         NOT NULL REFERENCES bolsista (id),
    competencia   VARCHAR(7)     NOT NULL,
    dias_pagos    INT            NOT NULL,
    valor         NUMERIC(10, 2) NOT NULL,
    gerado_em     TIMESTAMP      NOT NULL,
    CONSTRAINT uk_pagamento_bolsista_competencia UNIQUE (bolsista_id, competencia)
);

CREATE INDEX idx_pagamento_competencia ON pagamento (competencia);
