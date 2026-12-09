# 0042 — Avis publiés et nom affiché

- **Statut** — accepté
- **Date** — 2026-12-09
- **Décideur** — propriétaire du produit

## Contexte

L’inscription peut laisser le prénom vide. La lecture d’un avis doit fonctionner aussi pour un
invité et afficher le nom choisi sans exposer les champs privés du profil.

## Décision

La projection d’un avis publié utilise le prénom courant du profil, puis le pseudonyme associé
à l’avis quand le prénom est absent. Le formulaire de rédaction demandera un pseudonyme si le
profil ne contient pas de prénom. Si le membre efface plus tard son prénom et que son avis
n’a aucun pseudonyme, les clients affichent un libellé générique localisé.

La table d’avis se trouve dans le schéma privé. La lecture publique renvoie seulement les avis
modérés d’une fiche publiée et écarte les auteurs en cours de suppression du compte. La
réponse expose le nom d’affichage, le contenu, la note, la date et l’identifiant de l’avis.
La suppression du profil entraîne celle de ses avis.

Le contrat versionné charge trois avis par page. Le curseur reprend la date et l’identifiant,
avec la note pour le tri par note. Le changement de tri repart de la première page. La réponse
indique si une page suivante existe.

## Dépendances

Cette décision s’applique au lot de lecture. Le formulaire de rédaction, les compteurs des
fiches, les photos, la modération opérateur, les signalements, les likes et les réponses
seront raccordés via leurs contrats dédiés.
