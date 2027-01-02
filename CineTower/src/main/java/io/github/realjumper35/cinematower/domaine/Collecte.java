package io.github.realjumper35.cinematower.domaine;

import java.time.Instant;
import java.util.List;

public sealed interface Collecte {

    Cinema cinema();

    Instant instant();

    record Reussie(Cinema cinema, Instant instant, List<Seance> seances) implements Collecte {

        public Reussie {
            if (cinema == null) {
                throw new IllegalArgumentException("Une collecte doit avoir un cinéma");
            }
            if (instant == null) {
                throw new IllegalArgumentException("Une collecte doit avoir un instant");
            }
            if (seances == null) {
                throw new IllegalArgumentException("Une collecte réussie doit avoir une liste de séances");
            }
            seances = List.copyOf(seances);
        }
    }

    record Echouee(Cinema cinema, Instant instant, String raison) implements Collecte {

        public Echouee {
            if (cinema == null) {
                throw new IllegalArgumentException("Une collecte doit avoir un cinéma");
            }
            if (instant == null) {
                throw new IllegalArgumentException("Une collecte doit avoir un instant");
            }
            if (raison == null || raison.isBlank()) {
                throw new IllegalArgumentException("Une collecte échouée doit avoir une raison");
            }
        }
    }


}
