package org.example.footballserver.repository;

import org.example.footballserver.entities.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeamRepository extends JpaRepository<Team, Long> {

    Optional<Team> findByNameIgnoreCase(String name);

    // "etoile" finds "Etoile Sahel FC": tolerant search for the LLM
    List<Team> findByNameContainingIgnoreCaseOrCityContainingIgnoreCase(String name, String city);
}
