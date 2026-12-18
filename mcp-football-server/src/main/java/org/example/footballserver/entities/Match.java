package org.example.footballserver.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * A league match between two teams.
 * Two @ManyToOne relations to the same entity (home team and away team).
 * Table renamed to "matches" because MATCH is a reserved word in MySQL.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "matches")
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int matchday;         // round number (1 to 10)
    private LocalDate matchDate;

    @ManyToOne
    private Team homeTeam;

    @ManyToOne
    private Team awayTeam;

    // null while the match has not been played
    private Integer homeScore;
    private Integer awayScore;

    private String status;        // "PLAYED" or "SCHEDULED"
}
