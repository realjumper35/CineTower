package io.github.realjumper35.cinematower.domaine.diff;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

// ZONE A — Yohan écrit le corps de chaque test, puis le code qui le fait passer.
//
// Chaque nom vient d'une décision (le numéro en commentaire). Retirer
// @Disabled au moment d'écrire le test.
class CalculDiffTest {

    // D-008
    @Test
    @Disabled("à écrire")
    void une_fiche_presente_les_deux_semaines_est_a_l_affiche_sans_etiquette_nouveau() {
    }

    // D-008
    @Test
    @Disabled("à écrire")
    void une_fiche_absente_la_semaine_precedente_est_a_l_affiche_et_marquee_nouveau() {
    }

    // D-008
    @Test
    @Disabled("à écrire")
    void une_fiche_absente_cette_semaine_est_partie() {
    }

    // D-008 : une fiche n'apparaît qu'une fois dans le bloc d'un cinéma.
    @Test
    @Disabled("à écrire")
    void une_fiche_nouvelle_n_apparait_pas_deux_fois() {
    }

    // D-012 : la VF et la VO sont deux fiches. Si seule la VF s'arrête,
    // « Parti » ne contient que la VF.
    @Test
    @Disabled("à écrire")
    void deux_versions_d_une_meme_oeuvre_sont_deux_fiches_distinctes() {
    }

    // D-003
    @Test
    @Disabled("à écrire")
    void un_diff_contre_une_collecte_echouee_est_refuse() {
    }

    // D-003 : « deux collectes réussies d'un même cinéma ».
    @Test
    @Disabled("à écrire")
    void un_diff_entre_deux_cinemas_differents_est_refuse() {
    }

    // Fiche.java : l'identité d'une fiche est-elle son identifiant seul ?
    @Test
    @Disabled("à écrire")
    void une_fiche_dont_seul_le_titre_a_change_n_est_ni_nouvelle_ni_partie() {
    }

    // Proposition EN ATTENTE (decisions.md, Avant-premières ; dépend de Q17).
    @Test
    @Disabled("règle en attente de validation")
    void une_fiche_vue_seulement_en_avant_premiere_est_nouvelle_la_semaine_de_sa_sortie() {
    }

    // Proposition EN ATTENTE (decisions.md, Fiches ponctuelles). À n'écrire
    // qu'une fois la règle validée.
    @Test
    @Disabled("règle en attente de validation")
    void une_fiche_ponctuelle_n_apparait_jamais_dans_parti() {
    }
}
