# Presentation guide (5 to 10 min)

## 1. Topic and architecture (2 min)

**Pitch:** "Coach AI is an assistant for the **real Tunisian Ligue Professionnelle 1 (2026-2027)**. Fans, journalists or club staff ask questions in natural language. Some answers are in the **database** (real scores, standings, scorers, calendar), others in the **official FTF regulations** (suspensions, tie-breakers, relegation, transfers), and the best questions need **both**."

Show the README diagram and say one sentence per microservice:
- **8080 agent-client**: the brain. It has no database and no RAG code. It only knows the tools that the two MCP servers publish.
- **9090 mcp-football-server**: MySQL with JPA. It serves a REST CRUD for the Management tab and `@McpTool` tools for the agent.
- **9091 mcp-rag-server**: it reads the official FTF PDFs, splits them into chunks, embeds them with Ollama and exposes one search tool.

Tables: `team` 1 ── * `player`, and `matches` with 2 `@ManyToOne` to `team` (home and away).

**Be ready for "where does the data come from?"**: results and fixtures from Flashscore / BetExplorer / Tunisian press (La Presse, Tunisie Numérique), state of 9 December 2026; scorers from the ranking published after matchday 8 plus the 9 December goals; documents downloaded from ftf.org.tn. Unknown player fields are empty on purpose: the project never invents data, and the agent says "not known".

## 2. Live demo (3 to 4 min): show the 9090 and 9091 consoles next to the browser

Facts you should know by heart (computed by the app on 9/12/2026):

| | |
|---|---|
| Top of the table | 1. US Ben Guerdane 21 pts (10 played) · 2. Espérance de Tunis 20 (9) · 3. US Monastir 19 · 4. Stade Tunisien 19 |
| Why Monastir is above Stade Tunisien | same points; FTF art. 22 puts head-to-head first, and Monastir beat Stade Tunisien 2-1 (29/08) |
| Bottom (relegation zone, 14th-16th, art. 33) | 14. CS Hammam-Lif 8 · 15. Olympique de Béja 5 · 16. ES Hammam-Sousse 2 |
| Top scorers | 4 goals: Hazem Mastouri (EST), Hamdi Laabidi (ES Zarzis), Achraf Ben Dhiaf (ESS) |
| Espérance's next match | matchday 10, **13/12/2026**, Stade Tunisien vs Espérance de Tunis |
| Postponed match | AS Marsa vs Étoile du Sahel (matchday 4), no new date yet |
| Yellow card rule | Code Disciplinaire, art. 12 / art. 30: 3 warnings → suspended for the next official match |

Suggested sequence (the sample buttons in the chat cover most of it):

| # | Type | Question | Expected behaviour |
|---|---|---|---|
| 1 | Greeting | *Bonjour, que peux-tu faire ?* | Direct answer, **no tool call** (both consoles stay silent) |
| 2 | MySQL | *Quel est le classement actuel de la Ligue 1 ?* | `getStandings` in the 9090 console, then a table of 16 clubs |
| 3 | Documents | *Combien d'avertissements entraînent une suspension selon le Code disciplinaire ?* | `searchFootballDocs` in the 9091 console; 3 warnings = 1 match; source `FTF_Code_Disciplinaire_Juillet2025.pdf, page N` |
| 4 | CRUD + mixed | In **Gestion**, set Hazem Mastouri's yellow cards to 3, save. Then ask *Hazem Mastouri peut-il jouer le prochain match de l'Espérance ?* | `findPlayer` (3 yellows) + `getTeamMatches` (13/12 vs Stade Tunisien) + `searchFootballDocs`: suspended for that match |
| 5 | Mixed | *Combien de clubs sont relégués en Ligue 2 et lesquels seraient relégués si le championnat s'arrêtait aujourd'hui ?* | Documents: 14th to 16th relegated (art. 33) + `getStandings`: Hammam-Lif, Béja, Hammam-Sousse |
| 6 | Mixed (bonus) | *Quels clubs joueraient la Ligue des champions CAF si la saison s'arrêtait maintenant ?* | Documents: champion and runner-up (art. 29) + standings: Ben Guerdane and Espérance |
| 7 | CRUD + agent | In **Matchs & classement**, enter a score for AS Marsa – CS Sfaxien (matchday 9), ✓, then ask *Qui est premier maintenant ?* | The table changes in the agent's answer |
| 8 | Off-topic | *Qui a gagné la Premier League anglaise en 2024 ?* | Polite refusal, no tool |
| 9 | Enhancement | Point to the "📄 Sources" line (file + page) in answers 3 to 6. Restart 9091: the console shows *VectorStore loaded from vectorstore.json (no re-indexing)* | |

Other good document questions: *Quelles sont les périodes d'enregistrement des joueurs (mercato) ?*, *Combien de joueurs étrangers peut-on inscrire sur la feuille de match en Ligue I ?*, *Combien de remplacements sont autorisés ?* (5, art. 14). Read the answer and the page it cites the day before, so you can confirm the numbers.

Tips:
- Open a fresh "Nouvelle conversation" before the demo and try every question once the morning of the evaluation (Gemini answers vary a little).
- The FTF texts are in French, so French questions retrieve better chunks. If a rule question returns `NO_RELEVANT_DOCUMENT`, lower `rag.similarity-threshold` to 0.4 and restart 9091 (no re-indexing needed).

## 3. Code explanation: likely questions and short answers

**JPA / REST (9090)**
- *`mappedBy` and `@JsonIgnore`?* The foreign key `team_id` is in `player`, so `Player.team` owns the relation and `Team.players` is the inverse side (`mappedBy = "team"`). `@JsonIgnore` breaks the JSON loop Team → players → team → …
- *Why `@Table(name = "matches")`?* `MATCH` is a reserved word in MySQL.
- *Why are the standings not a table?* They are derived data: computing them in `MatchService.computeStandings()` from the played matches means they can never be inconsistent with the scores. Ranking = points, then for tied clubs a head-to-head mini-table (points, goal difference), then goal difference and goals scored, as in art. 22 of the FTF *Règlements Sportifs*.
- *`CommandLineRunner`?* A `@Bean` run once after startup; it seeds only if `teamRepo.count() == 0`, because `ddl-auto=update` keeps the data. It contains the real results and fixtures; unknown player fields are `null` (wrapper types `Integer` / `Double` instead of `int` / `double`).
- *Layers?* `@RestController` → `I…Service` interface → `@Service` → `JpaRepository`. Derived queries (e.g. `findByFullNameContainingIgnoreCase`) are generated by Spring Data from the method name.
- *Deleting a team?* `TeamService.deleteTeam` frees its players (`team = null`) and deletes its matches first, otherwise MySQL rejects the DELETE because of foreign keys.

**MCP (9090 and 9091)**
- *`@McpTool` vs `@Tool`?* `@Tool` (Lab 2) is a local tool inside the same application. `@McpTool` publishes the method through the MCP protocol so another application can discover and call it.
- *Streamable HTTP?* `spring.ai.mcp.server.protocol=streamable`: the client sends JSON-RPC messages with `POST /mcp` (`initialize`, `tools/list`, `tools/call`).
- *Automatic discovery?* At startup, the agent's MCP client calls `tools/list` on both URLs in `application.properties`; `SyncMcpToolCallbackProvider` wraps every remote tool as a `ToolCallback`. That is why 9090 and 9091 must start first.
- *Why such long descriptions?* The LLM chooses a tool **only** from its name and description, so each description says when to use it and what it does NOT contain (for example, "no rules here, use the documents").
- *Why is the agent read-only?* A design choice: an LLM should not modify the data on its own; changes go through the Management tab (REST).

**RAG (9091)**
- *Pipeline?* `PathMatchingResourcePatternResolver` lists `classpath:docs/*` → `PagePdfDocumentReader` / `TextReader` → metadata (`source`, `category`; the PDF reader adds `page_number`) → `TokenTextSplitter` (chunkSize 300) → `vectorStore.add()` (Ollama `nomic-embed-text` computes one vector per chunk) → `save(vectorstore.json)`.
- *chunkSize = 300?* About one or two articles of the FTF regulations per chunk. Smaller chunks lose context; bigger ones mix several topics and blur the similarity.
- *topK = 5?* At most 5 chunks sent back to the LLM: enough for a mixed question, not too many tokens.
- *similarityThreshold = 0.5?* Cosine similarity between the question vector and each chunk; below 0.5 the chunk is ignored, so an off-topic query returns `NO_RELEVANT_DOCUMENT` instead of noise.
- *`spring.ai.model.chat=none`?* This server only needs embeddings; the text generation happens in the agent.
- *Naive RAG (Lab 4) vs agentic RAG (Lab 5)?* `QuestionAnswerAdvisor` searched the documents for **every** question. Here the search is a tool, and the agent decides **if** and **when** to call it.

**Agent (8080), `ChatController`**
- *System prompt?* It gives the role, the two tool families, the decision rules (greeting, facts, rules, mixed, off-topic), the anti-hallucination rules and the answer format (Sources line). `{today}` is filled at each request so "next match" is computed correctly.
- *Memory?* `MessageChatMemoryAdvisor` with the auto-configured `ChatMemory` (a message window of the last messages, stored in memory). Angular sends a `conversationId` (a UUID per tab), so each user has their own history. "Nouvelle conversation" calls `DELETE /agent/memory`.
- *ReAct loop?* Reason → Act → Observe. Spring AI sends the prompt plus the tool list to Gemini; if Gemini answers with a tool call, Spring AI runs it through MCP, appends the result and calls Gemini again, until it gets a final text. The 8080 console (advisor DEBUG) and the 9090/9091 consoles show each step.
- *How do you avoid hallucinations?* Strict prompt rules ("only tool results", "never invent"), temperature 0.2, the similarity threshold and the explicit `NO_RELEVANT_DOCUMENT` message.

**Frontend**
- Two tabs; the chat calls `/agent` and the Management tab calls `/api`. `proxy.conf.json` forwards `/agent` to 8080 and `/api` to 9090 (the backends also allow CORS for `http://localhost:4200`). Markdown answers are converted with `marked` and sanitized by Angular's `[innerHTML]`.
