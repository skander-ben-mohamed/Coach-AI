# ⚽ Coach AI: Agentic RAG for the Tunisian Ligue Professionnelle 1

![Coach AI](docs-images/coach-ai-portfolio.png)

Final project for Spring Boot, Spring AI and Agentic RAG (Polytechnique Sousse, 5th year Data Science).

The assistant answers questions about the **real Tunisian Ligue Professionnelle 1, season 2026-2027** (16 clubs). For each question it decides on its own to:
- query **MySQL** (clubs, players, goals, cards, scores, standings, calendar),
- search the **official FTF documents** (Règlements Généraux / Sportifs, Code Disciplinaire),
- **combine both** (e.g. "Hazem Mastouri has 3 yellow cards: can he play Espérance's next match?"),
- or answer **directly** (greetings) / **refuse** (off-topic questions).

> **Data as of 9 December 2026.** Results and fixtures: Flashscore, BetExplorer, La Presse, Tunisie Numérique.
> Scorers: scorers' ranking after matchday 8 (Tunisie-Tribune) plus the goals reported for the 9 December matches.
> Player fields the sources do not give (age, number, assists, value, contract) are **left empty, not invented**.
> Cards start at 0 so they can be changed live in the Gestion tab.

---

## Architecture

```
 Angular (4200)  ── /agent ──►  agent-client (8080)  ──►  Gemini (LLM, ReAct loop)
    │                              │  ChatClient + ChatMemory + system prompt
    │                              │  SyncMcpToolCallbackProvider
    │                              ├── POST /mcp ──►  mcp-football-server (9090) ── JPA ──► MySQL football_db
    │                              └── POST /mcp ──►  mcp-rag-server (9091) ── similarity ──► SimpleVectorStore (Ollama embeddings)
    └── /api (REST CRUD) ─────────────────────────►  mcp-football-server (9090)
```

| Folder | Port | Role |
|---|---|---|
| `agent-client` | 8080 | Microservice 1: the brain. ChatClient, memory, system prompt. **No database, no RAG code.** Connects to both MCP servers. |
| `mcp-football-server` | 9090 | Microservice 2: MySQL with JPA. REST CRUD `/api/...` for the Management tab plus 8 `@McpTool` tools for the agent. |
| `mcp-rag-server` | 9091 | Microservice 3: reads every PDF/TXT in `docs/` (the official FTF documents), splits it into a VectorStore and exposes `searchFootballDocs` as an `@McpTool`. |
| `football-ui` | 4200 | Angular 17: **Chat IA** tab (8080) and **Gestion** tab (9090). |

### MySQL tables (`football_db`)
- `team`: name, city, stadium, coach, founded year (coach / year empty when not verified)
- `player`: position, number, nationality, age, goals, assists, yellow/red cards, market value, contract end year, **team_id** (`@ManyToOne`)
- `matches`: matchday, date, **home_team_id**, **away_team_id** (two `@ManyToOne`), scores, status (PLAYED / SCHEDULED / POSTPONED)

Seeded by a `CommandLineRunner`: **16 clubs, 44 real players, 75 played matches** (matchdays 1 to 10, real scores),
**93 scheduled matches** (rest of matchdays 9-10, then 11 to 21) and 1 postponed match (AS Marsa – Étoile du Sahel, matchday 4).

The standings are **computed** from the played matches (they are not stored), with the official FTF rules
(*Règlements Sportifs*, art. 16 and 22): 3/1/0 points, then for clubs level on points: head-to-head points,
head-to-head goal difference, goal difference, goals scored.
Points, played, W-D-L and goals are identical to the official LNFP table of 9/12/2026. The order of two tied pairs
(US Monastir / Stade Tunisien, ES Métlaoui / ES Zarzis) can differ from some press tables, because the press
does not apply the head-to-head criterion during the season.

### Documents (`mcp-rag-server/src/main/resources/docs`): official, to download
The documents are **not** in the zip (they are the FTF's PDFs): download them into `docs/` before the first start of 9091.

| Save as | Official source |
|---|---|
| `FTF_Reglements_Generaux_Juillet2025.pdf` | FTF, *Règlements Généraux* edition July 2025, which also contains the *Règlements Sportifs* and the *Réglementation du Football Professionnel*: https://www.ftf.org.tn/fr/wp-content/uploads/2025/08/REGLEMENTS-GENERAUX-Juillet2025-1.pdf |
| `FTF_Code_Disciplinaire_Juillet2025.pdf` | FTF, *Code Disciplinaire* edition July 2025: https://www.ftf.org.tn/fr/wp-content/uploads/2025/08/Code-Disciplinaire-Juillet2025.pdf |
| `IFAB_Lois_du_Jeu_2025-26.pdf` *(optional)* | IFAB, *Lois du Jeu 2025/26* (French): https://downloads.theifab.com/downloads/lois-du-jeu-2025-26?l=fr |

Any `.pdf`, `.txt` or `.md` file put in this folder is indexed (no file name is hardcoded in `IngestionService`).
The PDFs are large: the first ingestion (Ollama embeddings) takes a few minutes; later starts reload `vectorstore.json`.

### RAG enhancements implemented
1. **Display sources**: each chunk carries `source` + `page_number` metadata; the tool returns `[Source: file, page N]` and the agent ends its answer with a "📄 Sources" line, shown in the chat.
2. **Persistent VectorStore**: the first startup embeds the documents and saves `vectorstore.json`; later startups reload it instead of re-indexing.

---

## Prerequisites
- JDK 17+, Maven (or the provided `mvnw`), Node 18+ and npm
- MySQL running on `localhost:3306` (user `root` / password `root`; change it in `mcp-football-server/src/main/resources/application.properties`)
- Ollama running on `localhost:11434` with the embedding model: `ollama pull nomic-embed-text`
- A Gemini API key in the environment variable **`GEMINI_API_KEY`**

## Start order (4 terminals)

```bash
# 1. Data MCP server + REST (creates football_db and seeds it on the first run)
cd mcp-football-server && ./mvnw spring-boot:run

# 2. RAG MCP server (first run: ingestion with Ollama, then vectorstore.json is saved)
cd mcp-rag-server && ./mvnw spring-boot:run

# 3. Agent (MUST start after 9090 and 9091: it discovers their tools at startup)
export GEMINI_API_KEY=your_key            # Windows PowerShell: $env:GEMINI_API_KEY="your_key"
cd agent-client && ./mvnw spring-boot:run

# 4. Angular
cd football-ui && npm install && npm start   # http://localhost:4200
```

In IntelliJ, add `GEMINI_API_KEY=...` in *Run > Edit Configurations > Environment variables* of `AgentClientApplication`.

## Useful resets
- **Re-seed the database** (required when you switch from the old demo data): `DROP DATABASE football_db;` then restart 9090.
  The console prints `>>> Seeded: 16 teams, 44 players, 169 matches`.
- **Re-index the documents** (required after replacing the old demo docs by the FTF PDFs): delete `mcp-rag-server/vectorstore.json` (or set `rag.reindex=true`) and restart 9091.

## Quick API checks
```
GET http://localhost:9090/api/teams
GET http://localhost:9090/api/players
GET http://localhost:9090/api/standings
GET http://localhost:8080/agent?message=Bonjour
```

See **GUIDE_PRESENTATION.md** for the demo script and the code-explanation preparation.
