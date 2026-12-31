package io.github.realjumper35.cinematower.domaine;

import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FicheTest {

    private static final Version ANGLAIS = new Version(Optional.of("anglais"), Optional.empty());
    private static final Version FRANCAIS = new Version(Optional.of("français"), Optional.empty());

    // Lundi « Verty », mardi « Verity » : la source a corrigé une faute.
    @Test
    void un_titre_corrige_reste_la_meme_fiche() {
        Fiche lundi = new Fiche("cineplex-38401", "Verty", ANGLAIS, false);
        Fiche mardi = new Fiche("cineplex-38401", "Verity", ANGLAIS, false);

        assertEquals(lundi, mardi);
    }

    // Le diff compare des ensembles (Set) de fiches : il faut que ça marche aussi là.
    @Test
    void un_ensemble_reconnait_une_fiche_dont_le_titre_a_ete_corrige() {
        Set<Fiche> ficheDeLundi = Set.of(new Fiche("cineplex-38401", "Verty", ANGLAIS, false));

        assertTrue(ficheDeLundi.contains(new Fiche("cineplex-38401", "Verity", ANGLAIS, false)));
    }

    // D-012
    @Test
    void la_vf_et_la_vo_sont_deux_fiches_differentes() {
        Fiche vo = new Fiche("cineplex-38401", "Verity", ANGLAIS, false);
        Fiche vf = new Fiche("cineplex-61440", "Verity (Version française)", FRANCAIS, false);

        assertNotEquals(vo, vf);
    }

    @Test
    void une_fiche_sans_identifiant_est_refusee() {
        assertThrows(IllegalArgumentException.class, () -> new Fiche(null, "Verity", ANGLAIS, false));
        assertThrows(IllegalArgumentException.class, () -> new Fiche("  ", "Verity", ANGLAIS, false));
    }

    @Test
    void une_fiche_sans_titre_est_refusee() {
        assertThrows(IllegalArgumentException.class, () -> new Fiche("cineplex-38401", null, ANGLAIS, false));
        assertThrows(IllegalArgumentException.class, () -> new Fiche("cineplex-38401", "  ", ANGLAIS, false));
    }

    @Test
    void une_fiche_sans_version_est_refusee() {
        assertThrows(IllegalArgumentException.class, () -> new Fiche("cineplex-38401", "Verity", null, false));
    }
}
