package org.example.footballserver.tools;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.footballserver.dto.MatchView;
import org.example.footballserver.dto.StandingRow;
import org.example.footballserver.entities.Player;
import org.example.footballserver.entities.Team;
import org.example.footballserver.repository.MatchRepository;
import org.example.footballserver.repository.PlayerRepository;
import org.example.footballserver.repository.TeamRepository;
import org.example.footballserver.service.IMatchService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * MCP tools exposed on http://localhost:9090/mcp (Lab 3).
 * They are discovered automatically by the agent (port 8080) at startup.
 *
 * Every description says WHEN to use the tool and what it does NOT contain,
 * so the LLM can choose between this server (MySQL facts) and the RAG server (rules / documents).
 */
@Component
@AllArgsConstructor
@Slf4j
public class FootballTools {

    private TeamRepository teamRepository;
    private PlayerRepository playerRepository;
    private MatchRepository matchRepository;
    private IMatchService matchService;

    @McpTool(name = "getTeams", description = """
            Returns the 16 clubs of the Tunisian Ligue Professionnelle 1 (2026-2027): name, city, stadium, coach and founding year (null = not known).
            Use it for questions about which clubs exist, a club's stadium, city or coach.
            Does NOT contain rules, ticket prices or regulations.""")
    public List<Team> getTeams() {
        log.info("[MCP TOOL] getTeams");
        return teamRepository.findAll();
    }

    @McpTool(name = "getTeamSquad", description = """
            Returns the players of one club stored in the database (mainly its scorers) with position, nationality,
            goals, yellow cards and red cards (age, shirt number, assists, value and contract may be null = not known).
            Use it for questions about a club's players or its best scorer.""")
    public List<Player> getTeamSquad(
            @McpToolParam(description = "Club name or part of it, e.g. 'Espérance', 'Africain', 'Sfax' or 'Monastir'") String teamName) {
        log.info("[MCP TOOL] getTeamSquad({})", teamName);
        List<Long> teamIds = teamRepository
                .findByNameContainingIgnoreCaseOrCityContainingIgnoreCase(teamName, teamName)
                .stream().map(Team::getId).toList();
        if (teamIds.isEmpty()) return List.of();
        return playerRepository.findByTeamIdIn(teamIds);
    }

    @McpTool(name = "findPlayer", description = """
            Searches a player by name (or part of the name) and returns his club and full season statistics:
            goals, assists, yellow cards, red cards, market value (TND), contract end year.
            Use it before answering any question about a specific player (including suspension or transfer questions).""")
    public List<Player> findPlayer(
            @McpToolParam(description = "Player name or part of it, e.g. 'Mastouri'") String name) {
        log.info("[MCP TOOL] findPlayer({})", name);
        return playerRepository.findByFullNameContainingIgnoreCase(name);
    }

    @McpTool(name = "getTopScorers", description = """
            Returns the league's top scorers ranked by goals (then assists).
            Use it for 'who is the top scorer', 'best attackers', 'goal ranking'.""")
    public List<Player> getTopScorers(
            @McpToolParam(description = "How many players to return (use 5 if the user does not say)") int limit) {
        log.info("[MCP TOOL] getTopScorers({})", limit);
        int n = limit <= 0 ? 5 : limit;
        return playerRepository.findAllByOrderByGoalsDescAssistsDesc().stream().limit(n).toList();
    }

    @McpTool(name = "getStandings", description = """
            Returns the current league table computed from the played matches: rank, team, played, won, drawn, lost,
            goals for, goals against, goal difference and points. Clubs level on points are separated by the FTF rule:
            head-to-head points, then head-to-head goal difference, then goal difference, then goals scored.
            Use it for questions about the ranking, the leader, points or which team is last.
            It does NOT explain the rules of qualification or relegation (those are in the documents).""")
    public List<StandingRow> getStandings() {
        log.info("[MCP TOOL] getStandings");
        return matchService.computeStandings();
    }

    @McpTool(name = "getTeamMatches", description = """
            Returns all matches of one club: played ones with their score, scheduled ones with date and stadium, and POSTPONED ones.
            Use it for a club's results, form, or its next match.""")
    public List<MatchView> getTeamMatches(
            @McpToolParam(description = "Club name or part of it, e.g. 'Monastir'") String teamName) {
        log.info("[MCP TOOL] getTeamMatches({})", teamName);
        List<Team> teams = teamRepository.findByNameContainingIgnoreCaseOrCityContainingIgnoreCase(teamName, teamName);
        if (teams.isEmpty()) return List.of();
        Long id = teams.get(0).getId();
        return matchRepository.findByHomeTeamIdOrAwayTeamIdOrderByMatchDateAsc(id, id)
                .stream().map(MatchView::of).toList();
    }

    @McpTool(name = "getUpcomingMatches", description = """
            Returns the scheduled (not yet played) matches of the league, ordered by date, with the stadium.
            Use it for 'next matches', 'fixtures', 'calendar'.""")
    public List<MatchView> getUpcomingMatches() {
        log.info("[MCP TOOL] getUpcomingMatches");
        return matchRepository.findByStatusOrderByMatchDateAsc("SCHEDULED")
                .stream().map(MatchView::of).toList();
    }

    @McpTool(name = "getDisciplinaryReport", description = """
            Returns every player who has received at least one yellow or red card this season, with his card counts.
            Use it to know which players are close to a suspension. The suspension RULES themselves
            (how many cards = how many matches) are NOT here: they are in the disciplinary code document.""")
    public List<Player> getDisciplinaryReport() {
        log.info("[MCP TOOL] getDisciplinaryReport");
        return playerRepository.findByYellowCardsGreaterThanOrRedCardsGreaterThanOrderByYellowCardsDesc(0, 0);
    }
}
