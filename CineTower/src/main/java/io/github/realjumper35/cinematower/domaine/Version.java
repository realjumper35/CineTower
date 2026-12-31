package io.github.realjumper35.cinematower.domaine;

import java.util.Optional;

public record Version(Optional<String> langueAudio, Optional<String> langueSousTitres) {

    public Version {
        if (langueAudio == null) {
            throw new IllegalArgumentException("Langue audio inconnue : utiliser Optional.empty(), pas null");
        }

        if (langueSousTitres == null) {
            throw new IllegalArgumentException("Langue des sous-titres inconnue : utiliser Optional.empty(), pas null");
        }
    }
}
