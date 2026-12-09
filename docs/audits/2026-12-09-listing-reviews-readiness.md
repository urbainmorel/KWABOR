# Avis des fiches — audit avant implémentation

Le [PRD §6.7](../../PRD.md) et le [DetailSheet](../../DESIGN.md) prévoient des avis par lots de trois, triés par date ou par note. L'écriture exige un compte. Un avis peut recevoir des likes et une réponse du gérant. Le gérant doit disposer des droits sur la fiche.

Les fiches Android et iOS affichent déjà la note et le nombre d'avis transmis par le catalogue. À l'ouverture de cet audit, le schéma ne contenait ni table d'avis ni contrat paginé. Le propriétaire a retenu le prénom du profil, puis un pseudonyme si le prénom est absent. La décision et ses règles figurent dans l'[ADR-0042](../adr/0042-published-listing-reviews-and-author-name.md).

## Périmètre proposé

1. **Lecture publique.** Ajouter un contrat versionné qui renvoie les avis publiés pour une fiche publiée. Utiliser un curseur stable avec la date et l'identifiant, précédés de la note pour le tri par note. Traiter chaque changement de tri comme une nouvelle pagination. Aligner le nombre et la note moyenne de la fiche sur les avis publics lorsqu'une fiche reçoit des avis.
2. **Rédaction et modération.** Limiter à un avis par compte et par fiche, éditable par son auteur. Contrôler côté serveur la note, le texte et le rattachement à la fiche. Appliquer la modération à la publication et à la modification. Masquer un avis après trois signalements distincts selon le PRD. Vérifier le retrait des données à la suppression du compte.
3. **Interactions.** Ajouter les likes idempotents, les photos d'avis et la réponse du gérant. Garder les photos d'avis dans la section dédiée et les médias officiels dans la galerie. Vérifier côté serveur la maîtrise de la fiche pour répondre et le statut public de l'avis avant de générer une notification.

## Vérification

Exécuter les tests de base dans GitHub Actions sur la base éphémère. Vérifier la lecture invitée, les tris avec égalités, les pages successives, la dépublication d'une fiche et le masquage d'un avis. Tester les transitions de modération, la modification par l'auteur et la réponse selon les droits d'équipe quand ces opérations seront disponibles. Valider la parité des listes natives, les états vides, le changement de tri et la reprise après erreur. [Règles d'accès Supabase](https://supabase.com/docs/guides/database/postgres/row-level-security)
