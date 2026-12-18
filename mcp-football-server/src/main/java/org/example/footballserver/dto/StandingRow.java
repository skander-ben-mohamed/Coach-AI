package org.example.footballserver.dto;

/**
 * One line of the league table (computed from the PLAYED matches, not stored in MySQL).
 */
public record StandingRow(
        int rank,
        String team,
        int played,
        int won,
        int drawn,
        int lost,
        int goalsFor,
        int goalsAgainst,
        int goalDifference,
        int points) {
}
