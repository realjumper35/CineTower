package io.github.realjumper35.cinematower.domaine.diff;

// ZONE A — à écrire par Yohan (CLAUDE.md §2). Le cœur du produit.
//
// Calcule le Diff d'un cinéma entre deux semaines cinéma consécutives.
//
// TODO Entrées : de quoi connaître les fiches de la semaine précédente et
//      celles de la semaine courante, chacune venant d'une collecte réussie
//      du même cinéma (D-003). Sortie : un Diff.
//
// TODO Refuser bruyamment ce que D-003 interdit : une collecte échouée, ou
//      deux collectes de cinémas différents. Jamais de diff « vide » à la
//      place.
//
// Hors de l'étape 1.2 : QUELLES collectes choisir pour chaque semaine. Ça
// dépend du jour où la semaine suivante est publiée en entier (Q10 dans
// sources.md, et « Une semaine n'entre dans le diff que publiée en entier »
// dans decisions.md). Ici, CalculDiff reçoit ses entrées déjà choisies.
//
// Tests : CalculDiffTest. Chaque nom de test vient d'une décision.
