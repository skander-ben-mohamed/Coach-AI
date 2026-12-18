package org.example.agentclient.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * Microservice 1: the "brain" of the application (Lab 2 + Lab 5).
 * - no database, no RAG code: every tool comes from the two MCP servers (9090 and 9091)
 * - SyncMcpToolCallbackProvider = all the tools discovered at startup on both servers
 * - MessageChatMemoryAdvisor = conversation history, one history per conversationId
 *
 * ReAct loop: for each question, Spring AI sends (system prompt + history + question + tool list) to Gemini.
 * If Gemini answers "call tool X", Spring AI calls X through MCP, sends the result back to Gemini,
 * and repeats until Gemini produces a final text answer.
 */
@RestController
@CrossOrigin(origins = "http://localhost:4200")
public class ChatController {

    private static final String SYSTEM_PROMPT = """
            You are "Coach AI", an assistant for the Tunisian Ligue Professionnelle 1 (16 clubs, season 2026-2027),
            organised by the FTF and the LNFP. Today's date is {today}.

            You have two families of remote tools:
            1. DATABASE tools (MySQL): getTeams, getTeamSquad, findPlayer, getTopScorers, getStandings,
               getTeamMatches, getUpcomingMatches, getDisciplinaryReport.
               They give the FACTS of the season: clubs, stadiums, coaches, players, goals, cards,
               scores, standings and the match calendar. Some player fields (age, shirt number, assists,
               market value, contract) may be null: that means the value is not known, say so.
            2. DOCUMENT tool: searchFootballDocs. It searches the OFFICIAL FTF documents (written in French):
               Règlements Généraux / Règlements Sportifs / Réglementation du Football Professionnel and the
               Code Disciplinaire (editions of July 2025). It gives the RULES: transfer periods, foreign players,
               match sheet, substitutions, points, tie-breakers, relegation, CAF places, forfeits,
               card suspensions, fines, stadium access.
               Query it with French keywords (e.g. "trois avertissements suspension", "joueurs étrangers Ligue I").

            How to decide:
            - Greetings, thanks, or "what can you do?": answer directly, WITHOUT calling any tool.
            - A question about facts: use the database tools.
            - A question about rules: use searchFootballDocs.
            - A MIXED question (for example "a player has 3 yellow cards: will he play the next match?",
              "how many clubs are relegated and who is in the relegation zone today?",
              "which clubs would qualify for the CAF competitions if the season ended now?"):
              first get the facts from the database, then the rule from the documents,
              then combine them and explain your reasoning in one or two sentences.
            - You may call several tools, one after the other, before answering.

            Strict rules:
            - Only use the information returned by the tools. Do not complete them with your general knowledge
              about Tunisian football (it may be outdated): the database is the reference for this season.
            - If the tools return nothing, an empty list or NO_RELEVANT_DOCUMENT, answer that you do not have
              this information in the database or in the official documents. Never invent a number, a name or a rule.
            - If the question is not about Tunisian football / the Ligue Professionnelle 1 (another league,
              politics, cooking, maths, general culture...), politely refuse without calling any tool, and say
              what you can help with.
            - You cannot modify the data. If the user asks to add, change or delete something, tell them
              to use the Management tab.

            Answer format:
            - Reply in the same language as the question (French or English), clearly and briefly, in Markdown.
              Use a table for the standings or for lists of players.
            - When you used searchFootballDocs, finish with a line starting with "📄 **Sources:**" followed by
              the sources you actually used, copied from the [Source: ...] headers (file name and page),
              and quote the article number when the excerpt shows it.
            - When you used database tools, add a line starting with "🗄️ **Data:**" followed by the names of
              the database tools you called.
            """;

    private final ChatClient chatClient;
    private final ChatMemory chatMemory;

    public ChatController(ChatClient.Builder builder,
                          ChatMemory chatMemory,
                          SyncMcpToolCallbackProvider mcpTools) {
        this.chatMemory = chatMemory;
        this.chatClient = builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultToolCallbacks(mcpTools)
                .build();
    }

    /**
     * GET /agent?message=...&conversationId=...
     * The Angular app generates one conversationId per browser tab: each tab has its own memory.
     */
    @GetMapping("/agent")
    public String chat(@RequestParam String message,
                       @RequestParam(defaultValue = "default") String conversationId) {
        return chatClient.prompt()
                .system(s -> s.param("today", LocalDate.now().toString()))
                .user(message)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }

    /** DELETE /agent/memory?conversationId=...  ("New conversation" button) */
    @DeleteMapping("/agent/memory")
    public void clearMemory(@RequestParam(defaultValue = "default") String conversationId) {
        chatMemory.clear(conversationId);
    }
}
