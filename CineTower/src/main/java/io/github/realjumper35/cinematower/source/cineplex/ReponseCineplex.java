package io.github.realjumper35.cinematower.source.cineplex;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.List;

/**
 * Le JSON de Cineplex recopié en Java (des DTO), sans rien traduire.
 *
 * <p>Seuls les champs utiles sont déclarés ; Jackson ignore les autres. Les noms
 * sont ceux de Cineplex : c'est par eux que Jackson fait le lien.
 */
record ReponseCineplex(List<Cinema> cinemas) {

    record Cinema(long theatreId, List<Jour> dates) {
    }

    record Jour(List<Film> movies) {
    }

    record Film(long id, String name, boolean isEvent, String language, String subtitleLanguage,
                List<Experience> experiences) {
    }

    /** Un groupe de séances du même type : Regular, 3D… */
    record Experience(List<Session> sessions) {
    }

    record Session(Instant showStartDateTimeUtc, String ticketingUrl) {
    }

    // Un champ déclaré plus haut mais absent du JSON est une erreur : mieux vaut
    // une collecte échouée qu'une programmation fausse (D-003).
    private static final JsonMapper JSON = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
            .build();

    /** Lit le texte reçu de Cineplex. Lève une exception si ce n'est pas le JSON attendu. */
    static ReponseCineplex lire(String json) {
        return new ReponseCineplex(List.of(JSON.readValue(json, Cinema[].class)));
    }
}
