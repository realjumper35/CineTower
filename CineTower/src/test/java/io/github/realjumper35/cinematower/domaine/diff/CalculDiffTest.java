package io.github.realjumper35.cinematower.domaine.diff;

import io.github.realjumper35.cinematower.domaine.Cinema;
import io.github.realjumper35.cinematower.domaine.Collecte;
import io.github.realjumper35.cinematower.domaine.Fiche;
import io.github.realjumper35.cinematower.domaine.Seance;
import io.github.realjumper35.cinematower.domaine.SemaineCinema;
import io.github.realjumper35.cinematower.domaine.Version;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Repères, décembre 2026 : semaine d'avant = ven. 18 → jeu. 24 ; cette semaine = ven. 25 → jeu. 31.
//
// Une collecte échouée ne peut pas être comparée : CalculDiff n'accepte que des
// Collecte.Reussie, donc le compilateur s'en charge (D-003). Pas de test à écrire.
class CalculDiffTest {

    private static final ZoneId TORONTO = ZoneId.of("America/Toronto");
    private static final Cinema ANGRIGNON = new Cinema("cineplex-9195", "Carrefour Angrignon", TORONTO);
    private static final Cinema BANQUE_SCOTIA = new Cinema("cineplex-9406", "Banque Scotia", TORONTO);

    private static final SemaineCinema CETTE_SEMAINE = new SemaineCinema(LocalDate.of(2026, 12, 25));

    private static final Fiche VERITY = fiche("cineplex-38401", "Verity");
    private static final Fiche VERITY_VF = fiche("cineplex-61440", "Verity (Version française)");
    private static final Fiche DIGGER = fiche("cineplex-38459", "Digger");
    private static final Fiche OPERA = new Fiche("cineplex-61726", "Macbeth (Met Opera)",
            new Version(Optional.empty(), Optional.empty()), true);

    // --- À FAIRE 1 : fichesDeLaSemaine ---

    @Test
    void les_films_de_la_semaine_sont_a_l_affiche_une_seule_fois() {
        Collecte.Reussie avant = collecte(ANGRIGNON);
        Collecte.Reussie maintenant = collecte(ANGRIGNON, seance(VERITY, 26), seance(VERITY, 27), seance(DIGGER, 26));

        assertEquals(Set.of(VERITY, DIGGER), CalculDiff.entre(List.of(), avant, maintenant, CETTE_SEMAINE).aLAffiche());
    }

    // Une collecte couvre plusieurs semaines : on ne garde que la bonne.
    @Test
    void un_film_d_une_autre_semaine_n_est_pas_a_l_affiche() {
        Collecte.Reussie avant = collecte(ANGRIGNON);
        Collecte.Reussie maintenant = collecte(ANGRIGNON, seance(VERITY, 26), seance(DIGGER, 23));

        assertEquals(Set.of(VERITY), CalculDiff.entre(List.of(), avant, maintenant, CETTE_SEMAINE).aLAffiche());
    }

    // --- À FAIRE 2 : les nouveautés ---

    @Test
    void une_fiche_absente_la_semaine_precedente_est_a_l_affiche_et_marquee_nouveau() {
        Collecte.Reussie avant = collecte(ANGRIGNON, seance(VERITY, 19));
        Collecte.Reussie maintenant = collecte(ANGRIGNON, seance(VERITY, 26), seance(DIGGER, 26));

        Diff diff = CalculDiff.entre(List.of(), avant, maintenant, CETTE_SEMAINE);

        assertEquals(Set.of(VERITY, DIGGER), diff.aLAffiche());
        assertEquals(Set.of(DIGGER), diff.nouveautes());
    }

    // --- À FAIRE 3 : les partis ---

    @Test
    void une_fiche_absente_cette_semaine_est_partie() {
        Collecte.Reussie avant = collecte(ANGRIGNON, seance(VERITY, 19), seance(DIGGER, 19));
        Collecte.Reussie maintenant = collecte(ANGRIGNON, seance(VERITY, 26));

        assertEquals(Set.of(DIGGER), CalculDiff.entre(List.of(), avant, maintenant, CETTE_SEMAINE).partis());
    }

    // --- Tout ensemble ---

    @Test
    void une_fiche_presente_les_deux_semaines_est_a_l_affiche_sans_etiquette_nouveau() {
        Collecte.Reussie avant = collecte(ANGRIGNON, seance(VERITY, 19));
        Collecte.Reussie maintenant = collecte(ANGRIGNON, seance(VERITY, 26));

        assertEquals(new Diff(Set.of(VERITY), Set.of(), Set.of(), Set.of(), Set.of()),
                CalculDiff.entre(List.of(), avant, maintenant, CETTE_SEMAINE));
    }

    // D-012 : la VF s'arrête, la VO continue, Digger arrive.
    @Test
    void deux_versions_d_une_meme_oeuvre_sont_deux_fiches_distinctes() {
        Collecte.Reussie avant = collecte(ANGRIGNON, seance(VERITY, 19), seance(VERITY_VF, 19));
        Collecte.Reussie maintenant = collecte(ANGRIGNON, seance(VERITY, 26), seance(DIGGER, 26));

        assertEquals(new Diff(Set.of(VERITY, DIGGER), Set.of(DIGGER), Set.of(), Set.of(VERITY_VF), Set.of()),
                CalculDiff.entre(List.of(), avant, maintenant, CETTE_SEMAINE));
    }

    @Test
    void une_fiche_dont_seul_le_titre_a_change_n_est_ni_nouvelle_ni_partie() {
        Collecte.Reussie avant = collecte(ANGRIGNON, seance(fiche("cineplex-38401", "Verty"), 19));
        Collecte.Reussie maintenant = collecte(ANGRIGNON, seance(VERITY, 26));

        Diff diff = CalculDiff.entre(List.of(), avant, maintenant, CETTE_SEMAINE);

        assertEquals(Set.of(VERITY), diff.aLAffiche());
        assertEquals(Set.of(), diff.nouveautes());
        assertEquals(Set.of(), diff.partis());
    }

    // D-003
    @Test
    void un_diff_entre_deux_cinemas_differents_est_refuse() {
        assertThrows(IllegalArgumentException.class,
                () -> CalculDiff.entre(List.of(), collecte(ANGRIGNON), collecte(BANQUE_SCOTIA), CETTE_SEMAINE));
    }

    // Un opéra d'un soir qui disparaît n'est pas une information utile.
    // Verity part la même semaine : seule la fiche ponctuelle doit être ignorée.
    @Test
    void une_fiche_ponctuelle_n_apparait_jamais_dans_parti() {
        Collecte.Reussie avant = collecte(ANGRIGNON, seance(OPERA, 19), seance(VERITY, 19));
        Collecte.Reussie maintenant = collecte(ANGRIGNON, seance(DIGGER, 26));

        assertEquals(Set.of(VERITY), CalculDiff.entre(List.of(), avant, maintenant, CETTE_SEMAINE).partis());
    }

    @Test
    void une_fiche_ponctuelle_est_dans_sa_propre_categorie_et_pas_ailleurs() {
        Collecte.Reussie avant = collecte(ANGRIGNON, seance(VERITY, 19));
        Collecte.Reussie maintenant = collecte(ANGRIGNON, seance(VERITY, 26), seance(OPERA, 26));

        assertEquals(new Diff(Set.of(VERITY), Set.of(), Set.of(), Set.of(), Set.of(OPERA)),
                CalculDiff.entre(List.of(), avant, maintenant, CETTE_SEMAINE));
    }

    @Test
    void une_fiche_ponctuelle_qui_repasse_n_est_pas_de_retour() {
        Collecte.Reussie ancienne = collecte(ANGRIGNON, seance(OPERA, 12));
        Collecte.Reussie maintenant = collecte(ANGRIGNON, seance(OPERA, 26));

        assertEquals(new Diff(Set.of(), Set.of(), Set.of(), Set.of(), Set.of(OPERA)),
                CalculDiff.entre(List.of(ancienne), collecte(ANGRIGNON), maintenant, CETTE_SEMAINE));
    }

    // --- Les retours (D-017) ---

    // Vue la semaine du 11, absente celle du 18, revenue celle du 25.
    @Test
    void une_fiche_qui_a_saute_une_semaine_est_de_retour_et_pas_nouvelle() {
        Collecte.Reussie ancienne = collecte(ANGRIGNON, seance(VERITY, 12));
        Collecte.Reussie avant = collecte(ANGRIGNON);
        Collecte.Reussie maintenant = collecte(ANGRIGNON, seance(VERITY, 26), seance(DIGGER, 26));

        assertEquals(new Diff(Set.of(VERITY, DIGGER), Set.of(DIGGER), Set.of(VERITY), Set.of(), Set.of()),
                CalculDiff.entre(List.of(ancienne), avant, maintenant, CETTE_SEMAINE));
    }

    @Test
    void une_fiche_qui_n_a_pas_saute_de_semaine_n_est_pas_de_retour() {
        Collecte.Reussie ancienne = collecte(ANGRIGNON, seance(VERITY, 12));
        Collecte.Reussie avant = collecte(ANGRIGNON, seance(VERITY, 19));
        Collecte.Reussie maintenant = collecte(ANGRIGNON, seance(VERITY, 26));

        assertEquals(new Diff(Set.of(VERITY), Set.of(), Set.of(), Set.of(), Set.of()),
                CalculDiff.entre(List.of(ancienne), avant, maintenant, CETTE_SEMAINE));
    }

    // L'historique remonte à quatre semaines avant la semaine d'avant, donc au 20 novembre.
    @Test
    void la_limite_de_l_historique_separe_un_retour_d_une_nouveaute() {
        Seance verityLe20Novembre = new Seance(Instant.parse("2026-11-21T00:30:00Z"), VERITY, Optional.empty());
        Seance diggerLe19Novembre = new Seance(Instant.parse("2026-11-20T00:30:00Z"), DIGGER, Optional.empty());
        Collecte.Reussie ancienne = collecte(ANGRIGNON, verityLe20Novembre, diggerLe19Novembre);
        Collecte.Reussie maintenant = collecte(ANGRIGNON, seance(VERITY, 26), seance(DIGGER, 26));

        Diff diff = CalculDiff.entre(List.of(ancienne), collecte(ANGRIGNON), maintenant, CETTE_SEMAINE);

        assertEquals(Set.of(VERITY), diff.retours());
        assertEquals(Set.of(DIGGER), diff.nouveautes());
    }

    @Test
    void un_historique_d_un_autre_cinema_est_refuse() {
        assertThrows(IllegalArgumentException.class, () -> CalculDiff.entre(
                List.of(collecte(BANQUE_SCOTIA)), collecte(ANGRIGNON), collecte(ANGRIGNON), CETTE_SEMAINE));
    }

    // Proposition EN ATTENTE dans decisions.md : à n'écrire qu'une fois validée.
    @Test
    @Disabled("règle en attente de validation")
    void une_fiche_vue_seulement_en_avant_premiere_est_nouvelle_la_semaine_de_sa_sortie() {
    }

    private static Fiche fiche(String identifiant, String titre) {
        return new Fiche(identifiant, titre, new Version(Optional.empty(), Optional.empty()), false);
    }

    /** Une séance à 19 h 30, ce jour de décembre 2026, à Montréal. */
    private static Seance seance(Fiche fiche, int jour) {
        Instant debut = LocalDateTime.of(2026, 12, jour, 19, 30).atZone(TORONTO).toInstant();
        return new Seance(debut, fiche, Optional.empty());
    }

    private static Collecte.Reussie collecte(Cinema cinema, Seance... seances) {
        return new Collecte.Reussie(cinema, Instant.parse("2026-12-18T11:00:00Z"), List.of(seances));
    }
}
