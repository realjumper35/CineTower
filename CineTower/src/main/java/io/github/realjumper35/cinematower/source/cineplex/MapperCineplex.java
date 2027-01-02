package io.github.realjumper35.cinematower.source.cineplex;

import io.github.realjumper35.cinematower.domaine.Fiche;
import io.github.realjumper35.cinematower.domaine.Seance;
import io.github.realjumper35.cinematower.domaine.Version;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Traduit la réponse de Cineplex vers le domaine : la couche anti-corruption (D-002).
 * Après elle, plus rien ne sait que la donnée vient de Cineplex.
 */
final class MapperCineplex {

    private MapperCineplex() {
    }

    /** Déplie cinéma → jour → film → type de séance → séance en une seule liste. */
    static List<Seance> versSeances(ReponseCineplex reponse) {
        List<Seance> seances = new ArrayList<>();

        for (ReponseCineplex.Cinema cinema : reponse.cinemas()) {
            for (ReponseCineplex.Jour jour : cinema.dates()) {
                for (ReponseCineplex.Film film : jour.movies()) {
                    Fiche fiche = versFiche(film);
                    for (ReponseCineplex.Experience experience : film.experiences()) {
                        for (ReponseCineplex.Session session : experience.sessions()) {
                            seances.add(new Seance(session.showStartDateTimeUtc(), fiche,
                                    texteOuVide(session.ticketingUrl())));
                        }
                    }
                }
            }
        }

        return seances;
    }

    private static Fiche versFiche(ReponseCineplex.Film film) {
        // Le préfixe évite de confondre deux sources qui utiliseraient le même numéro.
        String identifiant = "cineplex-" + film.id();
        Version version = new Version(texteOuVide(film.language()), texteOuVide(film.subtitleLanguage()));
        return new Fiche(identifiant, film.name(), version, film.isEvent());
    }

    /** Cineplex écrit "" quand il ne sait pas ; le domaine veut un Optional vide. */
    private static Optional<String> texteOuVide(String texte) {
        if (texte == null || texte.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(texte);
    }
}
