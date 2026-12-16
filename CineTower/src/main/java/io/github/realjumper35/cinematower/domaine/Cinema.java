package io.github.realjumper35.cinematower.domaine;

// ZONE A — à écrire par Yohan (CLAUDE.md §2).
//
// Un cinéma suivi par CinemaTower.
//
// TODO Porter :
//      - un identifiant stable, construit à partir de celui de la source
//        (D-001, D-008), mais que le domaine traite comme opaque (D-002) ;
//      - un nom, pour l'affichage ;
//      - un fuseau IANA, par exemple America/Toronto (D-005). C'est une donnée
//        de référence chez nous, jamais déduite de la province
//        (decisions.md, « En attente », Fuseau du cinéma).
//
// TODO Une fois créé, un cinéma ne change pas (pas de modification après
//      construction).
//
// À te demander avant d'écrire : deux sources peuvent numéroter leurs
// cinémas de la même façon (« 22 » chez Cineplex et chez Landmark). Comment
// l'identifiant reste-t-il unique sans que le domaine teste la source ?
