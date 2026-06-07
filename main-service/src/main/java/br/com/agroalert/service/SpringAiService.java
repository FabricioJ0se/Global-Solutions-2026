package br.com.agroalert.service;

import br.com.agroalert.dto.DadoClimaticoDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * Camada de IA da aplicação, construída sobre o {@link ChatClient} do Spring AI.
 *
 * <p>O {@code ChatClient} já vem configurado em {@code AiConfig} com:</p>
 * <ul>
 *   <li>prompt de sistema agrícola;</li>
 *   <li>advisor de <b>RAG</b> ({@code QuestionAnswerAdvisor}) sobre a base de conhecimento;</li>
 *   <li><b>tooling</b> ({@code AgroAiTools}) que o modelo pode invocar para buscar clima/alertas reais.</li>
 * </ul>
 *
 * Esta classe apenas monta os prompts de domínio e delega ao modelo.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SpringAiService {

    private final ChatClient chatClient;

    /**
     * Consulta do agricultor com RAG: o advisor recupera trechos relevantes da base de
     * conhecimento e o modelo pode acionar ferramentas para dados atuais da propriedade.
     */
    public String consultarComIA(Long agricultorId, String query) {
        String userPrompt = """
                Pergunta do agricultor (id=%d): %s

                Responda com base na base de conhecimento agroclimático e, se a pergunta
                envolver uma propriedade específica, use as ferramentas para obter o clima
                ou os alertas mais recentes dela antes de responder.
                """.formatted(agricultorId, query);

        return chamar(userPrompt, "Não foi possível obter resposta da IA no momento. Verifique seus alertas manualmente.");
    }

    /**
     * Análise direta de um conjunto de dados climáticos para uma cultura (demonstra tooling +
     * conhecimento do domínio injetado por RAG).
     */
    public String analisarDadosClimaticos(DadoClimaticoDTO dado, String cultura) {
        String prompt = """
                Analise os seguintes dados climáticos para uma propriedade com cultura de %s:

                - Temperatura: %.1f°C
                - Umidade relativa: %.1f%%
                - Precipitação: %.1f mm
                - Velocidade do vento: %.1f km/h

                Avalie:
                1. Há risco para a cultura? (SIM/NÃO)
                2. Qual o nível de risco? (BAIXO/MEDIO/ALTO/CRITICO)
                3. Que ação o agricultor deve tomar?
                4. Há necessidade de irrigação, proteção ou outros cuidados?

                Responda de forma prática e objetiva.
                """.formatted(
                cultura,
                dado.getTemperatura()     != null ? dado.getTemperatura().doubleValue()     : 0.0,
                dado.getUmidade()         != null ? dado.getUmidade().doubleValue()         : 0.0,
                dado.getPrecipitacao()    != null ? dado.getPrecipitacao().doubleValue()    : 0.0,
                dado.getVelocidadeVento() != null ? dado.getVelocidadeVento().doubleValue() : 0.0);

        return chamar(prompt, "Análise de IA indisponível no momento.");
    }

    /**
     * Combina contexto externo (previsão do INPE, obtida via Feign) com dados locais e a base
     * de conhecimento para uma análise integrada.
     */
    public String analisarComContextoExterno(String dadosInpe, String dadosLocais, String cultura) {
        String prompt = """
                Você é um especialista em agrometeorologia. Combine as informações abaixo:

                ## Dados do INPE (previsão regional):
                %s

                ## Dados locais da propriedade:
                %s

                ## Cultura plantada: %s

                Forneça:
                1. Uma síntese das condições climáticas
                2. Riscos identificados para a cultura
                3. Recomendações para os próximos 7 dias
                4. Alertas que devem ser emitidos (se houver)
                """.formatted(dadosInpe, dadosLocais, cultura);

        return chamar(prompt, "Análise integrada indisponível no momento.");
    }

    private String chamar(String userPrompt, String fallback) {
        try {
            return chatClient.prompt()
                    .user(userPrompt)
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("Erro ao chamar o modelo via Spring AI: {}", e.getMessage(), e);
            return fallback;
        }
    }
}