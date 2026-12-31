package io.github.realjumper35.cinematower.domaine;

// ZONE A — à écrire par Yohan (CLAUDE.md §2). Par ici qu'on commence : petit,
// autonome, et ça remet en main java.time.
//
// Une semaine cinéma : du vendredi au jeudi inclus (D-008). Le diff compare
// les fiches d'une semaine à celles de la semaine précédente.
//
// TODO Pouvoir :
//      - trouver la semaine cinéma qui contient un instant donné, vu depuis
//        un cinéma donné (son fuseau, D-005) ;
//      - obtenir la semaine précédente ;
//      - savoir si une séance tombe dans la semaine.
//
// TODO Une semaine ne change pas une fois créée.
//
// À te demander avant d'écrire : jeudi 23 h 30 à Vancouver, c'est déjà
// vendredi 2 h 30 à Toronto. À quelle semaine appartient cette séance ? Qu'en
// déduis-tu sur ce que SemaineCinema doit connaître ?
//
// Tests : SemaineCinemaTest.


import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAdjusters;

public record SemaineCinema(LocalDate vendredi) {

    public SemaineCinema {
        if (vendredi.getDayOfWeek() != DayOfWeek.FRIDAY) {
            throw new IllegalArgumentException("Une semaine cinéma commence un vendredi, pas le " + vendredi);
        }
    }

    /**
     * La semaine cinéma où tombe cet instant, vu depuis ce fuseau.
     * Ex. : mercredi 30 décembre → semaine qui commence le vendredi 25.
     */
    public static SemaineCinema semaineDu(Instant instant, ZoneId fuseau) {
        ZonedDateTime surPlace = instant.atZone(fuseau);
        LocalDate jour = surPlace.toLocalDate();
        LocalDate vendredi = jour.with(TemporalAdjusters.previousOrSame(DayOfWeek.FRIDAY));
        return new SemaineCinema(vendredi);
    }

    public SemaineCinema precedente() {
        return new SemaineCinema(vendredi.minusWeeks(1));
    }

    /** Vrai si cet instant tombe dans cette semaine. */
    public boolean contient(Instant instant, ZoneId fuseau) {
        SemaineCinema semaineDeLInstant = semaineDu(instant, fuseau);
        return semaineDeLInstant.equals(this);
    }
}