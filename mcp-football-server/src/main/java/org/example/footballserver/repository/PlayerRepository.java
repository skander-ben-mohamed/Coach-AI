package org.example.footballserver.repository;

import org.example.footballserver.entities.Player;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlayerRepository extends JpaRepository<Player, Long> {

    List<Player> findByFullNameContainingIgnoreCase(String name);

    List<Player> findByTeamId(Long teamId);

    List<Player> findByTeamIdIn(List<Long> teamIds);

    // Derived query: ORDER BY goals DESC, assists DESC
    List<Player> findAllByOrderByGoalsDescAssistsDesc();

    // Players with at least one card (disciplinary report)
    List<Player> findByYellowCardsGreaterThanOrRedCardsGreaterThanOrderByYellowCardsDesc(int yellow, int red);
}
