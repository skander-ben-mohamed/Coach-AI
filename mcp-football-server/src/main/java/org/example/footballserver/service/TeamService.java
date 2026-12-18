package org.example.footballserver.service;

import lombok.AllArgsConstructor;
import org.example.footballserver.entities.Match;
import org.example.footballserver.entities.Player;
import org.example.footballserver.entities.Team;
import org.example.footballserver.repository.MatchRepository;
import org.example.footballserver.repository.PlayerRepository;
import org.example.footballserver.repository.TeamRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
public class TeamService implements ITeamService {

    private TeamRepository teamRepository;
    private PlayerRepository playerRepository;
    private MatchRepository matchRepository;

    @Override
    public List<Team> getAllTeams() {
        return teamRepository.findAll();
    }

    @Override
    public Team getTeam(Long id) {
        return teamRepository.findById(id).orElse(null);
    }

    @Override
    public Team addTeam(Team t) {
        t.setId(null);                 // always INSERT, never overwrite an existing row
        return teamRepository.save(t);
    }

    @Override
    public Team updateTeam(Long id, Team t) {
        Team existing = teamRepository.findById(id).orElse(null);
        if (existing == null) return null;
        existing.setName(t.getName());
        existing.setCity(t.getCity());
        existing.setStadium(t.getStadium());
        existing.setCoach(t.getCoach());
        existing.setFoundedYear(t.getFoundedYear());
        return teamRepository.save(existing);
    }

    /**
     * Deleting a team: its players become "free agents" (team = null)
     * and its matches are removed, otherwise MySQL refuses the DELETE (foreign keys).
     */
    @Override
    @Transactional
    public void deleteTeam(Long id) {
        List<Player> players = playerRepository.findByTeamId(id);
        for (Player p : players) {
            p.setTeam(null);
        }
        playerRepository.saveAll(players);

        List<Match> matches = matchRepository.findByHomeTeamIdOrAwayTeamIdOrderByMatchDateAsc(id, id);
        matchRepository.deleteAll(matches);

        teamRepository.deleteById(id);
    }
}
