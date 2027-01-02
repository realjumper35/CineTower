package io.github.realjumper35.cinematower.domaine.diff;

import io.github.realjumper35.cinematower.domaine.Collecte;
import io.github.realjumper35.cinematower.domaine.Fiche;
import io.github.realjumper35.cinematower.domaine.Seance;
import io.github.realjumper35.cinematower.domaine.SemaineCinema;

import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Compare deux semaines d'un même cinéma.
 */
public final class CalculDiff {

    /** Au-delà, une fiche qui revient est de nouveau « nouvelle » (D-017). */
    private static final int SEMAINES_D_HISTORIQUE = 4;

    private CalculDiff() {
    }

    /**
     * Ce qui a changé entre la semaine d'avant et cette semaine.
     *
     * @param historique les collectes plus anciennes du même cinéma, pour reconnaître
     *                   un retour (D-017) ; vide si on n'en a pas encore
     */
    public static Diff entre(List<Collecte.Reussie> historique, Collecte.Reussie collecteAvant,
                             Collecte.Reussie collecteMaintenant, SemaineCinema semaine) {
        if (!collecteAvant.cinema().equals(collecteMaintenant.cinema())) {
            throw new IllegalArgumentException("On ne compare pas deux cinémas différents");
        }
        for (Collecte.Reussie ancienne : historique) {
            if (!ancienne.cinema().equals(collecteMaintenant.cinema())) {
                throw new IllegalArgumentException("L'historique doit venir du même cinéma");
            }
        }

        Set<Fiche> avant = fichesDeLaSemaine(collecteAvant, semaine.precedente());
        Set<Fiche> maintenant = fichesDeLaSemaine(collecteMaintenant, semaine);
        Set<Fiche> dejaVues = fichesDejaVues(historique, semaine.precedente());

        // Les ponctuelles ont leur propre catégorie : ni nouvelles, ni de retour, ni parties (D-016).
        Set<Fiche> aLAffiche = new HashSet<>();
        Set<Fiche> ponctuelles = new HashSet<>();
        for (Fiche fiche : maintenant) {
            if (fiche.ponctuelle()) {
                ponctuelles.add(fiche);
            } else {
                aLAffiche.add(fiche);
            }
        }
        Set<Fiche> nouveautes = new HashSet<>();
        Set<Fiche> retours = new HashSet<>();
        for (Fiche fiche : aLAffiche) {
            if (!avant.contains(fiche)) {
                if (dejaVues.contains(fiche)) {
                    retours.add(fiche);
                } else {
                    nouveautes.add(fiche);
                }
            }
        }

        Set<Fiche> partis = new HashSet<>();
        for (Fiche fiche : avant) {
            if (!maintenant.contains(fiche) && !fiche.ponctuelle()) {
                partis.add(fiche);
            }
        }

        return new Diff(aLAffiche, nouveautes, retours, partis, ponctuelles);
    }

    /**
     * Les fiches qui ont joué pendant les quelques semaines avant celle-ci.
     */
    private static Set<Fiche> fichesDejaVues(List<Collecte.Reussie> historique, SemaineCinema semaine) {
        Set<Fiche> dejaVues = new HashSet<>();

        // On remonte le temps, une semaine à chaque tour.
        SemaineCinema ancienneSemaine = semaine;
        for (int i = 0; i < SEMAINES_D_HISTORIQUE; i++) {
            ancienneSemaine = ancienneSemaine.precedente();
            for (Collecte.Reussie collecte : historique) {
                dejaVues.addAll(fichesDeLaSemaine(collecte, ancienneSemaine));
            }
        }

        return dejaVues;
    }

    /**
     * Les fiches de cette collecte qui jouent pendant cette semaine.
     */
    private static Set<Fiche> fichesDeLaSemaine(Collecte.Reussie collecte, SemaineCinema semaine) {
        Set<Fiche> fiches = new HashSet<>();
        ZoneId fuseau = collecte.cinema().fuseau();

        for (Seance seance : collecte.seances()) {

            if (semaine.contient(seance.debut(), fuseau)) {
                fiches.add(seance.fiche());
            }
        }

        return fiches;
    }
}
