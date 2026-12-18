package org.example.footballserver;

import org.example.footballserver.entities.Match;
import org.example.footballserver.entities.Player;
import org.example.footballserver.entities.Team;
import org.example.footballserver.repository.MatchRepository;
import org.example.footballserver.repository.PlayerRepository;
import org.example.footballserver.repository.TeamRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.util.List;

@SpringBootApplication
public class McpFootballServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(McpFootballServerApplication.class, args);
    }

    /**
     * Initial MySQL data (Lab 1). Runs once at startup, only if the database is empty.
     *
     * REAL data of the Tunisian Ligue Professionnelle 1, season 2026-2027, as of 9 December 2026:
     *  - 16 clubs (stadiums: Wikipedia / La Presse; coach left null when it could not be verified)
     *  - 75 played matches with their real scores (Flashscore / BetExplorer / La Presse / Tunisie Numérique)
     *    -> the computed table matches the official LNFP standings of 9/12/2026
     *  - 93 scheduled matches (remaining games of matchdays 4, 9 and 10, then matchdays 11 to 21)
     *  - 44 real players: the league's known scorers (goal counts from the scorers' ranking after
     *    matchday 8, updated with the goals reported for the 9 December matches) and a few other squad players.
     *    Fields that the sources do not give (age, shirt number, assists, value, contract) are left null
     *    instead of being invented. Cards start at 0 so they can be edited live in the "Gestion" tab.
     */
    @Bean
    CommandLineRunner initData(TeamRepository teamRepo, PlayerRepository playerRepo, MatchRepository matchRepo) {
        return args -> {
            if (teamRepo.count() > 0) {
                System.out.println(">>> Data already present, seeding skipped");
                return;
            }

            // ---------- 1. Teams (16 clubs) ----------
            Team est = teamRepo.save(team("Espérance de Tunis", "Tunis", "Stade Hammadi-Agrebi (Radès)", null, 1919));
            Team ca = teamRepo.save(team("Club Africain", "Tunis", "Stade Hammadi-Agrebi (Radès)", "Maher Kanzari", 1920));
            Team ess = teamRepo.save(team("Étoile du Sahel", "Sousse", "Stade olympique de Sousse", null, 1925));
            Team css = teamRepo.save(team("CS Sfaxien", "Sfax", "Stade Taïeb-Mhiri", null, 1928));
            Team cab = teamRepo.save(team("CA Bizertin", "Bizerte", "Stade du 15-Octobre", null, 1928));
            Team usm = teamRepo.save(team("US Monastir", "Monastir", "Stade Mustapha-Ben-Jannet", null, 1923));
            Team st = teamRepo.save(team("Stade Tunisien", "Tunis (Le Bardo)", "Stade Hédi-Enneifer", null, 1948));
            Team usbg = teamRepo.save(team("US Ben Guerdane", "Ben Guerdane", "Stade du 7-Mars", null, 1994));
            Team jso = teamRepo.save(team("JS El Omrane", "Tunis (El Omrane)", "Stade Chedly-Zouiten", null, 1947));
            Team esz = teamRepo.save(team("ES Zarzis", "Zarzis", "Stade Abdessalem-Kazouz", null, 1934));
            Team esm = teamRepo.save(team("ES Métlaoui", "Métlaoui", "Stade municipal de Métlaoui", null, 1950));
            Team asm = teamRepo.save(team("AS Marsa", "La Marsa", "Stade Abdelaziz-Chtioui", null, 1939));
            Team ob = teamRepo.save(team("Olympique de Béja", "Béja", "Stade Boujemaa-Kmiti", null, 1929));
            Team cshl = teamRepo.save(team("CS Hammam-Lif", "Hammam-Lif", "Stade Bou-Kornine", "Chamseddine Dhaouadi", 1944));
            Team eshs = teamRepo.save(team("ES Hammam-Sousse", "Hammam-Sousse", "Stade Bou-Ali-Lahouar", null, null));
            Team pss = teamRepo.save(team("PS Sakiet Eddaïer", "Sakiet Eddaïer (Sfax)", "Stade Taïeb-Mhiri (Sfax)", null, null));

            // ---------- 2. Players ----------
            // p(fullName, position, nationality, goals, team)   (null = not given by the sources)
            playerRepo.saveAll(List.of(
                    // Espérance de Tunis
                    p("Hazem Mastouri", "FWD", "Tunisia", 4, est),
                    p("Moez Haj Ali", "MID", "Tunisia", 2, est),
                    p("Hamza Rafia", "MID", "Tunisia", 1, est),
                    p("Marouane Sahraoui", "DEF", "Tunisia", 1, est),
                    // Club Africain
                    p("Sadok Kadida", null, null, 3, ca),
                    p("Hamza Khadhraoui", null, null, 2, ca),
                    p("Ghaith Zaâlouni", null, null, 1, ca),
                    // Étoile du Sahel
                    p("Achraf Ben Dhiaf", null, null, 4, ess),
                    p("Oussema Abid", null, null, 3, ess),
                    // CS Sfaxien
                    p("Mohamed Trabelsi", null, null, 2, css),
                    p("Ali Maaloul", "DEF", "Tunisia", 2, css),
                    p("Josna Epifani", null, null, 2, css),
                    p("Jacques Mbé", null, null, 1, css),
                    // CA Bizertin
                    p("Alaeddine Dridi", null, null, 2, cab),
                    p("Achraf Ferchichi", null, null, 1, cab),
                    p("Mohamed Aziz Chaabane", null, "Tunisia", 1, cab),
                    // US Monastir
                    p("Ahmed Bouassida", null, null, 3, usm),
                    p("Raed Bouchniba", null, null, 3, usm),
                    p("Saleh Barhoumi", null, null, 2, usm),
                    p("Rayan Boukadida", null, null, 1, usm),
                    // Stade Tunisien
                    p("Fakhreddine Ben Youssef", "FWD", "Tunisia", 3, st),
                    p("Rafaeddine Riahi", null, null, 2, st),
                    p("Amadou Dia Ndiaye", null, null, 2, st),
                    p("Mohamed Amine Khemissi", null, null, 1, st),
                    // US Ben Guerdane
                    p("Ghazi Ayadi", null, null, 3, usbg),
                    p("Idriss Mhirsi", null, null, 2, usbg),
                    p("Daniel Oboh", null, null, 2, usbg),
                    // JS El Omrane
                    p("Ouday Belhaj", null, null, 3, jso),
                    // ES Zarzis
                    p("Hamdi Laabidi", null, null, 4, esz),
                    p("Hedi Jertila", null, null, 2, esz),
                    // ES Métlaoui
                    p("Oussema Naffati", null, null, 3, esm),
                    p("Brandon Nana", null, null, 1, esm),
                    p("Ayoub Tlili", null, null, 1, esm),
                    // AS Marsa
                    p("Nour Mani", null, null, 3, asm),
                    p("Koussay Maacha", null, null, 1, asm),
                    // Olympique de Béja
                    p("Mehrez Berrajeh", null, null, 1, ob),
                    p("Alpha Sidibé", null, null, 0, ob),
                    // CS Hammam-Lif
                    p("Chiheb Ben Fraj", null, null, 1, cshl),
                    p("Moez Ben Cherifia", "GK", "Tunisia", 0, cshl),
                    p("Aymen Abassi", null, null, 0, cshl),
                    // ES Hammam-Sousse
                    p("Nour El Beji", "DEF", null, 0, eshs),
                    p("Malek Baayou", "MID", null, 0, eshs),
                    // PS Sakiet Eddaïer
                    p("Mohamed Ali Omri", null, null, 3, pss),
                    p("Zied Aloui", null, null, 1, pss)
            ));

            // ---------- 3. Played matches (real scores) ----------
            // m(matchday, date, home, away, homeScore, awayScore)
            matchRepo.saveAll(List.of(
                    m(1, "2026-08-22", eshs, usm, 0, 0),
                    m(1, "2026-08-22", pss, jso, 2, 0),
                    m(1, "2026-08-22", st, css, 1, 1),
                    m(1, "2026-08-23", cab, asm, 1, 0),
                    m(1, "2026-08-23", est, ess, 3, 2),
                    m(1, "2026-08-23", esm, ca, 0, 1),
                    m(1, "2026-08-23", esz, ob, 1, 0),
                    m(1, "2026-09-20", usbg, cshl, 1, 0),
                    m(2, "2026-08-29", asm, pss, 0, 0),
                    m(2, "2026-08-29", ca, eshs, 1, 0),
                    m(2, "2026-08-29", css, esz, 2, 1),
                    m(2, "2026-08-29", usm, st, 2, 1),
                    m(2, "2026-08-30", ess, esm, 2, 1),
                    m(2, "2026-08-30", cshl, cab, 0, 1),
                    m(2, "2026-08-30", jso, est, 3, 1),
                    m(2, "2026-08-30", ob, usbg, 1, 2),
                    m(3, "2026-09-05", cab, ob, 1, 1),
                    m(3, "2026-09-05", pss, cshl, 1, 0),
                    m(3, "2026-09-06", est, asm, 2, 1),
                    m(3, "2026-09-06", ess, jso, 1, 1),
                    m(3, "2026-09-06", esm, eshs, 1, 0),
                    m(3, "2026-09-16", usbg, css, 1, 1),
                    m(3, "2026-09-16", esz, usm, 1, 2),
                    m(3, "2026-11-03", st, ca, 2, 1),
                    m(4, "2026-09-12", eshs, st, 1, 3),
                    m(4, "2026-09-12", usm, usbg, 3, 3),
                    m(4, "2026-09-13", cshl, est, 0, 1),
                    m(4, "2026-09-13", jso, esm, 1, 0),
                    m(4, "2026-09-13", ob, pss, 1, 1),
                    m(4, "2026-09-20", ca, esz, 1, 0),
                    m(4, "2026-09-20", css, cab, 2, 0),
                    m(5, "2026-10-10", usbg, ca, 2, 1),
                    m(5, "2026-10-10", cab, usm, 0, 0),
                    m(5, "2026-10-10", est, ob, 3, 1),
                    m(5, "2026-10-10", pss, css, 1, 0),
                    m(5, "2026-10-11", ess, cshl, 0, 1),
                    m(5, "2026-10-11", jso, asm, 0, 0),
                    m(5, "2026-10-11", esm, st, 1, 2),
                    m(5, "2026-10-11", esz, eshs, 2, 0),
                    m(6, "2026-10-17", eshs, usbg, 0, 2),
                    m(6, "2026-10-18", asm, esm, 3, 0),
                    m(6, "2026-10-18", cshl, jso, 1, 1),
                    m(6, "2026-10-18", usm, pss, 1, 0),
                    m(6, "2026-10-18", ob, ess, 1, 2),
                    m(6, "2026-10-29", ca, cab, 3, 2),
                    m(6, "2026-10-29", css, est, 0, 0),
                    m(6, "2026-10-29", st, esz, 1, 0),
                    m(7, "2026-10-23", asm, cshl, 1, 1),
                    m(7, "2026-10-23", usbg, st, 1, 0),
                    m(7, "2026-10-23", cab, eshs, 3, 1),
                    m(7, "2026-10-23", jso, ob, 0, 0),
                    m(7, "2026-11-07", est, usm, 1, 0),
                    m(7, "2026-11-07", ess, css, 1, 1),
                    m(7, "2026-11-07", pss, ca, 0, 0),
                    m(7, "2026-11-08", esm, esz, 2, 1),
                    m(8, "2026-11-20", eshs, pss, 0, 0),
                    m(8, "2026-11-20", cshl, esm, 0, 3),
                    m(8, "2026-11-20", ob, asm, 1, 1),
                    m(8, "2026-11-21", css, jso, 2, 1),
                    m(8, "2026-11-21", usm, ess, 2, 0),
                    m(8, "2026-11-21", st, cab, 1, 0),
                    m(8, "2026-11-22", ca, est, 0, 0),
                    m(8, "2026-11-22", esz, usbg, 1, 0),
                    m(9, "2026-11-28", cab, esz, 2, 1),
                    m(9, "2026-11-28", esm, usbg, 0, 3),
                    m(9, "2026-11-28", pss, st, 0, 1),
                    m(9, "2026-11-29", cshl, ob, 2, 1),
                    m(9, "2026-11-29", jso, usm, 0, 2),
                    m(9, "2026-12-09", est, eshs, 1, 0),
                    m(9, "2026-12-09", ess, ca, 1, 1),
                    m(10, "2026-12-05", eshs, ess, 0, 1),
                    m(10, "2026-12-05", esz, pss, 1, 1),
                    m(10, "2026-12-06", usbg, cab, 1, 1),
                    m(10, "2026-12-06", usm, asm, 2, 2),
                    m(10, "2026-12-06", ob, esm, 1, 1)
            ));

            // ---------- 4. Scheduled matches ----------
            // AS Marsa - Étoile du Sahel (matchday 4, 12/09/2026) was postponed and has no official new date:
            // stored with its original date and the status POSTPONED (not listed in the upcoming fixtures).
            matchRepo.saveAll(List.of(
                    postponed(m(4, "2026-09-12", asm, ess, null, null)),
                    m(9, "2026-12-10", asm, css, null, null),
                    m(10, "2026-12-12", ca, jso, null, null),
                    m(10, "2026-12-13", css, cshl, null, null),
                    m(10, "2026-12-13", st, est, null, null),
                    m(11, "2026-12-19", asm, ca, null, null),
                    m(11, "2026-12-19", est, esz, null, null),
                    m(11, "2026-12-19", ess, st, null, null),
                    m(11, "2026-12-19", cshl, usm, null, null),
                    m(11, "2026-12-19", jso, eshs, null, null),
                    m(11, "2026-12-19", esm, cab, null, null),
                    m(11, "2026-12-19", ob, css, null, null),
                    m(11, "2026-12-19", pss, usbg, null, null),
                    m(12, "2026-12-26", usbg, est, null, null),
                    m(12, "2026-12-26", cab, pss, null, null),
                    m(12, "2026-12-26", ca, cshl, null, null),
                    m(12, "2026-12-26", css, esm, null, null),
                    m(12, "2026-12-26", eshs, asm, null, null),
                    m(12, "2026-12-26", usm, ob, null, null),
                    m(12, "2026-12-26", st, jso, null, null),
                    m(12, "2026-12-26", esz, ess, null, null),
                    m(13, "2026-12-30", asm, st, null, null),
                    m(13, "2026-12-30", css, usm, null, null),
                    m(13, "2026-12-30", est, cab, null, null),
                    m(13, "2026-12-30", ess, usbg, null, null),
                    m(13, "2026-12-30", cshl, eshs, null, null),
                    m(13, "2026-12-30", jso, esz, null, null),
                    m(13, "2026-12-30", esm, pss, null, null),
                    m(13, "2026-12-30", ob, ca, null, null),
                    m(14, "2027-01-02", usbg, jso, null, null),
                    m(14, "2027-01-02", cab, ess, null, null),
                    m(14, "2027-01-02", ca, css, null, null),
                    m(14, "2027-01-02", eshs, ob, null, null),
                    m(14, "2027-01-02", esm, usm, null, null),
                    m(14, "2027-01-02", pss, est, null, null),
                    m(14, "2027-01-02", st, cshl, null, null),
                    m(14, "2027-01-02", esz, asm, null, null),
                    m(15, "2027-01-09", asm, usbg, null, null),
                    m(15, "2027-01-09", css, eshs, null, null),
                    m(15, "2027-01-09", est, esm, null, null),
                    m(15, "2027-01-09", ess, pss, null, null),
                    m(15, "2027-01-09", cshl, esz, null, null),
                    m(15, "2027-01-09", jso, cab, null, null),
                    m(15, "2027-01-09", usm, ca, null, null),
                    m(15, "2027-01-09", ob, st, null, null),
                    m(16, "2027-02-06", asm, cab, null, null),
                    m(16, "2027-02-06", ca, esm, null, null),
                    m(16, "2027-02-06", css, st, null, null),
                    m(16, "2027-02-06", ess, est, null, null),
                    m(16, "2027-02-06", cshl, usbg, null, null),
                    m(16, "2027-02-06", jso, pss, null, null),
                    m(16, "2027-02-06", usm, eshs, null, null),
                    m(16, "2027-02-06", ob, esz, null, null),
                    m(17, "2027-02-13", usbg, ob, null, null),
                    m(17, "2027-02-13", cab, cshl, null, null),
                    m(17, "2027-02-13", est, jso, null, null),
                    m(17, "2027-02-13", eshs, ca, null, null),
                    m(17, "2027-02-13", esm, ess, null, null),
                    m(17, "2027-02-13", pss, asm, null, null),
                    m(17, "2027-02-13", st, usm, null, null),
                    m(17, "2027-02-13", esz, css, null, null),
                    m(18, "2027-02-20", asm, est, null, null),
                    m(18, "2027-02-20", ca, st, null, null),
                    m(18, "2027-02-20", css, usbg, null, null),
                    m(18, "2027-02-20", eshs, esm, null, null),
                    m(18, "2027-02-20", cshl, pss, null, null),
                    m(18, "2027-02-20", jso, ess, null, null),
                    m(18, "2027-02-20", usm, esz, null, null),
                    m(18, "2027-02-20", ob, cab, null, null),
                    m(19, "2027-03-09", usbg, usm, null, null),
                    m(19, "2027-03-09", cab, css, null, null),
                    m(19, "2027-03-09", est, cshl, null, null),
                    m(19, "2027-03-09", ess, asm, null, null),
                    m(19, "2027-03-09", esm, jso, null, null),
                    m(19, "2027-03-09", pss, ob, null, null),
                    m(19, "2027-03-09", st, eshs, null, null),
                    m(19, "2027-03-09", esz, ca, null, null),
                    m(20, "2027-03-13", asm, jso, null, null),
                    m(20, "2027-03-13", ca, usbg, null, null),
                    m(20, "2027-03-13", css, pss, null, null),
                    m(20, "2027-03-13", eshs, esz, null, null),
                    m(20, "2027-03-13", cshl, ess, null, null),
                    m(20, "2027-03-13", usm, cab, null, null),
                    m(20, "2027-03-13", ob, est, null, null),
                    m(20, "2027-03-13", st, esm, null, null),
                    m(21, "2027-03-17", usbg, eshs, null, null),
                    m(21, "2027-03-17", cab, ca, null, null),
                    m(21, "2027-03-17", est, css, null, null),
                    m(21, "2027-03-17", ess, ob, null, null),
                    m(21, "2027-03-17", jso, cshl, null, null),
                    m(21, "2027-03-17", esm, asm, null, null),
                    m(21, "2027-03-17", pss, usm, null, null),
                    m(21, "2027-03-17", esz, st, null, null)
            ));

            System.out.println(">>> Seeded: " + teamRepo.count() + " teams, "
                    + playerRepo.count() + " players, " + matchRepo.count() + " matches");
        };
    }

    private static Team team(String name, String city, String stadium, String coach, Integer foundedYear) {
        return Team.builder().name(name).city(city).stadium(stadium).coach(coach).foundedYear(foundedYear).build();
    }

    private static Player p(String name, String position, String nationality, int goals, Team team) {
        return Player.builder().fullName(name).position(position).nationality(nationality)
                .goals(goals).yellowCards(0).redCards(0).team(team).build();
    }

    private static Match postponed(Match match) {
        match.setStatus("POSTPONED");
        return match;
    }

    private static Match m(int matchday, String date, Team home, Team away, Integer homeScore, Integer awayScore) {
        return Match.builder().matchday(matchday).matchDate(LocalDate.parse(date))
                .homeTeam(home).awayTeam(away).homeScore(homeScore).awayScore(awayScore)
                .status(homeScore == null ? "SCHEDULED" : "PLAYED").build();
    }
}
