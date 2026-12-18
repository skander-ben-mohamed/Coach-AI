package org.example.footballserver.service;

import org.example.footballserver.entities.Team;

import java.util.List;

public interface ITeamService {
    List<Team> getAllTeams();
    Team getTeam(Long id);
    Team addTeam(Team t);
    Team updateTeam(Long id, Team t);
    void deleteTeam(Long id);
}
