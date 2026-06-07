# Base de Conhecimento Agroclimático — AgroAlert

Cada bloco separado por "---" é indexado como um documento independente no vector store
e recuperado por similaridade semântica durante as consultas RAG.

---
SOJA — ESTRESSE TÉRMICO
A soja sofre estresse térmico quando a temperatura ultrapassa 35 °C de forma sustentada,
especialmente nas fases de floração (R1-R2) e enchimento de grãos (R5). Acima de 40 °C há
abortamento de flores e vagens, reduzindo a produtividade. Recomenda-se irrigação nas horas
mais frescas (início da manhã ou fim da tarde), evitar irrigação ao meio-dia e monitorar a
umidade do solo. Cultivares de ciclo precoce sofrem menos em ondas de calor tardias.

---
SOJA — DÉFICIT HÍDRICO E SECA
A soja é altamente sensível ao déficit hídrico durante a floração e o enchimento de grãos.
Umidade relativa do ar abaixo de 30% combinada com ausência de chuva por mais de 7 dias
indica risco severo de seca. Ações: priorizar irrigação suplementar, manter cobertura morta
(palhada) para reduzir evaporação, e evitar capinas que exponham o solo. Em sequeiro, o risco
de quebra de safra é alto e deve gerar alerta CRITICO.

---
MILHO — TEMPERATURA E POLINIZAÇÃO
No milho, temperaturas acima de 35 °C durante o pendoamento e a emissão de estilo-estigma
(boneca) reduzem a viabilidade do pólen e causam falhas de granação ("espigas falhadas").
A combinação de calor extremo com baixa umidade é particularmente danosa. Recomenda-se
irrigação no período crítico de florescimento e, quando possível, escalonar o plantio para
que o florescimento não coincida com o pico de calor do verão.

---
GEADA — RISCO PARA CULTURAS SENSÍVEIS
Temperaturas próximas ou abaixo de 3 °C ao nível do abrigo indicam risco de geada, pois a
temperatura na superfície das folhas pode ser vários graus menor. Café, citros e hortaliças
são muito sensíveis. Medidas de proteção: irrigação por aspersão antes do amanhecer, uso de
coberturas, manejo de plantas de cobertura e fumaça/aquecimento em áreas pequenas. Geadas em
regiões produtoras devem gerar alerta de nível ALTO ou CRITICO.

---
VENTO FORTE E VENDAVAL
Ventos acima de 60 km/h podem causar acamamento (tombamento) de culturas como milho e trigo,
quebra de galhos em fruteiras e danos a estruturas (estufas, telheiros, pivôs). Acima de
80 km/h o risco é crítico. Recomenda-se recolher equipamentos, reforçar estruturas, e adiar
pulverizações (deriva). Após o evento, inspecionar lavoura e drenagem.

---
CHUVA INTENSA E ALAGAMENTO
Precipitação acumulada elevada em curto período pode causar encharcamento, asfixia radicular,
lixiviação de nutrientes e proliferação de doenças fúngicas. Em solos mal drenados, o excesso
de água é tão prejudicial quanto a seca. Ações: garantir drenagem, adiar adubação nitrogenada
(perda por lixiviação), monitorar doenças e evitar tráfego de máquinas em solo saturado.

---
JANELAS DE PULVERIZAÇÃO
A pulverização de defensivos deve ser evitada com vento acima de 10 km/h (deriva), umidade
relativa abaixo de 55% (evaporação rápida das gotas) ou temperatura acima de 30 °C. As melhores
janelas costumam ser no início da manhã e fim da tarde. Sempre respeitar o período de carência
e as recomendações do receituário agronômico.

---
INTERPRETAÇÃO DE NÍVEIS DE RISCO
Os alertas do AgroAlert usam quatro níveis. BAIXO: condição de atenção, sem ação imediata.
MEDIO: monitorar de perto e planejar manejo. ALTO: tomar ação preventiva nas próximas horas.
CRITICO: ação imediata para evitar perda significativa de produção ou danos a estruturas.
O nível é definido pelas regras de alerta cadastradas e pela severidade da condição climática.