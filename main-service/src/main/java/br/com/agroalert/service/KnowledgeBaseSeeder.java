package br.com.agroalert.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Indexa a base de conhecimento agroclimático no vector store quando a aplicação sobe.
 *
 * <p>O arquivo {@code resources/rag/base-conhecimento-agro.md} é dividido em blocos
 * (separados por linhas contendo apenas {@code ---}); cada bloco vira um {@link Document}
 * indexado por similaridade semântica e recuperado pelo {@code QuestionAnswerAdvisor} (RAG).</p>
 *
 * <p>O seeding é tolerante a falhas: se o Ollama não estiver rodando ou se a geração de
 * embeddings falhar, a aplicação continua subindo normalmente — apenas o RAG ficará sem
 * contexto até que o serviço de IA esteja disponível.</p>
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class KnowledgeBaseSeeder implements ApplicationRunner {

    private static final String KB_PATH = "rag/base-conhecimento-agro.md";

    private final VectorStore vectorStore;

    @Override
    public void run(ApplicationArguments args) {
        try {
            var resource = new ClassPathResource(KB_PATH);
            if (!resource.exists()) {
                log.warn("[RAG] Arquivo {} não encontrado no classpath. RAG sem contexto.", KB_PATH);
                return;
            }

            String conteudo = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);

            List<Document> documentos = new ArrayList<>();
            String[] blocos = conteudo.split("(?m)^---\\s*$");
            int ordem = 0;
            for (String bloco : blocos) {
                String texto = bloco.strip();
                // Ignora cabeçalho/explicação e blocos muito curtos
                if (texto.length() < 40 || texto.startsWith("# Base de Conhecimento")) {
                    continue;
                }
                documentos.add(new Document(texto, Map.of(
                        "source", KB_PATH,
                        "chunk", String.valueOf(ordem++))));
            }

            if (documentos.isEmpty()) {
                log.warn("[RAG] Nenhum documento extraído de {}.", KB_PATH);
                return;
            }

            vectorStore.add(documentos);
            log.info("[RAG] Base de conhecimento indexada: {} documentos no vector store.", documentos.size());

        } catch (Exception e) {
            log.error("[RAG] Falha ao indexar a base de conhecimento (a aplicação continua sem RAG): {}",
                    e.getMessage());
        }
    }

    /** Visível para testes. */
    static List<String> dividirEmBlocos(String conteudo) {
        return Arrays.stream(conteudo.split("(?m)^---\\s*$"))
                .map(String::strip)
                .filter(s -> s.length() >= 40)
                .toList();
    }
}