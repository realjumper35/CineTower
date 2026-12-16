package io.github.realjumper35.cinematower.domaine;

// ZONE A — à écrire par Yohan (CLAUDE.md §2).
//
// La version d'une fiche : langue audio et langue des sous-titres (D-012).
//
// TODO Porter la langue audio et la langue des sous-titres. Chacune peut être
//      inconnue : la source ne la donne pas toujours, ou donne un libellé vide
//      ou faux (sources.md). Le type doit rendre le cas « inconnue »
//      impossible à oublier pour qui lit une Version.
//
// Ce qu'on ne fait PAS ici (decisions.md, « En attente », Version) :
//      - pas de « VO », « VF », « VOSTFR » : ce sont des relations à la langue
//        d'origine de l'œuvre, que la source ne donne pas ;
//      - aucune règle du domaine ne dépend de la version. Une version fausse
//        se voit à l'affichage mais ne casse jamais le diff.
