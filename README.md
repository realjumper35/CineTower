# CinemaTower

Une infolettre hebdomadaire qui dit **ce qui arrive et ce qui part** dans les
cinémas que vous suivez.

> **En construction.** Le cœur du projet (la comparaison de deux semaines) est en
> cours d'écriture. Il n'y a pas encore de site ni d'envoi de courriels.

## L'idée

Les horaires de cinéma, on les trouve partout. Mais personne ne vous prévient
qu'un film joue pour la dernière semaine près de chez vous. CinemaTower prend
chaque jour une « photo » de la programmation, compare deux semaines, et en tire
l'essentiel : nouveau, à l'affiche, parti.

```mermaid
flowchart LR
    S[Source<br/>ex. Cineplex] --> A[Adaptateur<br/>traduit les données]
    A --> B[(Base<br/>une photo par jour)]
    B --> D[Diff<br/>nouveau / parti]
    D --> I[Infolettre]
```

Chaque source a son propre adaptateur, et le reste du code ne sait pas d'où
viennent les données : ajouter une chaîne de cinémas ne touche pas au cœur.

**Technique :** Java 25, Spring Boot 4, PostgreSQL, Thymeleaf.

## Comment j'utilise l'IA

Je développe ce projet avec Claude, et je préfère le dire clairement. Ce n'est pas
du *vibe coding* : je ne demande pas une application pour accepter ce qui sort. Je
m'en sers comme d'un développeur senior à côté de moi, qui m'explique, me
questionne et me relit.

- **On réfléchit avant de coder.** Les choix importants sont discutés, puis écrits
  avec leur raison dans [`decisions.md`](decisions.md).
- **Le cœur, c'est moi qui le travaille.** Claude prépare la structure et les tests
  avec des questions à résoudre ; j'écris la logique, il la relit. Quand je bloque,
  il m'explique, et parfois il écrit.
- **Le code technique, il l'écrit, je le relis.** Adaptateurs, base de données,
  appels de bibliothèques, configuration.
- **La règle :** rien n'entre dans le projet que je ne sache expliquer.

Le but est autant d'apprendre que de livrer. La méthode complète est dans
[`CLAUDE.md`](CLAUDE.md).

## Pour en savoir plus

- [`cinematower.md`](cinematower.md) : le produit et la feuille de route
- [`decisions.md`](decisions.md) : les décisions et leurs raisons
- [`sources.md`](sources.md) : ce que j'ai observé sur chaque source de données
- [`docs/`](docs) : les schémas (à ouvrir avec draw.io)

Projet personnel, sans lien officiel avec les cinémas ou les exploitants cités.
