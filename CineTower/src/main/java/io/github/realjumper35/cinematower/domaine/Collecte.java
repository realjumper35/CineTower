package io.github.realjumper35.cinematower.domaine;

// ZONE A — à écrire par Yohan (CLAUDE.md §2).
//
// Une collecte : la photo de la programmation d'un cinéma, prise à un moment
// donné auprès de la source. Une par cinéma et par jour (D-011).
//
// TODO Une collecte est soit réussie, soit échouée, jamais les deux (D-003) :
//      - réussie : elle porte les séances relevées ;
//      - échouée : elle porte la raison de l'échec, et aucune séance.
//      Le compilateur doit empêcher de lire les séances d'une collecte
//      échouée. Une liste vide ne suffit pas : c'est précisément le bogue
//      que D-003 interdit (un échec pris pour « tous les films sont partis »).
//
// TODO Dans les deux cas, porter le cinéma et l'instant de la collecte. La
//      page film affiche cette date (D-008).
//
// TODO Une collecte ne change jamais après sa création (D-011 : jamais
//      écrasée par la suivante).
