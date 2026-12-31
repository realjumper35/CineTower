package io.github.realjumper35.cinematower.domaine;

import java.time.Instant;
import java.util.Optional;

/**
 * Un film projeté à un moment précis. Le cinéma n'est pas ici : c'est la
 * Collecte qui le porte.
 */
public record Seance(
        Instant debut,
        Fiche fiche,
        Optional<String> lienReservation
) {

    public Seance {
        if (debut == null) {
            throw new IllegalArgumentException("Une séance doit avoir un début");
        }

        // À FAIRE 2 : refuser une fiche absente, puis un lienReservation null.
        if (fiche == null) {
            throw new IllegalArgumentException("Une séance doit avoir une fiche");
        }
        if (lienReservation == null) {
            throw new IllegalArgumentException("Une séance doit avoir un lien de réservation (vide si aucun)");
        }
    }
}
