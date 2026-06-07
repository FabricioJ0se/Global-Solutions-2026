-- ============================================================
-- AgroAlert - V2 - Dados iniciais de regras de alerta
-- ============================================================

INSERT INTO REGRA_ALERTA (id, nome, condicao, nivel_risco, mensagem_padrao, ativa)
VALUES (SEQ_REGRA_ALERTA.NEXTVAL,
        'Temperatura Crítica Alta',
        'temperatura > 40',
        'CRITICO',
        'Temperatura extremamente alta detectada. Risco de queima de plantio e estresse hídrico severo.',
        1);

INSERT INTO REGRA_ALERTA (id, nome, condicao, nivel_risco, mensagem_padrao, ativa)
VALUES (SEQ_REGRA_ALERTA.NEXTVAL,
        'Temperatura Alta',
        'temperatura > 35',
        'ALTO',
        'Temperatura elevada. Monitorar irrigação e sombreamento das culturas sensíveis.',
        1);

INSERT INTO REGRA_ALERTA (id, nome, condicao, nivel_risco, mensagem_padrao, ativa)
VALUES (SEQ_REGRA_ALERTA.NEXTVAL,
        'Temperatura Abaixo do Congelamento',
        'temperatura < 0',
        'CRITICO',
        'Geada detectada! Proteja as culturas imediatamente com cobertura adequada.',
        1);

INSERT INTO REGRA_ALERTA (id, nome, condicao, nivel_risco, mensagem_padrao, ativa)
VALUES (SEQ_REGRA_ALERTA.NEXTVAL,
        'Seca Severa',
        'umidade < 20',
        'ALTO',
        'Umidade relativa muito baixa. Aumente a frequência de irrigação e monitore o estresse hídrico.',
        1);

INSERT INTO REGRA_ALERTA (id, nome, condicao, nivel_risco, mensagem_padrao, ativa)
VALUES (SEQ_REGRA_ALERTA.NEXTVAL,
        'Precipitação Intensa',
        'precipitacao > 50',
        'ALTO',
        'Chuva intensa registrada. Verificar drenagem e risco de erosão do solo.',
        1);

INSERT INTO REGRA_ALERTA (id, nome, condicao, nivel_risco, mensagem_padrao, ativa)
VALUES (SEQ_REGRA_ALERTA.NEXTVAL,
        'Vento Forte',
        'velocidade_vento > 60',
        'MEDIO',
        'Ventos fortes detectados. Verificar estruturas e tutores das plantas.',
        1);

INSERT INTO REGRA_ALERTA (id, nome, condicao, nivel_risco, mensagem_padrao, ativa)
VALUES (SEQ_REGRA_ALERTA.NEXTVAL,
        'Umidade Alta - Risco Fúngico',
        'umidade > 90',
        'MEDIO',
        'Umidade muito elevada. Risco de doenças fúngicas. Aplicar fungicida preventivo se necessário.',
        1);

COMMIT;
