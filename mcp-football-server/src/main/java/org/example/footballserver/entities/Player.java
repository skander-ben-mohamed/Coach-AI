package org.example.footballserver.entities;

import jakarta.persistence.*;
import lombok.*;

/**
 * A player and his season statistics.
 * Many players belong to one team (@ManyToOne) -> the table PLAYER holds the team_id column.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;
    private String position;      // GK, DEF, MID, FWD (null = not known)
    private Integer shirtNumber;  // null = not known
    private String nationality;
    private Integer age;          // null = not known

    // Season statistics
    private int goals;
    private Integer assists;      // null = not published by the sources used
    private int yellowCards;
    private int redCards;

    private Double marketValue;   // in Tunisian dinars (TND), null = not known
    private Integer contractEndYear;  // last year of the contract, null = not known

    @ManyToOne
    private Team team;
}
