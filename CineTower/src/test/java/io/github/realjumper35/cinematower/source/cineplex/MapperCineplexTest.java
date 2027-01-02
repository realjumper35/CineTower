package io.github.realjumper35.cinematower.source.cineplex;

import io.github.realjumper35.cinematower.domaine.Fiche;
import io.github.realjumper35.cinematower.domaine.Seance;
import io.github.realjumper35.cinematower.domaine.Version;
import org.junit.jupiter.api.Test;
import tools.jackson.core.JacksonException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Les fichiers showtimes-*.json sont de vraies réponses, enregistrées avec Bruno le
// 2027-01-01 (cinéma 9195). Aucun appel réseau ici.
class MapperCineplexTest {

    private static final Optional<String> AUCUNE = Optional.empty();

    @Test
    void toutes_les_seances_de_tous_les_jours_sont_lues() throws IOException {
        List<Seance> seances = seancesDe("showtimes-9195.json");

        assertEquals(158, seances.size());
        assertEquals(11, fiches(seances).size());
    }

    @Test
    void une_seance_porte_son_instant_et_son_lien() throws IOException {
        Seance premiere = seancesDe("showtimes-9195-un-jour.json").getFirst();

        // 11 h 30 à Montréal = 16 h 30 UTC.
        assertEquals(Instant.parse("2027-01-02T16:30:00Z"), premiere.debut());
        assertEquals("cineplex-61587", premiere.fiche().identifiant());
        assertEquals("Avengers: Docteur Doom", premiere.fiche().titre());
        assertTrue(premiere.lienReservation().orElseThrow().contains("VistaSessionId=237366"));
    }

    // D-012
    @Test
    void la_vo_et_la_vf_sont_deux_fiches() throws IOException {
        List<Seance> seances = seancesDe("showtimes-9195.json");

        assertEquals(new Version(Optional.of("Anglais"), AUCUNE), fiche(seances, "cineplex-37998").version());
        assertEquals(new Version(Optional.of("Français"), AUCUNE), fiche(seances, "cineplex-61003").version());
    }

    @Test
    void les_sous_titres_sont_lus() throws IOException {
        Fiche king = fiche(seancesDe("showtimes-9195.json"), "cineplex-62457");

        assertEquals(new Version(Optional.of("Hindi"), Optional.of("Anglais")), king.version());
    }

    // Exemples FABRIQUÉS : ces cas n'existent pas dans les réponses enregistrées.

    @Test
    void un_evenement_devient_une_fiche_ponctuelle_et_une_langue_vide_reste_inconnue() {
        Fiche opera = seancesDuJson(json("\"isEvent\": true,", "")).getFirst().fiche();

        assertTrue(opera.ponctuelle());
        assertEquals(new Version(AUCUNE, AUCUNE), opera.version());
    }

    @Test
    void un_champ_attendu_mais_absent_est_une_erreur() {
        assertThrows(JacksonException.class, () -> ReponseCineplex.lire(json("", "")));
    }

    @Test
    void une_page_html_a_la_place_du_json_est_une_erreur() {
        assertThrows(JacksonException.class, () -> ReponseCineplex.lire("<html>Accès refusé</html>"));
    }

    private static String json(String evenement, String langue) {
        return """
                [{"theatreId": 9195, "dates": [{"movies": [{
                  "id": 1, "name": "Macbeth", %s "language": "%s", "subtitleLanguage": "",
                  "experiences": [{"sessions": [
                    {"showStartDateTimeUtc": "2027-01-09T18:00:00Z", "ticketingUrl": ""}]}]
                }]}]}]
                """.formatted(evenement, langue);
    }

    private static List<Seance> seancesDe(String fichier) throws IOException {
        try (InputStream flux = MapperCineplexTest.class.getResourceAsStream("/cineplex/" + fichier)) {
            return seancesDuJson(new String(flux.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private static List<Seance> seancesDuJson(String json) {
        return MapperCineplex.versSeances(ReponseCineplex.lire(json));
    }

    private static Set<Fiche> fiches(List<Seance> seances) {
        Set<Fiche> fiches = new HashSet<>();
        for (Seance seance : seances) {
            fiches.add(seance.fiche());
        }
        return fiches;
    }

    private static Fiche fiche(List<Seance> seances, String identifiant) {
        return fiches(seances).stream()
                .filter(fiche -> fiche.identifiant().equals(identifiant))
                .findFirst().orElseThrow();
    }
}
