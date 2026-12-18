package org.example.footballserver.controller;

import lombok.AllArgsConstructor;
import org.example.footballserver.dto.StandingRow;
import org.example.footballserver.entities.Match;
import org.example.footballserver.service.IMatchService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** REST CRUD used by the Management tab (Lab 1). */
@RestController
@RequestMapping("/api")
@AllArgsConstructor
public class MatchController {

    private IMatchService service;

    @GetMapping("/matches")
    public List<Match> getAll() {
        return service.getAllMatches();
    }

    @GetMapping("/matches/{id}")
    public Match getOne(@PathVariable Long id) {
        return service.getMatch(id);
    }

    @PostMapping("/matches")
    public Match add(@RequestBody Match m) {
        return service.addMatch(m);
    }

    @PutMapping("/matches/{id}")
    public Match update(@PathVariable Long id, @RequestBody Match m) {
        return service.updateMatch(id, m);
    }

    @DeleteMapping("/matches/{id}")
    public void delete(@PathVariable Long id) {
        service.deleteMatch(id);
    }

    @GetMapping("/standings")
    public List<StandingRow> standings() {
        return service.computeStandings();
    }
}
