package io.github.realjumper35.cinematower.domaine;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CollecteTest {

    private static final Cinema ANGRIGNON =
            new Cinema("cineplex-9195", "Carrefour Angrignon", ZoneId.of("America/Toronto"));
    private static final Instant CE_MATIN = Instant.parse("2026-12-18T11:00:00Z");
    private static final Seance SEANCE = new Seance(
            Instant.parse("2026-12-19T00:30:00Z"),
            new Fiche("cineplex-38401", "Verity", new Version(Optional.of("anglais"), Optional.empty()), false),
            Optional.empty());

    @Test
    void une_collecte_reussie_garde_ses_seances() {
        Collecte.Reussie collecte = new Collecte.Reussie(ANGRIGNON, CE_MATIN, List.of(SEANCE));

        assertEquals(List.of(SEANCE), collecte.seances());
    }

    @Test
    void une_collecte_echouee_garde_sa_raison() {
        Collecte.Echouee collecte = new Collecte.Echouee(ANGRIGNON, CE_MATIN, "Cineplex ne répond pas");

        assertEquals("Cineplex ne répond pas", collecte.raison());
    }

    // D-011 : une collecte ne change jamais. C'est le rôle de List.copyOf.
    @Test
    void vider_la_liste_de_depart_ne_change_pas_la_collecte() {
        List<Seance> liste = new ArrayList<>();
        liste.add(SEANCE);
        Collecte.Reussie collecte = new Collecte.Reussie(ANGRIGNON, CE_MATIN, liste);

        liste.clear();

        assertEquals(1, collecte.seances().size());
    }

    @Test
    void les_donnees_absentes_sont_refusees() {
        assertThrows(IllegalArgumentException.class, () -> new Collecte.Reussie(null, CE_MATIN, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Collecte.Reussie(ANGRIGNON, null, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Collecte.Reussie(ANGRIGNON, CE_MATIN, null));
        assertThrows(IllegalArgumentException.class, () -> new Collecte.Echouee(null, CE_MATIN, "panne"));
        assertThrows(IllegalArgumentException.class, () -> new Collecte.Echouee(ANGRIGNON, null, "panne"));
        assertThrows(IllegalArgumentException.class, () -> new Collecte.Echouee(ANGRIGNON, CE_MATIN, " "));
    }
}
