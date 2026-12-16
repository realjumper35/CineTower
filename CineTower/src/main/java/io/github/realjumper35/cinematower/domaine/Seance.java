package io.github.realjumper35.cinematower.domaine;

// ZONE A — à écrire par Yohan (CLAUDE.md §2).
//
// Une séance : une fiche projetée à un moment précis dans un cinéma.
//
// TODO Porter :
//      - le début de la séance, comme un instant sur la ligne du temps,
//        jamais comme une heure locale « nue » (D-005) ;
//      - la fiche projetée ;
//      - le lien de réservation chez la source. Le domaine le traite comme
//        opaque : il ne le construit pas, il ne le lit pas (D-008).
//
// Pas maintenant : le type de séance (IMAX, Regular…). Aucune règle du diff
// ne s'en sert (decisions.md, « En attente », Types de séance) ; il arrivera
// avec le rendu.
//
// À te demander avant d'écrire : pour afficher « 19 h 10 » dans le
// courriel, de quoi auras-tu besoin en plus de l'instant ? Où cette donnée
// vit-elle déjà ?
