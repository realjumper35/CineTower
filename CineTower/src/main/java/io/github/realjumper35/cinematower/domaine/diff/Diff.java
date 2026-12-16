package io.github.realjumper35.cinematower.domaine.diff;

// ZONE A — à écrire par Yohan (CLAUDE.md §2).
//
// Le résultat d'un diff pour un cinéma et une semaine : ce que le bloc de ce
// cinéma affichera dans l'infolettre (D-008).
//
// TODO Porter :
//      - « À l'affiche » : toutes les fiches de la semaine ;
//      - parmi elles, celles à marquer « nouveau » (absentes la semaine
//        précédente). Une fiche n'apparaît qu'une fois dans le bloc :
//        l'étiquette évite de la lister deux fois (D-008) ;
//      - « Parti » : les fiches de la semaine précédente absentes cette
//        semaine.
//
// TODO Un Diff ne change pas une fois calculé.
//
// Pas ici : « Nouveau partout » (en tête du courriel). Il croise les diffs de
// plusieurs cinémas suivis par un abonné ; il viendra avec le rendu.
