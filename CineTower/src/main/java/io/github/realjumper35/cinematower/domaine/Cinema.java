package io.github.realjumper35.cinematower.domaine;

import java.time.ZoneId;


public record Cinema(
        String identifiant,
        String nom,
        ZoneId fuseau
) {

    public Cinema {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Un cinéma doit avoir un nom");
        }
        if (identifiant == null || identifiant.isBlank()) {
            throw new IllegalArgumentException("Un cinéma doit avoir un identifiant");
        }
        if (fuseau == null) {
            throw new IllegalArgumentException("Un cinéma doit avoir un fuseau");
        }
    }
}
