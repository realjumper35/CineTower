package io.github.realjumper35.cinematower.domaine.diff;

import io.github.realjumper35.cinematower.domaine.Collecte;
import io.github.realjumper35.cinematower.domaine.Fiche;
import io.github.realjumper35.cinematower.domaine.Seance;
import io.github.realjumper35.cinematower.domaine.SemaineCinema;

import java.util.HashSet;
import java.util.Set;

/** Compare deux semaines d'un même cinéma. Le cœur de CinemaTower. */
public final class CalculDiff {

    private CalculDiff() {
        // On n'en crée jamais : on appelle directement CalculDiff.entre(...).
    }

    /**
     * Ce qui a changé entre la semaine d'avant et cette semaine.
     *
     * <p>Le type Collecte.Reussie rend impossible de comparer une panne (D-003).
     */
    public static Diff entre(Collecte.Reussie collecteAvant, Collecte.Reussie collecteMaintenant,
                             SemaineCinema semaine) {
        if (!collecteAvant.cinema().equals(collecteMaintenant.cinema())) {
            throw new IllegalArgumentException("On ne compare pas deux cinémas différents");
        }

        Set<Fiche> avant = fichesDe(collecteAvant, semaine.precedente());
        Set<Fiche> maintenant = fichesDe(collecteMaintenant, semaine);

        // À RÉFLÉCHIR : avant      = { Verity, Verity VF }
        //               maintenant = { Verity, Digger }
        // Comment obtenir { Digger } ? Et { Verity VF } ?

        // À FAIRE 2 : les nouveautés = les fiches de « maintenant » qui ne sont pas dans « avant ».
        Set<Fiche> nouveautes = new HashSet<>();

        // À FAIRE 3 : les partis = l'inverse.
        Set<Fiche> partis = new HashSet<>();

        return new Diff(maintenant, nouveautes, partis);
    }

    /** Les films de cette collecte qui jouent pendant cette semaine. */
    private static Set<Fiche> fichesDe(Collecte.Reussie collecte, SemaineCinema semaine) {
        Set<Fiche> fiches = new HashSet<>();

        // À FAIRE 1 : parcourir les séances de la collecte. Si la séance tombe dans
        // la semaine, ajouter sa fiche à « fiches ».
        // Le fuseau se trouve dans le cinéma de la collecte.

        return fiches;
    }
}
