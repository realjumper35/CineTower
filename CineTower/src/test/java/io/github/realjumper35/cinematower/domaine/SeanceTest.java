package io.github.realjumper35.cinematower.domaine;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SeanceTest {

    // Vendredi 18 décembre 2026, 19 h 30 à Montréal.
    private static final Instant DEBUT = Instant.parse("2026-12-19T00:30:00Z");

    private static final Fiche VERITY = new Fiche("cineplex-38401", "Verity",
            new Version(Optional.of("anglais"), Optional.empty()), false);

    @Test
    void une_seance_garde_les_donnees_qu_on_lui_donne() {
        Seance seance = new Seance(DEBUT, VERITY, Optional.of("https://exemple.test/reserver"));

        assertEquals(DEBUT, seance.debut());
        assertEquals(VERITY, seance.fiche());
        assertEquals("https://exemple.test/reserver", seance.lienReservation().get());
    }

    @Test
    void une_seance_peut_ne_pas_avoir_de_lien() {
        Seance seance = new Seance(DEBUT, VERITY, Optional.empty());

        assertTrue(seance.lienReservation().isEmpty());
    }

    @Test
    void null_est_refuse_partout() {
        assertThrows(IllegalArgumentException.class, () -> new Seance(null, VERITY, Optional.empty()));
        assertThrows(IllegalArgumentException.class, () -> new Seance(DEBUT, null, Optional.empty()));
        assertThrows(IllegalArgumentException.class, () -> new Seance(DEBUT, VERITY, null));
    }
}
