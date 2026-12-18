package org.example.footballserver.service;

import lombok.AllArgsConstructor;
import org.example.footballserver.entities.Player;
import org.example.footballserver.entities.Team;
import org.example.footballserver.repository.PlayerRepository;
import org.example.footballserver.repository.TeamRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class PlayerService implements IPlayerService {

    private PlayerRepository playerRepository;
    private TeamRepository teamRepository;

    @Override
    public List<Player> getAllPlayers() {
        return playerRepository.findAll();
    }

    @Override
    public Player getPlayer(Long id) {
        return playerRepository.findById(id).orElse(null);
    }

    @Override
    public List<Player> searchByName(String name) {
        return playerRepository.findByFullNameContainingIgnoreCase(name);
    }

    @Override
    public Player addPlayer(Player p) {
        p.setId(null);
        p.setTeam(resolveTeam(p.getTeam()));
        return playerRepository.save(p);
    }

    @Override
    public Player updatePlayer(Long id, Player p) {
        Player existing = playerRepository.findById(id).orElse(null);
        if (existing == null) return null;
        existing.setFullName(p.getFullName());
        existing.setPosition(p.getPosition());
        existing.setShirtNumber(p.getShirtNumber());
        existing.setNationality(p.getNationality());
        existing.setAge(p.getAge());
        existing.setGoals(p.getGoals());
        existing.setAssists(p.getAssists());
        existing.setYellowCards(p.getYellowCards());
        existing.setRedCards(p.getRedCards());
        existing.setMarketValue(p.getMarketValue());
        existing.setContractEndYear(p.getContractEndYear());
        existing.setTeam(resolveTeam(p.getTeam()));
        return playerRepository.save(existing);
    }

    @Override
    public void deletePlayer(Long id) {
        playerRepository.deleteById(id);
    }

    // The frontend only sends {"team": {"id": 3}} -> we load the real Team from MySQL
    private Team resolveTeam(Team team) {
        if (team == null || team.getId() == null) return null;
        return teamRepository.findById(team.getId()).orElse(null);
    }
}
