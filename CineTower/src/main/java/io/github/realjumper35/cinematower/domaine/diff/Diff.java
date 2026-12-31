package io.github.realjumper35.cinematower.domaine.diff;

import io.github.realjumper35.cinematower.domaine.Fiche;

import java.util.Set;

/**
 * Ce qui a changé dans un cinéma d'une semaine à l'autre (D-008).
 *
 * @param aLAffiche  tous les films de cette semaine
 * @param nouveautes parmi eux, ceux qui n'étaient pas là la semaine d'avant
 * @param partis     les films de la semaine d'avant qui ne sont plus là
 */
public record Diff(Set<Fiche> aLAffiche, Set<Fiche> nouveautes, Set<Fiche> partis) {

    public Diff {
        aLAffiche = Set.copyOf(aLAffiche);
        nouveautes = Set.copyOf(nouveautes);
        partis = Set.copyOf(partis);
    }
}
