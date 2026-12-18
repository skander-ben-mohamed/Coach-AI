package org.example.footballserver.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

/**
 * A club of the Tunisian Ligue Professionnelle 1 (season 2026-2027).
 * One team has many players (@OneToMany) -> the "one" side of the relation.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    private String city;
    private String stadium;
    private String coach;
    private Integer foundedYear;   // null = not known

    // mappedBy = "team": the foreign key (team_id) lives in the PLAYER table.
    // @JsonIgnore avoids the infinite loop Team -> players -> team -> players ...
    @OneToMany(mappedBy = "team")
    @JsonIgnore
    private List<Player> players;
}
