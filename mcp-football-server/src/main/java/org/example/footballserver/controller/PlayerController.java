package org.example.footballserver.controller;

import lombok.AllArgsConstructor;
import org.example.footballserver.entities.Player;
import org.example.footballserver.service.IPlayerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** REST CRUD used by the Management tab (Lab 1). */
@RestController
@RequestMapping("/api/players")
@AllArgsConstructor
public class PlayerController {

    private IPlayerService service;

    @GetMapping
    public List<Player> getAll() {
        return service.getAllPlayers();
    }

    @GetMapping("/{id}")
    public Player getOne(@PathVariable Long id) {
        return service.getPlayer(id);
    }

    @GetMapping("/search")
    public List<Player> search(@RequestParam String name) {
        return service.searchByName(name);
    }

    @PostMapping
    public Player add(@RequestBody Player p) {
        return service.addPlayer(p);
    }

    @PutMapping("/{id}")
    public Player update(@PathVariable Long id, @RequestBody Player p) {
        return service.updatePlayer(id, p);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.deletePlayer(id);
    }
}
