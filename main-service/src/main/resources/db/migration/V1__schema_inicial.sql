-- ============================================================
-- AgroAlert - V1 - Schema inicial (Oracle)
-- ============================================================

-- Sequences
CREATE SEQUENCE SEQ_AGRICULTOR       START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE SEQ_PROPRIEDADE      START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE SEQ_DADO_CLIMATICO   START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE SEQ_ALERTA           START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE SEQ_REGRA_ALERTA     START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE SEQ_HISTORICO_ACESSO START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

-- ============================================================
-- AGRICULTOR
-- ============================================================
CREATE TABLE AGRICULTOR (
    id          NUMBER(19)      NOT NULL,
    nome        VARCHAR2(150)   NOT NULL,
    email       VARCHAR2(200)   NOT NULL,
    senha       VARCHAR2(255)   NOT NULL,
    telefone    VARCHAR2(20),
    dt_cadastro TIMESTAMP       NOT NULL,
    ativo       NUMBER(1)       DEFAULT 1 NOT NULL,
    CONSTRAINT pk_agricultor    PRIMARY KEY (id),
    CONSTRAINT uk_agricultor_email UNIQUE (email),
    CONSTRAINT ck_agricultor_ativo CHECK (ativo IN (0, 1))
);

-- ============================================================
-- PROPRIEDADE
-- ============================================================
CREATE TABLE PROPRIEDADE (
    id            NUMBER(19)      NOT NULL,
    nome          VARCHAR2(200)   NOT NULL,
    lat           NUMBER(10, 7)   NOT NULL,
    lon           NUMBER(10, 7)   NOT NULL,
    area_ha       NUMBER(10, 2),
    cultura       VARCHAR2(100),
    agricultor_id NUMBER(19)      NOT NULL,
    CONSTRAINT pk_propriedade       PRIMARY KEY (id),
    CONSTRAINT fk_propriedade_agri  FOREIGN KEY (agricultor_id) REFERENCES AGRICULTOR(id)
);

CREATE INDEX idx_propriedade_agricultor ON PROPRIEDADE(agricultor_id);

-- ============================================================
-- DADO_CLIMATICO
-- ============================================================
CREATE TABLE DADO_CLIMATICO (
    id               NUMBER(19)    NOT NULL,
    propriedade_id   NUMBER(19)    NOT NULL,
    temperatura      NUMBER(5, 2),
    umidade          NUMBER(5, 2),
    precipitacao     NUMBER(7, 2),
    velocidade_vento NUMBER(6, 2),
    dt_coleta        TIMESTAMP     NOT NULL,
    CONSTRAINT pk_dado_climatico      PRIMARY KEY (id),
    CONSTRAINT fk_dado_clima_prop     FOREIGN KEY (propriedade_id) REFERENCES PROPRIEDADE(id)
);

CREATE INDEX idx_dado_clima_propriedade ON DADO_CLIMATICO(propriedade_id);
CREATE INDEX idx_dado_clima_dt          ON DADO_CLIMATICO(dt_coleta);

-- ============================================================
-- ALERTA
-- ============================================================
CREATE TABLE ALERTA (
    id             NUMBER(19)    NOT NULL,
    propriedade_id NUMBER(19)    NOT NULL,
    tipo_alerta    VARCHAR2(80)  NOT NULL,
    nivel_risco    VARCHAR2(20)  NOT NULL,
    descricao      VARCHAR2(1000),
    dt_geracao     TIMESTAMP     NOT NULL,
    lido           NUMBER(1)     DEFAULT 0 NOT NULL,
    CONSTRAINT pk_alerta        PRIMARY KEY (id),
    CONSTRAINT fk_alerta_prop   FOREIGN KEY (propriedade_id) REFERENCES PROPRIEDADE(id),
    CONSTRAINT ck_alerta_lido   CHECK (lido IN (0, 1)),
    CONSTRAINT ck_alerta_nivel  CHECK (nivel_risco IN ('BAIXO', 'MEDIO', 'ALTO', 'CRITICO'))
);

CREATE INDEX idx_alerta_propriedade ON ALERTA(propriedade_id);
CREATE INDEX idx_alerta_lido        ON ALERTA(lido);
CREATE INDEX idx_alerta_dt          ON ALERTA(dt_geracao);

-- ============================================================
-- REGRA_ALERTA
-- ============================================================
CREATE TABLE REGRA_ALERTA (
    id               NUMBER(19)    NOT NULL,
    nome             VARCHAR2(150) NOT NULL,
    condicao         VARCHAR2(500) NOT NULL,
    nivel_risco      VARCHAR2(20)  NOT NULL,
    mensagem_padrao  VARCHAR2(500),
    ativa            NUMBER(1)     DEFAULT 1 NOT NULL,
    CONSTRAINT pk_regra_alerta    PRIMARY KEY (id),
    CONSTRAINT ck_regra_nivel     CHECK (nivel_risco IN ('BAIXO', 'MEDIO', 'ALTO', 'CRITICO')),
    CONSTRAINT ck_regra_ativa     CHECK (ativa IN (0, 1))
);

-- ============================================================
-- HISTORICO_ACESSO
-- ============================================================
CREATE TABLE HISTORICO_ACESSO (
    id            NUMBER(19)    NOT NULL,
    agricultor_id NUMBER(19)    NOT NULL,
    dt_acesso     TIMESTAMP     NOT NULL,
    acao          VARCHAR2(200),
    ip_origem     VARCHAR2(50),
    CONSTRAINT pk_historico_acesso    PRIMARY KEY (id),
    CONSTRAINT fk_historico_agri      FOREIGN KEY (agricultor_id) REFERENCES AGRICULTOR(id)
);

CREATE INDEX idx_historico_agricultor ON HISTORICO_ACESSO(agricultor_id);
CREATE INDEX idx_historico_dt         ON HISTORICO_ACESSO(dt_acesso);
