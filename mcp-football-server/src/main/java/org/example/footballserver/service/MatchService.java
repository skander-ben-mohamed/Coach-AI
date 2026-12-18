package org.example.footballserver.service;

import lombok.AllArgsConstructor;
import org.example.footballserver.dto.StandingRow;
import org.example.footballserver.entities.Match;
import org.example.footballserver.entities.Team;
import org.example.footballserver.repository.MatchRepository;
import org.example.footballserver.repository.TeamRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@AllArgsConstructor
public class MatchService implements IMatchService {

    private MatchRepository matchRepository;
    private TeamRepository teamRepository;

    @Override
    public List<Match> getAllMatches() {
        return matchRepository.findAllByOrderByMatchdayAscMatchDateAsc();
    }

    @Override
    public Match getMatch(Long id) {
        return matchRepository.findById(id).orElse(null);
    }

    @Override
    public Match addMatch(Match m) {
        m.setId(null);
        m.setHomeTeam(resolveTeam(m.getHomeTeam()));
        m.setAwayTeam(resolveTeam(m.getAwayTeam()));
        m.setStatus(computeStatus(m));
        return matchRepository.save(m);
    }

    /** Used by the Management tab to record a result (e.g. 2 - 1). */
    @Override
    public Match updateMatch(Long id, Match m) {
        Match existing = matchRepository.findById(id).orElse(null);
        if (existing == null) return null;
        existing.setMatchday(m.getMatchday());
        existing.setMatchDate(m.getMatchDate());
        if (m.getHomeTeam() != null) existing.setHomeTeam(resolveTeam(m.getHomeTeam()));
        if (m.getAwayTeam() != null) existing.setAwayTeam(resolveTeam(m.getAwayTeam()));
        existing.setHomeScore(m.getHomeScore());
        existing.setAwayScore(m.getAwayScore());
        existing.setStatus(computeStatus(existing));
        return matchRepository.save(existing);
    }

    @Override
    public void deleteMatch(Long id) {
        matchRepository.deleteById(id);
    }

    /**
     * League table computed from PLAYED matches.
     * Points (FTF Règlements Sportifs, art. 16): win = 3, draw = 1, loss = 0.
     * Ranking of tied clubs (art. 22): 1) points, 2) points in the matches between the tied clubs,
     * 3) goal difference in those matches, then (simplified here) 4) overall goal difference, 5) goals scored.
     * Criteria 2 and 3 are computed on a "mini-table" made only of the matches between the tied clubs.
     */
    @Override
    public List<StandingRow> computeStandings() {
        // teamName -> [played, won, drawn, lost, goalsFor, goalsAgainst]
        Map<String, int[]> table = new LinkedHashMap<>();
        for (Team t : teamRepository.findAll()) {
            table.put(t.getName(), new int[6]);
        }

        List<Match> played = matchRepository.findByStatus("PLAYED");
        for (Match m : played) {
            int[] home = table.get(m.getHomeTeam().getName());
            int[] away = table.get(m.getAwayTeam().getName());
            int hs = m.getHomeScore();
            int as = m.getAwayScore();

            home[0]++; away[0]++;
            home[4] += hs; home[5] += as;
            away[4] += as; away[5] += hs;

            if (hs > as)      { home[1]++; away[3]++; }
            else if (hs < as) { away[1]++; home[3]++; }
            else              { home[2]++; away[2]++; }
        }

        List<StandingRow> rows = new ArrayList<>();
        table.forEach((team, s) -> rows.add(new StandingRow(
                0, team, s[0], s[1], s[2], s[3], s[4], s[5], s[4] - s[5], s[1] * 3 + s[2])));

        // Head-to-head mini-table for every group of clubs level on points
        Map<String, int[]> h2h = new HashMap<>();   // team -> [h2hPoints, h2hGoalDifference]
        Map<Integer, Set<String>> byPoints = new HashMap<>();
        rows.forEach(r -> byPoints.computeIfAbsent(r.points(), k -> new HashSet<>()).add(r.team()));
        rows.forEach(r -> h2h.put(r.team(), new int[2]));
        for (Match m : played) {
            String home = m.getHomeTeam().getName();
            String away = m.getAwayTeam().getName();
            Set<String> group = byPoints.get(table.get(home)[1] * 3 + table.get(home)[2]);
            if (group == null || group.size() < 2 || !group.contains(away)) continue;
            int hs = m.getHomeScore();
            int as = m.getAwayScore();
            h2h.get(home)[0] += hs > as ? 3 : (hs == as ? 1 : 0);
            h2h.get(away)[0] += as > hs ? 3 : (as == hs ? 1 : 0);
            h2h.get(home)[1] += hs - as;
            h2h.get(away)[1] += as - hs;
        }

        rows.sort(Comparator.comparingInt(StandingRow::points).reversed()
                .thenComparing(Comparator.comparingInt((StandingRow r) -> h2h.get(r.team())[0]).reversed())
                .thenComparing(Comparator.comparingInt((StandingRow r) -> h2h.get(r.team())[1]).reversed())
                .thenComparing(Comparator.comparingInt(StandingRow::goalDifference).reversed())
                .thenComparing(Comparator.comparingInt(StandingRow::goalsFor).reversed()));

        // Add the rank (1, 2, 3...) once the list is sorted
        List<StandingRow> ranked = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            StandingRow r = rows.get(i);
            ranked.add(new StandingRow(i + 1, r.team(), r.played(), r.won(), r.drawn(), r.lost(),
                    r.goalsFor(), r.goalsAgainst(), r.goalDifference(), r.points()));
        }
        return ranked;
    }

    private String computeStatus(Match m) {
        return (m.getHomeScore() != null && m.getAwayScore() != null) ? "PLAYED" : "SCHEDULED";
    }

    private Team resolveTeam(Team team) {
        if (team == null || team.getId() == null) return null;
        return teamRepository.findById(team.getId()).orElse(null);
    }
}
