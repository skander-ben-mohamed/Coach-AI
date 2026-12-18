package org.example.mcpragserver.tools;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * MCP tool exposed on http://localhost:9091/mcp (Lab 5: Agentic RAG).
 * The agent decides itself WHEN to call it (unlike the "naive RAG" QuestionAnswerAdvisor of Lab 4,
 * which searched the documents for every question).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class FootballKnowledgeTools {

    private final VectorStore vectorStore;

    @Value("${rag.top-k}")
    private int topK;

    @Value("${rag.similarity-threshold}")
    private double similarityThreshold;

    @McpTool(name = "searchFootballDocs", description = """
            Searches the OFFICIAL documents of the Tunisian Football Federation (FTF) that govern the Ligue Professionnelle 1
            (texts are in French, so French keywords work best, e.g. 'avertissements suspension', 'joueurs étrangers'):
            - Règlements Généraux, Règlements Sportifs and Réglementation du Football Professionnel (édition juillet 2025):
              licences, transfer periods (périodes d'enregistrement), foreign players, match sheet, substitutions,
              points, ranking tie-breakers, relegation, CAF qualification, forfeits, stadium access and tickets;
            - Code Disciplinaire (édition juillet 2025): yellow card accumulation, red cards and suspensions,
              fines in dinars for players and clubs, closed-door matches, appeals;
            - (if present) the IFAB Laws of the Game.
            Each excerpt starts with its source (file name and page).
            Does NOT contain any player, club statistic, score, ranking or match date: use the database tools for those.""")
    public String searchFootballDocs(
            @McpToolParam(description = "The question or keywords to search for, e.g. 'suspension après trois avertissements'") String query) {

        List<Document> documents = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(query)
                        .topK(topK)
                        .similarityThreshold(similarityThreshold)
                        .build());

        // Console log: lets us show the retrieved chunks and their scores during the demo
        log.info("[MCP TOOL] searchFootballDocs(\"{}\") -> {} chunk(s)", query, documents.size());
        documents.forEach(d -> log.info("   score={} source={}", d.getScore(), sourceOf(d)));

        if (documents.isEmpty()) {
            return "NO_RELEVANT_DOCUMENT: the official documents do not contain this information.";
        }

        return documents.stream()
                .map(d -> "[Source: " + sourceOf(d) + "]\n" + d.getText())
                .collect(Collectors.joining("\n---\n"));
    }

    /** "FTF_Code_Disciplinaire_Juillet2025.pdf, page 12" (enhancement: display sources). */
    private String sourceOf(Document d) {
        Object source = d.getMetadata().getOrDefault("source", "unknown");
        Object page = d.getMetadata().get("page_number");
        return page != null ? source + ", page " + page : source.toString();
    }
}
