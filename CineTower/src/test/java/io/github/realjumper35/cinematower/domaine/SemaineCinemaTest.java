package io.github.realjumper35.cinematower.domaine;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Les noms des tests sont la spécification de SemaineCinema.
//
// Repères, décembre 2026 :
//   semaine du 18 : ven. 18 → jeu. 24
//   semaine du 25 : ven. 25 → jeu. 31
class SemaineCinemaTest {

    private static final ZoneId TORONTO = ZoneId.of("America/Toronto");
    private static final ZoneId VANCOUVER = ZoneId.of("America/Vancouver");

    private static final LocalDate VENDREDI_18 = LocalDate.of(2026, 12, 18);
    private static final LocalDate VENDREDI_25 = LocalDate.of(2026, 12, 25);

    // --- semaineDu(...) : à faire passer en premier ---

    @Test
    void un_vendredi_est_le_premier_jour_de_sa_semaine() {
        Instant vendrediSoir = le(18, 19, 30, TORONTO);

        SemaineCinema semaine = SemaineCinema.semaineDu(vendrediSoir, TORONTO);

        assertEquals(VENDREDI_18, semaine.vendredi());
    }

    @Test
    void un_mercredi_appartient_a_la_semaine_commencee_le_vendredi_precedent() {
        Instant mercrediSoir = le(23, 19, 30, TORONTO);

        SemaineCinema semaine = SemaineCinema.semaineDu(mercrediSoir, TORONTO);

        assertEquals(VENDREDI_18, semaine.vendredi());
    }

    @Test
    void un_jeudi_appartient_a_la_semaine_commencee_le_vendredi_precedent() {
        Instant jeudiSoir = le(24, 19, 30, TORONTO);

        SemaineCinema semaine = SemaineCinema.semaineDu(jeudiSoir, TORONTO);

        assertEquals(VENDREDI_18, semaine.vendredi());
    }

    // D-005 : un même instant peut tomber dans deux semaines différentes,
    // selon le cinéma d'où on le regarde.
    @Test
    void la_semaine_se_determine_dans_le_fuseau_du_cinema() {
        // Jeudi 24, 23 h 30 à Vancouver = vendredi 25, 2 h 30 à Toronto.
        Instant instant = le(24, 23, 30, VANCOUVER);

        assertEquals(VENDREDI_18, SemaineCinema.semaineDu(instant, VANCOUVER).vendredi());
        assertEquals(VENDREDI_25, SemaineCinema.semaineDu(instant, TORONTO).vendredi());
    }

    // --- precedente() ---

    @Test
    void la_semaine_precedente_commence_sept_jours_plus_tot() {
        SemaineCinema semaineDu25 = new SemaineCinema(VENDREDI_25);

        assertEquals(new SemaineCinema(VENDREDI_18), semaineDu25.precedente());
    }

    // --- contient(...) ---

    @Test
    void une_seance_du_jeudi_soir_est_dans_la_semaine_et_celle_du_vendredi_suivant_non() {
        SemaineCinema semaineDu18 = new SemaineCinema(VENDREDI_18);

        assertTrue(semaineDu18.contient(le(24, 22, 0, TORONTO), TORONTO));
        assertFalse(semaineDu18.contient(le(25, 13, 0, TORONTO), TORONTO));
    }

    @Test
    void une_seance_du_jeudi_d_avant_n_est_pas_dans_la_semaine() {
        SemaineCinema semaineDu18 = new SemaineCinema(VENDREDI_18);

        assertFalse(semaineDu18.contient(le(17, 22, 0, TORONTO), TORONTO));
    }

    // --- Constructeur : à faire passer en dernier ---

    @Test
    void une_semaine_qui_ne_commence_pas_un_vendredi_est_refusee() {
        LocalDate mercredi = LocalDate.of(2026, 12, 23);

        assertThrows(IllegalArgumentException.class, () -> new SemaineCinema(mercredi));
    }

    /** L'instant qui correspond à ce jour de décembre 2026, à cette heure, dans ce fuseau. */
    private static Instant le(int jour, int heure, int minute, ZoneId fuseau) {
        return LocalDateTime.of(2026, 12, jour, heure, minute)
                .atZone(fuseau)
                .toInstant();
    }
}
