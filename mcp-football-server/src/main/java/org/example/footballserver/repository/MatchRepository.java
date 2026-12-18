package org.example.footballserver.repository;

import org.example.footballserver.entities.Match;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MatchRepository extends JpaRepository<Match, Long> {

    List<Match> findAllByOrderByMatchdayAscMatchDateAsc();

    List<Match> findByStatus(String status);

    List<Match> findByStatusOrderByMatchDateAsc(String status);

    // All matches where the team plays at home OR away
    List<Match> findByHomeTeamIdOrAwayTeamIdOrderByMatchDateAsc(Long homeTeamId, Long awayTeamId);
}
