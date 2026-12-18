package org.example.mcpragserver.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class VectorStoreConfig {

    /**
     * In-memory vector store. The EmbeddingModel (Ollama nomic-embed-text) turns each chunk into a vector.
     * We return the concrete type SimpleVectorStore because it has save(File) / load(File),
     * used by IngestionService to persist the index (RAG enhancement).
     */
    @Bean
    public SimpleVectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }
}
