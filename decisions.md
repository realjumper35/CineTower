# Décisions

Format : la décision, la raison, ce qu'elle exclut. Numérotation continue, jamais
réutilisée. Une décision remplacée n'est pas effacée : on la barre et on renvoie à
celle qui la remplace.

> **Reconstitution (2026-09-29).** D-001 à D-005 ont été prises dans une
> conversation antérieure. Leur énoncé vient des garde-fous de `CLAUDE.md` §5 ;
> leurs **raisons ont été reconstituées** et sont **à confirmer** par Yohan
> contre la conversation d'origine. D-004, perdue à ce moment-là, a été retrouvée
> dans cette conversation le 2026-12-30.

---

**D-001 — L'UID d'un événement `.ics` est construit à partir des identifiants de la source.**
- Raison : un client de calendrier reconnaît un événement par son UID d'une
  génération du flux à l'autre ; une clé interne change si la base est
  reconstruite, et l'abonné verrait des doublons.
- Exclut : toute clé technique de la base (séquence, UUID généré) dans l'UID.
- ⚠ Dépend de Q2 et Q9 (`sources.md`) : si l'identifiant de séance d'une source
  n'est pas stable, cette décision ne tient pas pour cette source.

**D-002 — Le domaine ne connaît pas les sources.**
- Raison : ajouter une source doit se limiter à écrire un adaptateur ; chaque
  adaptateur traduit le modèle de sa source vers celui du domaine (couche
  anti-corruption).
- Exclut : tout test sur l'origine d'une donnée (`if source == CINEPLEX`) hors des
  adaptateurs.

**D-003 — Un échec de collecte n'est pas une programmation vide.**
- Raison : sinon une panne de la source fait « sortir » tous les films, puis les
  fait « entrer » à la collecte suivante, et l'abonné reçoit un faux diff.
- Exclut : un diff calculé contre une collecte échouée. Le diff ne compare que
  deux collectes réussies d'un même cinéma.

**D-004 — Périmètre canadien ; sources initiales : Cineplex, Landmark, Cinémathèque québécoise.** _(2026-09-29, retrouvée le 2026-12-30)_
- Raison : le produit vise le Canada ; Cineplex et Landmark sont les deux plus
  grands exploitants du pays, et la Cinémathèque apporte un format radicalement
  différent (HTML, programmes, projections ponctuelles) qui éprouve le port.
- Exclut : un modèle de données à fuseau horaire implicite ; un produit limité au
  Québec.

**D-005 — Pas d'heure sans fuseau.**
- Raison : le Canada couvre six fuseaux ; une heure locale sans fuseau est ambiguë
  dès qu'on compare deux cinémas ou qu'on produit un `.ics`.
- Exclut : les heures locales « nues » en base. On stocke un instant, et un fuseau
  IANA par cinéma (ex. `America/Toronto`).

**D-006 — Socle : Spring Boot 4.1 et Java 25, au lieu de Spring Boot 3 et Java 21.** _(2026-10-01)_
- Raison : le support libre de Spring Boot 3.5, dernière version 3.x, a pris fin
  le 2026-06-30 (constaté sur endoflife.date et Maven Central le 2026-10-01).
  Démarrer sur une branche déjà hors support, c'est s'imposer la migration 3 → 4
  (Jackson 3, starters modulaires) avant même d'avoir du code. Java 25 est la LTS
  courante et fait partie des versions prises en charge par Boot 4.1 (17 à 26).
- Exclut : Spring Boot 3.x ; un JDK hors de la plage prise en charge par Boot
  (le JDK 27 installé par IntelliJ compile en `--release 25`, mais n'est pas
  une cible d'exécution prise en charge).

**D-007 — PostgreSQL partout, installé directement sur le poste ; pas de H2, pas de Docker pour l'instant.** _(2026-10-01)_
- Raison : H2 diverge de PostgreSQL précisément sur ce qui est irréversible ici
  (sémantique de `timestamptz` pour D-005, syntaxe des migrations Flyway,
  `ON CONFLICT`, `jsonb`). Docker Desktop écarté pour son coût d'installation ;
  une installation native (PostgreSQL 18) suffit en développement.
- Exclut : H2 sous toutes ses formes (dev et tests) ; Testcontainers. Les tests
  d'intégration tournent contre une base locale dédiée (`cinematower_test`),
  distincte de la base de développement, qu'on remet à zéro par Flyway
  (`clean` + `migrate`) avant la suite de tests.
- À revoir si : un second poste ou une CI doit exécuter les tests d'intégration
  — sans conteneur, chaque environnement doit fournir son propre PostgreSQL.

**D-008 — Structure de l'infolettre : « Nouveau partout » en tête, puis un bloc par cinéma (« À l'affiche », « Parti »).** _(2026-10-09)_
- Structure :
  - En tête, « Nouveau partout » : les films nouveaux dans **tous** les cinémas
    suivis (sortie large, type Avengers). Affichée seulement si l'abonné suit
    au moins deux cinémas et si elle n'est pas vide.
  - Puis un bloc par cinéma suivi : « À l'affiche » (liste complète de la
    semaine, nouveautés marquées d'une étiquette) et « Parti ». Un film présent
    dans deux cinémas apparaît dans les deux blocs.
  - Chaque film renvoie vers une page CinemaTower (film × cinéma) qui liste ses
    séances ; chaque séance renvoie vers la réservation chez la source. Le lien
    de réservation est fourni par l'adaptateur (D-002) ; le domaine le traite
    comme opaque.
  - Depuis « Nouveau partout » (pas de cinéma précis), la page liste les
    cinémas suivis par l'abonné qui jouent le film. L'URL porte les
    identifiants de ces cinémas, jamais l'identité de l'abonné.
  - L'URL d'une page est permanente (un courriel envoyé ne se retire pas) :
    construite à partir d'identifiants de la source, comme l'UID `.ics`
    (D-001), jamais d'une clé interne de la base. Format à fixer avant le
    premier envoi.
  - La page affiche la date de la collecte dont viennent les horaires, et
    jamais les places restantes : la source fait foi au moment de réserver.
- Raison : l'abonné doit tout lire dans le courriel. La tête répond à « qu'est-ce
  qui sort partout ? », les blocs servent de référence complète ; l'étiquette
  évite de lister deux fois un film dans un même bloc. L'unité du diff est le
  couple (cinéma, film) ; on compare l'ensemble des films d'une semaine cinéma
  (vendredi → jeudi) à celui de la semaine précédente, entre deux collectes
  réussies (D-003).
- Exclut : un catalogue à consulter sur le site ; une section « Nouveau » séparée
  dans chaque bloc ; le diff au niveau de la séance (horaire déplacé, salle
  changée) ; pour l'instant, l'annonce prospective (« dernière semaine pour voir
  X »).
- En attente de Q10 (`sources.md`) : le jour d'envoi (premier jour où la semaine
  S+1 est complète) et le rattachement des avant-premières du jeudi.
- ⚠ 2026-12-19, portée du « vendredi → jeudi » : c'est un choix de **produit**
  (le découpage de l'infolettre), pas une règle de source ; un film sorti un
  mercredi serait simplement « nouveau » dans la semaine qui le contient.
  Le vendredi est retenu parce que c'est le jour de sortie : **confirmé chez
  Landmark** (`ReleaseDate` des sorties à venir tous un vendredi, avant-premières
  le jeudi, `sources.md`) ; **à vérifier chez Cineplex** (jours de
  `releaseDate` des fiches à venir dans une réponse `/showtimes`). La
  Cinémathèque n'a pas de semaine (programmation ponctuelle) : son rapport au
  diff se tranchera à sa reconnaissance. Si le jour de début devait un jour
  varier par cinéma, ce serait une donnée de référence du cinéma (comme son
  fuseau), jamais un `if source == …` (D-002).

**D-009 — Un film du domaine porte un identifiant TMDB quand le rapprochement réussit.** _(2026-10-09)_
- Raison : au sein d'une source, l'identifiant de la source suffit à regrouper
  un film entre cinémas (sous réserve de Q1). TMDB sert, plus tard, à
  regrouper à l'affichage les fiches d'une même œuvre (VF/VO, D-012) et à
  reconnaître le même film entre sources (Landmark, Cinémathèque), qui n'ont
  aucun identifiant commun. _(Corrigé le 2026-10-09 : l'affiche n'est plus une
  raison, Cineplex la fournit en trois tailles. TMDB sort de l'étape 1.)_ Rapprochement en cascade :
  identifiant externe fourni par la source (IMDb, Q11) ; sinon titre + année,
  retenu seulement si le résultat est unique ; sinon film « non rapproché »,
  affiché quand même avec les données de la source et placé dans une file de
  correction manuelle.
- Exclut : la recherche par titre seul (homonymes, ressorties type « Akira 4K »,
  événements) ; un envoi bloqué par un rapprochement raté ; un identifiant de
  source comme clé de film hors de son adaptateur (D-002).
- ⚠ 2026-10-09 (`sources.md`, `/movies`) : Cineplex ne fournit aucun
  identifiant externe, donc la première marche de la cascade n'existe pas pour
  lui. L'« année » de `releaseDate` est celle de la sortie canadienne, et une
  reprise garde son ancienne date (E.T. 2019) : titre + année échouera sur les
  reprises, qui iront dans la file manuelle. Sans effet sur l'étape 1.

**D-010 — Titres : par défaut, le titre français et le titre anglais, tels que la source les publie.** _(2026-10-09)_
- Raison : au Québec les titres diffèrent (« Rapide et dangereux » / « Fast and
  Furious ») ; le titre de la source est celui que l'abonné retrouve au cinéma
  et sur la page de réservation. Si les deux titres sont identiques, on
  l'affiche une fois. Une préférence d'abonné (un seul titre) pourra s'ajouter.
  Les libellés (en-têtes, objet, désabonnement, page CinemaTower) sont dans la
  langue que l'abonné choisit à l'inscription.
- Exclut : les titres TMDB à l'affichage (probablement ceux de France, Q12) ;
  un courriel aux libellés bilingues.
- ⚠ À réécrire (2026-10-09) : D-012 montre que la source ne donne pas un titre
  FR et un titre EN par film, mais une fiche par version avec son propre titre.
  « Les deux titres » ne peut venir que du regroupement des fiches VF/VO, donc
  de TMDB. En attendant, chaque fiche s'affiche avec son titre. Revoir après Q1.
  Q1 levée (2026-10-09) : le `name` d'une fiche ne change pas avec `language`.
  Réécriture proposée dans « En attente ».

**D-011 — Collecte quotidienne ; le courriel et la page ne lisent que la base.** _(2026-10-09)_
- Raison : la lecture ne dépend pas de la disponibilité de la source, et
  l'empreinte réseau ne dépend pas du nombre d'abonnés (§5.8). L'historique
  des collectes est nécessaire au diff, que l'API ne donne plus une fois la
  semaine passée. Le rythme quotidien mesure le moment de publication et la
  fréquence des changements (Q3, Q10) au lieu de les supposer, et une collecte
  échouée est rattrapée le lendemain (D-003). La réponse brute est conservée
  (`jsonb`) pour recalculer si l'adaptateur avait un bogue.
- Exclut : tout appel à une source pendant le rendu d'un courriel ou d'une page ;
  l'écrasement d'une collecte par la suivante.
- À revoir : après trois ou quatre semaines de mesures, passer à un rythme
  hebdomadaire si l'horaire publié ne change pas.

**D-012 — L'unité du diff est la fiche de programmation, pas l'œuvre.** _(2026-10-09)_
- Définition : une fiche est ce qu'une source programme comme une unité — une
  œuvre dans une version donnée (« Verity » et « Verity (Version française) »
  sont deux fiches), ou un programme de plusieurs films (Cinémathèque). Elle
  porte sa version : langue audio et langue des sous-titres, chacune
  facultative (« inconnue » si la source ne la donne pas).
- Raison : constaté chez Cineplex le 2026-10-09 (`sources.md`), chaque version
  est une fiche distincte et rien ne relie une VF à sa VO ; fusionner
  obligerait à deviner, et une fusion fausse affiche les séances d'un autre
  film. La fiche est aussi le modèle commun le plus sûr entre sources : si une
  source (Landmark ?) porte la version sur la séance, son adaptateur **découpe**
  les séances par version, opération déterministe ; l'inverse (fusionner) ne
  l'est jamais. « Parti : Verity (Version française) » devient une information
  utile, pas un faux positif.
- Exclut : la fusion des versions dans le domaine ou dans un adaptateur.
  Le regroupement VF/VO sur une même ligne viendra plus tard, à l'affichage
  seulement, à partir de TMDB (D-009), sans toucher au diff.

**D-013 — La clé Cineplex de Bruno est versionnée dans `bruno/.env`.** _(2026-10-09, choix de Yohan)_
- Raison : la clé n'est pas un secret, cineplex.com la sert à tout visiteur ;
  la versionner évite de la recopier à la main sur chaque poste. Risque
  accepté en connaissance de cause : la clé reste dans l'historique Git après
  une rotation, et un dépôt public l'expose à la lecture.
- Exclut : toute autre clé ou secret dans un fichier versionné ; le `.env`
  de l'application reste ignoré (CLAUDE.md §5.1).

**D-014 — Persistance : Spring Data JDBC ; schéma par Flyway seul.** _(2026-12-18, choix de Yohan)_
- Raison : les collectes s'ajoutent et ne se modifient jamais (D-011) ; les
  forces de JPA (contexte de persistance, détection des modifications,
  chargement paresseux) n'ont rien à surveiller, et un record ne peut pas
  être une entité JPA. Spring Data JDBC accepte les records, n'écrit que sur
  `save()`, et son modèle d'agrégat correspond au domaine (`collecte`
  possède ses `seance` ; `cinema` et `fiche` sont référencés par id).
  Préféré à `JdbcClient` seul pour la lisibilité du mapping et les dépôts
  `CrudRepository`, que Yohan connaît. Le schéma est une décision relue (SQL
  versionné), pas une conséquence du code. Les annotations de persistance
  vivent dans `repository/`, jamais dans `domaine/` (D-002, `ArchitectureTest`).
- Exclut : JPA / Hibernate (`spring-boot-starter-data-jpa`) ; `ddl-auto` sous
  toutes ses valeurs.
- **À vérifier** à l'étape 1.4, par un test d'intégration : la colonne
  `jsonb` (`reponse_brute`, D-011) demande un convertisseur ; l'insertion
  idempotente (`ON CONFLICT`) n'est pas fournie et s'écrira en `@Query` ou
  avec `JdbcClient` (inclus dans le même starter).
- À revoir si : le modèle d'écriture devient riche et souvent modifié
  (abonnés et préférences, étape 1.7).

**D-015 — Le site est rendu côté serveur avec Thymeleaf ; pas d'application monopage, pas d'application native.** _(prise en septembre 2026, confirmée et consignée le 2026-12-30)_
- Raison : les pages ouvertes depuis un courriel doivent fonctionner sans
  JavaScript (LCAP), et aucun écran prévu n'a d'état client complexe. Un site
  rendu côté serveur peut quand même devenir installable (PWA) : ce n'est pas une
  raison de changer d'architecture.
- Exclut : Angular ou un autre framework front ; JTE ; une application iOS ou
  Android. HTMX reste possible plus tard, en complément.

**D-016 — Les fiches ponctuelles forment une catégorie à part du diff.** _(2027-01-01, idée de Yohan)_
- Une fiche ponctuelle n'est ni « à l'affiche », ni « nouvelle », ni « de
  retour », ni « partie » : elle a sa propre section dans le bloc du cinéma
  (nom à choisir à l'étape 1.6). Complète la structure de D-008.
- Raison : un opéra d'un soir est un événement à signaler, pas un mouvement de
  l'affiche ; « Parti : Macbeth (Met Opera) » le lendemain est du bruit.
  L'adaptateur dit ce qui est ponctuel chez sa source (Cineplex : `isEvent`) ;
  le domaine applique la règle (D-002).
- Exclut : une fiche ponctuelle dans deux sections, ou dans « Nouveau partout ».
- À revoir avec l'adaptateur de la Cinémathèque : au départ, toutes ses fiches
  sont ponctuelles, donc « de retour » (D-017) n'y sert pas encore. Elle a
  pourtant des films récurrents (`sources.md`, 2027-01-01).

**D-017 — Une fiche absente la semaine d'avant, mais vue peu avant, est « de retour », pas « nouvelle ».** _(2027-01-01, idée de Yohan)_
- Raison : un film peut sauter une semaine, comme Le corset (Cinémathèque), passé
  le 30 décembre puis le 10 janvier ; l'annoncer « nouveau » serait faux. Même règle pour tous les cinémas, sans type
  de cinéma. « Peu avant » = les quatre semaines qui précèdent la semaine
  d'avant ; au-delà, une reprise redevient une nouveauté. Ce chiffre est un
  choix de départ, à ajuster avec les collectes réelles. L'historique vient des
  collectes conservées (D-011) : rien à ajouter au schéma.
- Exclut : une fiche à la fois « nouvelle » et « de retour » ; un retour dans
  « Nouveau partout » (D-008).
- Limite : sans historique (premières semaines, collectes échouées), un retour
  est annoncé « nouveau ».

---

## En attente

Propositions non validées par Yohan. Pas de numéro tant qu'elles ne sont pas
tranchées ; on les promeut en `D-NNN` au moment de la validation.

- **Page « Autour de moi »** (idée de Yohan, 2026-12-30 ; après l'étape 1) : une
  page publique qui montre les films à l'affiche dans les cinémas proches.
  **Rouvre D-008**, qui exclut un catalogue sur le site ; élément nouveau : la
  page serait une deuxième vue de la base des collectes, sans appel
  supplémentaire aux sources (D-011). Reste à trancher :
  - cinémas ou ville choisis à la main (recommandé : rien à collecter sur la
    position) ou géolocalisation ;
  - contenu limité aux films et cinémas, avec renvoi vers la page film × cinéma
    (recommandé), ou horaires complets ;
  - conflit avec « Cinémas collectés » ci-dessous : si on ne collecte que les
    cinémas suivis, la page est vide ailleurs.
- **Lien unique vers le profil** (principe voulu par Yohan ; modalités proposées
  le 2026-12-30, à trancher à l'étape 1.7) : l'abonné retrouve ses préférences
  (langue, cinémas) par un lien reçu par courriel, sans mot de passe. Jeton long,
  aléatoire et révocable, absent des pages publiques et des journaux. Un simple
  `GET` ne modifie rien : les antivirus de messagerie ouvrent les liens.
- **Site installable (PWA)** (idée de Yohan, 2026-12-30 ; après « Autour de
  moi ») : un manifeste et HTTPS, sans changer l'architecture (D-015). Invitation
  discrète après l'inscription ou sur la page de préférences. Sur iPhone, l'ajout
  à l'écran d'accueil reste manuel. Sans intérêt tant qu'il n'y a rien à consulter.
- **CinemaTower utilisable par les IA (serveur MCP)** (idée de Yohan,
  2026-12-31 ; en fin de projet, une fois l'application bien avancée) : un
  assistant IA pourrait interroger CinemaTower pour répondre à « quels films
  quittent l'affiche près de chez moi cette semaine ? ». Proposé : une sortie de
  plus, en lecture seule, qui lit la base comme le site et l'infolettre (D-011) ;
  rien à prévoir dans le domaine ni dans le schéma. À trancher alors : accès
  public ou limité, et ce qu'on a le droit de rediffuser des données des sources.
  Inclut les robots au sens large (précision de Yohan, 2026-12-31) : les robots
  des moteurs de recherche et des IA qui lisent les pages publiques du site.
- **Modèle économique** (Yohan, 2026-12-31) : gratuit pour l'instant ; une
  dimension payante est à réfléchir plus tard. À vérifier avant de faire payer
  quoi que ce soit : le droit d'exploiter commercialement les données des sources,
  dont l'API non documentée de Cineplex.

- **Types de séance** (proposition du 2026-10-09) : stocker les libellés
  `experienceTypes` tels que la source les donne, avec une table de traduction
  pour l'affichage (`Regular` → « Standard ») et le libellé brut pour un type
  inconnu ; pas de liste de valeurs typée dans le domaine tant qu'aucune règle
  ne s'en sert (filtre IMAX, surveillance de sièges). Raison : YAGNI ; les
  marques changent (ScreenX, 4DX…) et `Regular` n'est pas traduit par l'API.
- **Liens des films « Parti »** : pas de lien (la page source peut avoir
  disparu). Non discuté.
- **Cinémas collectés** : seulement ceux qui ont au moins un abonné (empreinte
  minimale) ; un cinéma nouvellement suivi n'a que « À l'affiche » la première
  semaine. À confirmer à l'étape 5.
- **Collecte Cineplex = `/showtimes?language=fr` seul** (proposition du
  2026-10-09) : un appel par cinéma et par jour, pas d'appel `/movies` à
  l'étape 1. Raison : `/showtimes` porte déjà tout ce qu'il faut au diff et au
  rendu ; `fr` est le sur-ensemble des fiches (VF comprises) ; empreinte
  minimale (§5.8). La langue de la requête ne change que des libellés, que
  l'adaptateur traduit. Exclut : `/movies` comme source de « ce qui joue »
  (ses drapeaux sont nationaux, et il contient des fiches de test).
- **Version : attribut au mieux, jamais clé** (proposition du 2026-10-09) :
  l'adaptateur déduit langue audio et sous-titres de `language` /
  `subtitleLanguage` ; libellé vide ou inconnu → « inconnue », libellé brut
  conservé. Aucune règle du domaine ne dépend de la version. Raison : libellés
  vides, faux ou incohérents chez Cineplex (`sources.md`) ; l'identité de la
  fiche reste son `id` (D-012), donc une version fausse se voit à l'affichage
  mais ne casse pas le diff. « VO », « VF », « VOSTFR » ne sont pas modélisés :
  ce sont des relations à la langue d'origine de l'œuvre, que la source ne
  donne pas (TMDB `original_language`, plus tard). Le titre de la source, affiché
  tel quel, porte déjà la mention de version pour l'abonné.
- **Fuseau du cinéma = donnée de référence chez nous** (proposition du
  2026-10-09, après Landmark) : chaque cinéma a un fuseau IANA saisi ou
  dérivé de ses coordonnées, jamais de la province. Raison : Landmark ne
  donne que l'heure locale (« 7:10 PM ») et aucun fuseau ; la Saskatchewan
  n'observe pas l'heure avancée (`America/Regina`), et des villes de C.-B.
  (Fort St. John, Cranbrook) ne sont pas à l'heure du Pacifique (**à
  vérifier** cas par cas). Confirmé par `/cinemas/22` : aucun champ
  géographique, et la région de l'URL est fausse pour Calgary Market Mall
  (classé en C.-B.) ; sept fuseaux IANA pour les 45 cinémas Landmark.
  L'adaptateur Landmark reçoit le fuseau en entrée pour produire l'instant
  (D-005).
- **Réponse inattendue = collecte échouée** (proposition du 2026-10-09, après
  Landmark) : un statut autre que 200, un corps qui n'est pas le JSON attendu
  (page HTML de blocage, refonte du site) fait échouer l'adaptateur
  bruyamment ; il ne renvoie jamais une programmation vide. Raison : D-003 ;
  sinon un blocage ferait « partir » tous les films.
- **Pas de contournement d'anti-robots** (proposition du 2026-10-09) : une
  source qui refuse les clients automatisés (Landmark : 403 Akamai) n'est
  collectée qu'avec son accord. Ni imitation de navigateur, ni navigateur sans
  tête. Raison : même principe que §5.2 (pas de ré-extraction de clé) ; un
  accès obtenu en déjouant un refus peut être coupé à tout moment et engage
  la responsabilité du projet.
  Précision (2026-10-09, après Bruno → 200 là où `curl` → 403) : un client
  qui s'identifie honnêtement (`User-Agent: CinemaTower/<version>
  (+<adresse de contact>)`), à une requête par cinéma et par jour, n'est pas
  un contournement. Ce qui l'est : choisir son agent ou ses en-têtes *pour*
  passer le filtre. Si le client honnête est refusé, on s'arrête là.
- **Une semaine n'entre dans le diff que publiée en entier** (proposition du
  2026-10-09, après Landmark) : la collecte du vendredi ne contient la
  semaine suivante que pour les nouveautés ; les films à l'affiche n'y sont
  pas encore. Comparer S+1 ce jour-là produirait un faux « Parti » massif,
  le même défaut que D-003 sous une autre forme. Le jour d'envoi doit suivre
  la publication complète de **toutes** les sources suivies (Landmark :
  mercredi annoncé ; Cineplex : Q10). Corollaire : les avant-premières du
  jeudi tombent dans la semaine précédant la sortie ; à trancher avec Q10.
- **Avant-premières : « nouveau » la semaine de la sortie, pas celle de
  l'avant-première** (proposition du 2026-12-19, après la précision de Yohan
  sur Cineplex ; révisée le même jour après la réponse `/showtimes` du 19) :
  une séance porte, dans le domaine, l'indication « avant-première », que
  l'**adaptateur** remplit **seulement si sa source la marque** (D-002). Une
  fiche dont toutes les séances de la semaine S sont des avant-premières est
  à l'affiche en S avec l'étiquette « avant-première », et ne sera « nouveau »
  qu'en S+1. Raison : sinon l'étiquette « nouveau » est consommée par une ou
  deux séances d'avant-première, et la vraie sortie passe sans marque.
  - Élément nouveau (2026-12-19, Q17) : Cineplex ne marque pas ses
    avant-premières dans `/showtimes`. Le repli heuristique (séances qui
    précèdent le premier vendredi de la fiche) est **retiré** : il étiquetait
    « avant-première » une vraie sortie en milieu de semaine (Angry Birds 3,
    premières séances un mardi, horaire complet) et ne distingue pas un jeudi
    d'avant-première d'un jeudi de sortie.
  - Sans marqueur, une fiche est « nouveau » la première semaine où elle
    joue, avant-première comprise : défaut connu, accepté à l'étape 1. **À
    mesurer** par la collecte quotidienne : il n'existe que si les
    avant-premières sont publiées avant l'envoi de l'infolettre de leur
    semaine (Q10). Sinon la fiche apparaît pour la première fois dans
    l'infolettre de sa sortie et le défaut disparaît de lui-même.
  - Avant-première dans certains cinémas seulement (question de Yohan,
    2026-12-19) : sans effet sur les blocs par cinéma, puisque le diff porte
    sur le couple (cinéma, fiche) ; seul le cinéma de l'avant-première a le
    défaut. Mais « Nouveau partout » (D-008) exige que la fiche soit nouvelle
    la **même semaine** dans tous les cinémas suivis : une avant-première
    dans un seul d'entre eux en fait sortir le film. C'est le cas visé
    (sortie large type Avengers, souvent précédée d'avant-premières).
    **À mesurer** avec le reste du défaut avant de changer la définition.
  - Examinée (idée de Yohan, 2026-12-19) : « nouveau = première séance il y
    a moins de 7 jours ». Non retenue : l'horloge part de la première séance,
    donc de l'avant-première, et ne règle pas le problème ; la fenêtre
    glissante ne s'aligne pas sur un envoi hebdomadaire (selon le jour
    d'envoi, une fiche peut être nouvelle dans deux infolettres ou dans
    aucune). Seule différence utile avec le diff : une reprise après une
    absence ne serait pas « nouveau ».
  - Écartée : la date de sortie de la source (absente de `/showtimes`,
    fausse pour les reprises, inexistante à la Cinémathèque). Reste à
    vérifier : `/movies` (`isEarlyAccess`) et Landmark (`705 Early
    Access`), Q17. À trancher avec `CalculDiff` (étape 1.2).
- **Clé technique + clé naturelle** (proposition de Yohan, 2026-12-15) : chaque
  table a une clé technique générée (`id`, pour les clés étrangères) **et** la
  clé de la source (`source`, `id_source`) sous contrainte `UNIQUE`. La clé
  technique ne sort jamais de la persistance : ni dans le domaine, ni dans une
  URL, ni dans un UID `.ics` (D-001, D-008). Raison : pratique courante (clés
  étrangères compactes, format de la clé source libre) ; l'identité reste la
  clé naturelle, car c'est elle qui dit « cette fiche est celle d'hier ». Une
  source sans identifiant stable : son adaptateur en fabrique un, déterministe.
  À trancher à l'étape 1.4 (schéma).
- **D-010 réécrite** (proposition du 2026-10-09) : chaque fiche s'affiche avec
  le titre que la source lui donne ; un abonné EN au Québec voit « Other
  Mommy » et « Autre Maman » comme deux lignes. Le regroupement VF/VO sur une
  ligne vient avec TMDB (D-009, D-012).

Prochaines vérifications, par ordre de priorité (détail dans `sources.md`) :
1. Paramètre `date` envoyé ou non dans la requête 9195 du 2026-10-09 (Q7).
2. Q14 : `ticketingUrl` / `deeplinkUrl` en fenêtre privée.
3. Q6 : `showStartDateTimeUtc` sur Vancouver (1422).
4. Q10 : Bruno 05 chaque jour du lundi au vendredi.
5. Q5 : forme du 401.
