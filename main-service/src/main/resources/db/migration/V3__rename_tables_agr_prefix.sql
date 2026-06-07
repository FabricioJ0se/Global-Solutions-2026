-- ============================================================
-- AgroAlert - V3 - Renomeia tabelas para padrão AGR_
--                  e adiciona colunas Firebase em AGR_AGRICULTOR
-- ============================================================

-- 1. Renomear sequences
RENAME SEQ_AGRICULTOR       TO SEQ_AGR_AGRICULTOR;
RENAME SEQ_PROPRIEDADE      TO SEQ_AGR_PROPRIEDADE;
RENAME SEQ_DADO_CLIMATICO   TO SEQ_AGR_DADO_CLIMATICO;
RENAME SEQ_ALERTA           TO SEQ_AGR_ALERTA;
RENAME SEQ_REGRA_ALERTA     TO SEQ_AGR_REGRA_ALERTA;
RENAME SEQ_HISTORICO_ACESSO TO SEQ_AGR_HISTORICO_ACESSO;

-- 2. Renomear tabelas (Oracle: ALTER TABLE ... RENAME TO)
ALTER TABLE AGRICULTOR       RENAME TO AGR_AGRICULTOR;
ALTER TABLE PROPRIEDADE      RENAME TO AGR_PROPRIEDADE;
ALTER TABLE DADO_CLIMATICO   RENAME TO AGR_DADO_CLIMATICO;
ALTER TABLE ALERTA           RENAME TO AGR_ALERTA;
ALTER TABLE REGRA_ALERTA     RENAME TO AGR_REGRA_ALERTA;
ALTER TABLE HISTORICO_ACESSO RENAME TO AGR_HISTORICO_ACESSO;

-- 3. Adicionar colunas Firebase em AGR_AGRICULTOR
ALTER TABLE AGR_AGRICULTOR ADD (
    push_token   VARCHAR2(500),
    firebase_uid VARCHAR2(128)
);

ALTER TABLE AGR_AGRICULTOR
    ADD CONSTRAINT uk_agr_agricultor_firebase_uid UNIQUE (firebase_uid);

-- 4. Recria índices com novos nomes (os antigos são descartados com RENAME TABLE no Oracle)
CREATE INDEX idx_agr_propriedade_agricultor ON AGR_PROPRIEDADE(agricultor_id);
CREATE INDEX idx_agr_dado_clima_propriedade ON AGR_DADO_CLIMATICO(propriedade_id);
CREATE INDEX idx_agr_dado_clima_dt          ON AGR_DADO_CLIMATICO(dt_coleta);
CREATE INDEX idx_agr_alerta_propriedade     ON AGR_ALERTA(propriedade_id);
CREATE INDEX idx_agr_alerta_lido            ON AGR_ALERTA(lido);
CREATE INDEX idx_agr_alerta_dt              ON AGR_ALERTA(dt_geracao);
CREATE INDEX idx_agr_historico_agricultor   ON AGR_HISTORICO_ACESSO(agricultor_id);
CREATE INDEX idx_agr_historico_dt           ON AGR_HISTORICO_ACESSO(dt_acesso);
CREATE INDEX idx_agr_agricultor_firebase    ON AGR_AGRICULTOR(firebase_uid);
