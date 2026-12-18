package org.example.footballserver.service;

import org.example.footballserver.dto.StandingRow;
import org.example.footballserver.entities.Match;

import java.util.List;

public interface IMatchService {
    List<Match> getAllMatches();
    Match getMatch(Long id);
    Match addMatch(Match m);
    Match updateMatch(Long id, Match m);
    void deleteMatch(Long id);
    List<StandingRow> computeStandings();
}
