package org.example.footballserver.controller;

import lombok.AllArgsConstructor;
import org.example.footballserver.entities.Team;
import org.example.footballserver.service.ITeamService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** REST CRUD used by the Management tab (Lab 1). */
@RestController
@RequestMapping("/api/teams")
@AllArgsConstructor
public class TeamController {

    private ITeamService service;

    @GetMapping
    public List<Team> getAll() {
        return service.getAllTeams();
    }

    @GetMapping("/{id}")
    public Team getOne(@PathVariable Long id) {
        return service.getTeam(id);
    }

    @PostMapping
    public Team add(@RequestBody Team t) {
        return service.addTeam(t);
    }

    @PutMapping("/{id}")
    public Team update(@PathVariable Long id, @RequestBody Team t) {
        return service.updateTeam(id, t);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.deleteTeam(id);
    }
}
