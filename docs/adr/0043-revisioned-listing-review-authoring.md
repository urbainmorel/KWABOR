# 0043 — Écriture des avis avec contrôle de révision

- **Statut** — accepté
- **Date** — 2026-12-09

## Contexte

Un membre peut rédiger un seul avis par fiche. Il doit pouvoir retrouver son texte pour le corriger.
Une nouvelle tentative après une coupure réseau peut arriver après une autre modification, une
décision de modération ou une demande de suppression du compte.

## Décision

Le serveur déduit l’auteur de la session active et vérifie qu’elle correspond au compte attendu par
le formulaire. La lecture et l’écriture réservées à l’auteur passent par deux contrats versionnés.
L’écriture partage le verrou transactionnel de la suppression du compte.

Chaque contenu possède un numéro de révision. Une modification doit présenter la révision courante.
Le serveur conserve la révision et l’état de modération lorsqu’une demande répétée porte sur le même
contenu. Une modification acceptée avance la révision et replace l’avis en attente de modération.

Le serveur utilise le pseudonyme uniquement lorsque le prénom est absent dans la projection publique.
Le formulaire doit fournir un pseudonyme à la rédaction lorsque le profil ne contient pas de prénom.

## Conséquences

- Le formulaire peut reprendre un avis en attente ou rejeté, puis recharger la version actuelle en cas de conflit.
- Un avis modifié disparaît de la liste publique pendant sa nouvelle modération.
- La publication devra porter sur la révision effectivement examinée par le modérateur.

[Règles de lecture des avis](0042-published-listing-reviews-and-author-name.md)

Les 18 assertions de rédaction passent sur la base éphémère avec les contrôles de sécurité.
[Run GitHub Actions](https://github.com/urbainmorel/KWABOR/actions/runs/48336113122)
