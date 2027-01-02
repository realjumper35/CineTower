package io.github.realjumper35.cinematower.domaine.diff;

import io.github.realjumper35.cinematower.domaine.Fiche;

import java.util.Set;

/**
 * Ce qui a changé dans un cinéma d'une semaine à l'autre (D-008).
 *
 * @param aLAffiche  tous les films de cette semaine, sauf les ponctuels
 * @param nouveautes parmi eux, ceux qu'on n'avait pas vus récemment
 * @param retours    parmi eux, ceux qui avaient sauté la semaine d'avant, mais vus peu avant (D-017)
 * @param partis     les films de la semaine d'avant qui ne sont plus là, sauf les ponctuels
 * @param ponctuelles les événements de cette semaine, à part de tout le reste (D-016)
 */
public record Diff(Set<Fiche> aLAffiche, Set<Fiche> nouveautes, Set<Fiche> retours, Set<Fiche> partis,
                   Set<Fiche> ponctuelles) {

    public Diff {
        aLAffiche = Set.copyOf(aLAffiche);
        nouveautes = Set.copyOf(nouveautes);
        retours = Set.copyOf(retours);
        partis = Set.copyOf(partis);
        ponctuelles = Set.copyOf(ponctuelles);
    }
}
