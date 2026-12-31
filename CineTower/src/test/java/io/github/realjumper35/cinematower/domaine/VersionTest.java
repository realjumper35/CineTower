package io.github.realjumper35.cinematower.domaine;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VersionTest {

    @Test
    void une_version_garde_ses_deux_langues() {
        Version version = new Version(Optional.of("anglais"), Optional.of("français"));

        assertEquals("anglais", version.langueAudio().get());
        assertEquals("français", version.langueSousTitres().get());
    }

    // D-012 : la source ne donne pas toujours la langue.
    @Test
    void les_deux_langues_peuvent_etre_inconnues() {
        Version version = new Version(Optional.empty(), Optional.empty());

        assertTrue(version.langueAudio().isEmpty());
        assertTrue(version.langueSousTitres().isEmpty());
    }

    @Test
    void null_est_refuse_pour_chaque_langue() {
        assertThrows(IllegalArgumentException.class, () -> new Version(null, Optional.empty()));
        assertThrows(IllegalArgumentException.class, () -> new Version(Optional.empty(), null));
    }
}
