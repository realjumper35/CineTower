package io.github.realjumper35.cinematower.domaine;

// ZONE A — à écrire par Yohan (CLAUDE.md §2).
//
// Une fiche de programmation : ce que la source programme comme une unité.
// Une œuvre dans une version donnée (« Verity » et « Verity (Version
// française) » sont deux fiches), ou un programme de plusieurs films. C'est
// l'unité du diff (D-012).
//
// TODO Porter :
//      - un identifiant stable venant de la source, opaque pour le domaine
//        (D-002) ;
//      - le titre, tel que la source le publie (D-010, réécriture en attente) ;
//      - sa Version (voir Version.java) ;
//      - si la fiche est ponctuelle (opéra, concert) : utile à la règle
//        « jamais dans Parti », encore en attente de validation.
//
// TODO Le diff compare des ensembles de fiches. Décider ce qui rend deux
//      fiches égales, et le garantir.
//
// À te demander avant d'écrire : la source corrige une faute dans le titre
// d'une fiche entre lundi et mardi. Est-ce la même fiche ? Si oui, qu'est-ce
// que ça implique pour l'égalité ?
