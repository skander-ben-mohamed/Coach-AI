package org.example.footballserver.dto;

import org.example.footballserver.entities.Match;

/**
 * Compact, LLM-friendly view of a match (team names instead of full Team objects).
 */
public record MatchView(
        Long id,
        int matchday,
        String date,
        String homeTeam,
        String awayTeam,
        String stadium,
        String score,
        String status) {

    public static MatchView of(Match m) {
        String score = "PLAYED".equals(m.getStatus())
                ? m.getHomeScore() + " - " + m.getAwayScore()
                : ("POSTPONED".equals(m.getStatus()) ? "postponed (new date not set yet)" : "not played yet");
        return new MatchView(
                m.getId(),
                m.getMatchday(),
                String.valueOf(m.getMatchDate()),
                m.getHomeTeam().getName(),
                m.getAwayTeam().getName(),
                m.getHomeTeam().getStadium(),
                score,
                m.getStatus());
    }
}
