package br.com.agroalert.config;

import br.com.agroalert.service.AgroAiTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração central do Spring AI.
 *
 * <p>Reúne os três recursos avançados exigidos:</p>
 * <ul>
 *   <li><b>RAG</b> — {@link QuestionAnswerAdvisor} recupera trechos relevantes da base de
 *       conhecimento agroclimático ({@link #vectorStore}) e injeta no prompt antes da chamada ao modelo.</li>
 *   <li><b>Tooling</b> — os métodos {@code @Tool} de {@link AgroAiTools} são registrados como
 *       ferramentas padrão do {@link ChatClient}; o modelo decide quando invocá-los para
 *       buscar dados reais (clima/alertas) da plataforma.</li>
 *   <li><b>MCP</b> — as mesmas ferramentas são expostas por um servidor MCP
 *       ({@code spring-ai-starter-mcp-server-webmvc}) via {@link #agroToolCallbackProvider},
 *       permitindo que clientes MCP externos (Claude Desktop, MCP Inspector) as consumam.</li>
 * </ul>
 */
@Configuration
public class AiConfig {

    private static final String SYSTEM_PROMPT = """
            Você é um assistente agrícola especialista em clima e culturas brasileiras.
            Responda SEMPRE em português, de forma clara e objetiva para agricultores.
            Use o contexto fornecido (base de conhecimento agroclimático) para embasar as respostas.
            Quando precisar de dados atuais de clima ou alertas de uma propriedade, utilize as
            ferramentas disponíveis. Alerte sobre riscos e sugira ações preventivas práticas.
            Se não houver contexto suficiente, diga isso honestamente em vez de inventar.
            """;

    /**
     * Vector store em memória usado para RAG. Os embeddings são gerados pelo
     * {@link EmbeddingModel} autoconfigurado pelo starter da OpenAI.
     */
    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }

    /**
     * ChatClient já configurado com prompt de sistema, advisor de RAG e as ferramentas (tooling).
     */
    @Bean
    public ChatClient chatClient(ChatClient.Builder builder,
                                 VectorStore vectorStore,
                                 AgroAiTools agroAiTools) {
        return builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(QuestionAnswerAdvisor.builder(vectorStore).build())
                .defaultTools(agroAiTools)
                .build();
    }

    /**
     * Expõe os métodos {@code @Tool} de {@link AgroAiTools} como ferramentas do servidor MCP.
     */
    @Bean
    public ToolCallbackProvider agroToolCallbackProvider(AgroAiTools agroAiTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(agroAiTools)
                .build();
    }
}