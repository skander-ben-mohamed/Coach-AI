package org.example.mcpragserver.rag;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RAG ingestion (Lab 4 / Lab 5), executed once at startup:
 *   read (TextReader / PagePdfDocumentReader) -> add metadata -> split (TokenTextSplitter) -> embed + store (VectorStore)
 *
 * Enhancement "persistent VectorStore": the result is saved to vectorstore.json,
 * so the next startup reloads it instead of calling Ollama again for every chunk.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class IngestionService {

    private final SimpleVectorStore vectorStore;

    @Value("${rag.chunk-size}")
    private int chunkSize;

    @Value("${rag.vectorstore.file}")
    private String vectorStoreFile;

    @Value("${rag.reindex}")
    private boolean reindex;

    @PostConstruct
    public void ingestion() {
        File file = new File(vectorStoreFile);

        // 1. Fast path: the index already exists on disk -> load it
        if (file.exists() && !reindex) {
            vectorStore.load(file);
            log.info(">>> VectorStore loaded from {} (no re-indexing)", file.getAbsolutePath());
            return;
        }

        // 2. Read EVERY document placed in src/main/resources/docs (PDF or TXT).
        //    The official FTF documents are downloaded there (see README): no file name is hardcoded.
        List<Document> documents = new ArrayList<>();
        try {
            Resource[] resources = new PathMatchingResourcePatternResolver().getResources("classpath:docs/*");
            for (Resource resource : resources) {
                String name = resource.getFilename();
                if (name == null) continue;
                String lower = name.toLowerCase();
                if (lower.endsWith(".pdf")) {
                    documents.addAll(withMetadata(new PagePdfDocumentReader(resource).read(), name, categoryOf(lower)));
                } else if (lower.endsWith(".txt") || lower.endsWith(".md")) {
                    documents.addAll(withMetadata(new TextReader(resource).read(), name, categoryOf(lower)));
                } else {
                    continue;
                }
                log.info(">>> Read {}", name);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot list classpath:docs/*", e);
        }
        if (documents.isEmpty()) {
            log.warn(">>> No document found in src/main/resources/docs: download the FTF PDFs first (see README)");
            return;   // nothing saved, so the next startup tries again
        }
        log.info(">>> {} documents/pages read", documents.size());

        // 3. Split into chunks of ~chunkSize tokens (the metadata is copied to every chunk)
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(chunkSize)
                .build();
        List<Document> chunks = splitter.apply(documents);
        log.info(">>> {} chunks created (chunkSize = {})", chunks.size(), chunkSize);

        // 4. Embed (Ollama) + store, then save to disk
        vectorStore.add(chunks);
        vectorStore.save(file);
        log.info(">>> Ingestion finished, VectorStore saved to {}", file.getAbsolutePath());
    }

    /** Category metadata deduced from the file name (used for display / filtering). */
    private String categoryOf(String fileName) {
        if (fileName.contains("disciplin")) return "discipline";
        if (fileName.contains("lois") || fileName.contains("laws")) return "laws_of_the_game";
        if (fileName.contains("reglement")) return "regulations";
        return "other";
    }

    /**
     * Copies each document with two extra metadata entries.
     * "source" is displayed to the user (enhancement: show sources).
     * The PDF reader already adds "page_number" to each page.
     */
    private List<Document> withMetadata(List<Document> docs, String source, String category) {
        List<Document> result = new ArrayList<>();
        for (Document d : docs) {
            Map<String, Object> metadata = new HashMap<>(d.getMetadata());
            metadata.put("source", source);
            metadata.put("category", category);
            result.add(new Document(d.getText(), metadata));
        }
        return result;
    }
}
