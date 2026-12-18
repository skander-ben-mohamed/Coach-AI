package org.example.footballserver.service;

import org.example.footballserver.entities.Player;

import java.util.List;

public interface IPlayerService {
    List<Player> getAllPlayers();
    Player getPlayer(Long id);
    List<Player> searchByName(String name);
    Player addPlayer(Player p);
    Player updatePlayer(Long id, Player p);
    void deletePlayer(Long id);
}
