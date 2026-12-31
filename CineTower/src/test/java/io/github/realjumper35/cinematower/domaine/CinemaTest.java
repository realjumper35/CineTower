package io.github.realjumper35.cinematower.domaine;

import org.junit.jupiter.api.Test;

import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CinemaTest {

    private static final ZoneId TORONTO = ZoneId.of("America/Toronto");

    @Test
    void un_cinema_garde_les_donnees_qu_on_lui_donne() {
        Cinema angrignon = new Cinema("cineplex-9195", "Carrefour Angrignon", TORONTO);

        assertEquals("cineplex-9195", angrignon.identifiant());
        assertEquals("Carrefour Angrignon", angrignon.nom());
        assertEquals(TORONTO, angrignon.fuseau());
    }

    @Test
    void le_numero_22_de_deux_compagnies_donne_deux_cinemas_differents() {
        Cinema chezCineplex = new Cinema("cineplex-22", "Cinéma A", TORONTO);
        Cinema chezLandmark = new Cinema("landmark-22", "Cinéma A", TORONTO);

        assertNotEquals(chezCineplex, chezLandmark);
    }

    @Test
    void un_cinema_sans_identifiant_est_refuse() {
        assertThrows(IllegalArgumentException.class, () -> new Cinema(null, "Carrefour Angrignon", TORONTO));
        assertThrows(IllegalArgumentException.class, () -> new Cinema("  ", "Carrefour Angrignon", TORONTO));
    }

    @Test
    void un_cinema_sans_nom_est_refuse() {
        assertThrows(IllegalArgumentException.class, () -> new Cinema("cineplex-9195", null, TORONTO));
        assertThrows(IllegalArgumentException.class, () -> new Cinema("cineplex-9195", "  ", TORONTO));
    }

    @Test
    void un_cinema_sans_fuseau_est_refuse() {
        assertThrows(IllegalArgumentException.class, () -> new Cinema("cineplex-9195", "Carrefour Angrignon", null));
    }
}
