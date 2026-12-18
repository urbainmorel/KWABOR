# BACKLOG.md — Kwabor

Feuille de route et gates : [docs/v1-production-delivery.md](docs/v1-production-delivery.md).

## En cours

- [x] AUDIT-V1-001 — Auditer l’état réel Android/iOS/Supabase, reconstruire le chemin critique et publier `docs/audits/2026-07-30-v1-production-readiness.md`.
- [x] FND-001 — Créer le scaffold KMP minimal compilable.
- [x] FND-002 — Formaliser les ADR fondateurs.
- [x] FND-003 — Installer le shell Compose partagé.
- [x] FND-007 — Créer la PR `foundation/app-foundations`.
- [x] FND-004 — Ajouter les contrats repositories du catalogue.
- [x] FND-005 — Préparer les migrations Supabase initiales avec RLS.
- [x] MOB-001 — Acter le cadrage mobile-only, iOS SwiftUI, CI macOS et rôles d'équipe vérifiée.
- [x] MOB-002 — Supprimer proprement l'ancienne cible non mobile du build.
- [x] IOS-001 — Créer l'hôte iOS SwiftUI et l'intégration du framework `shared`.
- [x] CI-001 — Ajouter un job GitHub Actions macOS qui compile iOS en simulateur sans signature.
- [x] CI-002 — Vérifier la CI macOS après push et corriger le build Xcode si nécessaire.
- [x] DATA-TEAM-001 — Créer les migrations Supabase équipes, membres, invitations, budgets et tests RLS.
- [x] DOMAIN-TEAM-001 — Ajouter les modèles domaine et contrats repository des organisations vérifiées.
- [x] DATA-TEAM-002 — Implémenter les DTO et repository data des organisations vérifiées.
- [x] DATA-TEAM-003 — Brancher `OrganizationDataSource` sur Supabase PostgREST/RPC.
- [x] DATA-CATALOG-001 — Brancher les repositories catalogue sur Supabase PostgREST.
- [x] AUTH-FOUNDATION-001 — Préparer la session auth partagée et le stockage sécurisé des tokens.
- [x] DATA-CATALOG-002 — Ajouter les contrats et la data Supabase pour Like/Favori catalogue.
- [x] FND-006 — Ajouter les previews UI et tests de design system.
- [x] CI-003 — Débloquer GitHub Actions et relancer les checks des PR ouvertes.
- [x] EXPLORE-001A — Injecter le `CatalogRepository` réel depuis Android/iOS sans secret commité.
- [x] EXPLORE-001B — Rendre les images distantes des cartes catalogue en KMP.
- [x] EXPLORE-001C — Relier Like/Favori au mur souple auth et préparer la queue offline.
- [x] EXPLORE-001 — Créer l'écran Explore lecture seule avec cartes catalogue et états transverses.
- [x] PR-EXPLORE-001 — Finaliser, pousser et merger la PR `feature/explore-read-only` après `quality` et `iOS simulator build` verts.
- [x] AUTH-001A — Brancher le mur souple Explore sur email OTP, profil minimal, acceptations légales et reprise Like/Favori après authentification.
- [x] PR-AUTH-001A — Finaliser, pousser et merger la PR `feature/auth-mvp` après `quality` et `iOS simulator build` verts.

## Livraison V1 active

- [x] V1-GOV-001 — Transformer `PRD.md` §5.1 en feuille de route traçable, accepter les ADR Room/IA/Firebase/FedaPay et protéger `main`.
- [x] PR-V1-GOV-001 — PR `#18` mergée après `quality`, pgTAP et `iOS simulator build` verts.
- [x] INTEGRATION-001 — Fusionner la PR `#50` dans `main` au commit `d173a9d7` après les checks
  exact-head Android, Supabase et Xcode Debug/Staging/Release verts ; confirmer ensuite le run
  post-fusion `30926418990` entièrement vert sur le merge commit.
- [x] STATE-001 — Resynchroniser `docs/V1-PROGRESS.md`, `BACKLOG.md` et `PROJECT_STATE.md` sur
  l'état post-`#50`, sans modifier silencieusement le PRD, le DESIGN ou le périmètre V1.

### Stabilisation du dépôt

- [x] REPO-GOV-001 — Déclarer `urbainmorel/KWABOR` comme seul dépôt GitHub officiel et d'autorité,
  vérifier l'absence de doublon/fork sous le compte et documenter le contrôle reproductible du
  remote `origin`, de l'upstream, de la divergence et du worktree.
- [x] STAB-001 — PR parallèle `#34` fermée sans fusion avec commentaire de supersession ; son parcours
  utile est déjà remplacé par AUTH-UX-001 intégré et STATE-001 resynchronise l'état documentaire.
- [ ] STAB-002 — Retirer les messages techniques et désactiver visuellement toute action sans implémentation réelle après validation des racines V1.
  - [x] STAB-002A — Remplacer les copies internes d'authentification, d'invitation, de consentement et
    d'inscription externe ; rendre explicites les choix facultatifs de confidentialité sur Android/iOS.
  - [ ] STAB-002B — Retirer le placeholder `Socle applicatif en place` et neutraliser les racines sans
    implémentation réelle après validation de la navigation V1.
- [x] STAB-003 — Corriger les templates et runbooks locaux, permettre le build sans fichier fournisseur, verrouiller le wrapper Gradle et refuser en CI les secrets ou artefacts mobiles suivis.
- [x] PR-STAB-003 — Tête de la PR `#37` intégrée dans `main` via `#50` ; PR source fermée avec
  commentaire de supersession, sans nouvelle fusion.

### Architecture et environnements

- [x] CI-004 — Migrer les actions GitHub vers des versions compatibles Node 24 sans modifier les gates.
- [x] ARCH-001 — Remplacer la construction manuelle par des modules Koin et composition roots Android/iOS.
- [x] PR-ARCH-001 — PR `#20` mergée après `quality`, tests du graphe et `iOS simulator build` verts.
- [x] CI-005 — Rendre Detekt effectif sur les source sets KMP et traiter la convention Compose sans baseline ni `@Suppress`.
- [x] PR-CI-005 — PR `#21` mergée après `quality`, pgTAP, tests communs et `iOS simulator build` verts.
- [x] ARCH-002 — Déplacer l'UI Compose et les tokens Android de `shared` vers `androidApp` sans régression visuelle.
- [x] PR-ARCH-002 — PR `#22` mergée après tests JVM, `quality`, pgTAP et `iOS simulator build` verts.
- [x] ARCH-003 — Introduire les ViewModels Auth/Explore, `StateFlow` immuable, intents exhaustifs et effets ponctuels.
- [x] PR-ARCH-003 — PR `#23` mergée après tests de flux, `quality`, pgTAP et `iOS simulator build` verts.
- [x] ARCH-004 — Sortir `DispatcherProvider` du domaine, déplacer son binding dans la composition root et verrouiller les imports/emplacements du domaine via `verifyDomainPurity`.
- [x] PR-ARCH-004 — Tête de la PR `#36` intégrée dans `main` via `#50` ; la PR `#35` est fusionnée
  séparément et la PR source `#36` est fermée avec commentaire de supersession.
- [x] NAV-001 — Livrer navigation Android et SwiftUI natives avec routes et deep links typés.
- [x] PR-NAV-001 — PR `#24` mergée après `quality`, pgTAP et `iOS simulator build` verts.
- [ ] ENV-001 — Terminer Supabase staging, créer Supabase production et Firebase staging/production,
  puis relier les Environments GitHub et contrats de secrets sans valeur sensible.
  - [x] ENV-001A — Livrer les contrats/injections sans secret et protéger les GitHub Environments staging/production.
  - [ ] ENV-001B — Terminer le tier staging existant, créer les projets Supabase production et
    Firebase staging/production dans les organisations choisies par le propriétaire, puis renseigner
    leurs variables/configurations ; aucun CDN ni IAM de publication n'est requis pour l'intro embarquée.
    - [ ] ENV-001B-STAGING — Le projet Supabase existant est désigné staging ; pooler TLS, 21 migrations,
      catalogue Auth/Storage et contraintes sont qualifiés en lecture. La migration ACL,
      l'archivage des fixtures et le test individuel du corpus sont validés. La qualification
      de cohorte reste ouverte, dont B6.02 et Auth/SMTP/OAuth.
    - [x] ENV-001B-PROD — Créer l'autorité Supabase `KWABOR Production` distincte dans l'organisation
      choisie par le propriétaire en `eu-west-1`, vérifier qu'elle est saine et vide, puis fournir
      uniquement sa référence non secrète aux guards staging ; configuration et déploiement restent
      des étapes séparées.
- [x] ANDROID-REL-001 — Ajouter variantes debug/staging/release, versionnement, minification, icônes, splash et signature injectée.
- [x] PR-ANDROID-REL-001 — PR `#26` mergée après `quality`, pgTAP et `iOS simulator build` verts.
- [x] IOS-REL-001 — Ajouter configurations Xcode, entitlements, Privacy Manifest, assets et signature injectée.
- [x] PR-IOS-REL-001 — PR `#27` mergée après `quality`, pgTAP et les trois configurations simulateur vertes.
- [ ] IOS-PRIVACY-001 — Aligner le Privacy Manifest et les déclarations App Store sur les traitements
  réellement livrés.
  - [x] IOS-PRIVACY-001A — Déclarer l'accès direct à `UserDefaults` avec la raison Apple `CA92.1`,
    verrouiller cette déclaration dans le vérificateur d'intégrité et corriger le runbook iOS.
  - [ ] IOS-PRIVACY-001B — Inventorier les données de l'hôte et des SDK, valider collecte, finalités,
    liaison au compte et tracking avec le propriétaire, puis contrôler le Privacy Report Xcode et le
    questionnaire App Store Connect.
    - [x] IOS-PRIVACY-001B1 — Inventorier l'hôte et les SDK, corriger et verrouiller les catégories
      hôte certaines, puis documenter le mapping et les inconnues.
    - [ ] IOS-PRIVACY-001B2 — Valider rétention/finalités/réglages avec le propriétaire, générer le
      Privacy Report de l'archive Release sur macOS et publier les réponses App Store Connect.
- [ ] OBS-001 — Intégrer Firebase Android/iOS pour Analytics, Crashlytics, Performance et Remote Config avec consentement.
  - [x] OBS-001A — Livrer les SDK natifs, contrats typés, consentement refusé par défaut, injection de configuration et gates CI sans secret versionné.
    - [x] Android — Vérifier la disparition du message après désactivation sur un APK sans Firebase et la conservation des demandes de retrait après redémarrage.
  - [ ] OBS-001B — Provisionner les projets Firebase staging/production et vérifier Analytics, Crashlytics, Performance et la capacité Remote Config générique sur appareils avec consentement, valeurs sûres et révocation ; aucun canal média n'y est autorisé.
    - [x] Enregistrer les deux applications dans `kwabor-staging` et injecter leurs configurations dans les Environments GitHub protégés.
- [x] PR-OBS-001A — PR `#28` livrée après tests ciblés, `quality`, pgTAP et les trois configurations iOS simulateur vertes.

### Auth et onboarding

- [x] AUTH-002 — Livrer intro vidéo embarquée, reduced-motion et navigation invité sur Android/iOS.
- [x] PR-AUTH-002 — PR `#29` mergée après vérification média, `quality`, pgTAP et les trois configurations `iOS simulator build` vertes.
- [x] REMOTE-INTRO-001 — Implémentation historique livrée dans `#38`, désormais remplacée par ADR-0021 et non retenue comme état cible V1.
- [x] PR-REMOTE-INTRO-001 — Tête historique `#38` intégrée via `#50`, puis neutralisée dans le même
  arbre par INTRO-STORE-001 conformément à ADR-0021 ; PR source fermée avec commentaire de
  supersession.
- [x] INTRO-STORE-001 — Retirer URL/téléchargement/cache/quarantaine/purge distants, conserver Remote Config pour les flags sûrs, versionner l'intro embarquée sur Android/iOS et imposer une release Store pour tout changement vidéo.
  - [x] Verrouiller la révision initiale `1`, l'égalité Android/iOS et le couplage octets/révision contre la base Git.
  - [ ] Confirmer provenance, droits de diffusion et approbation éditoriale de chaque média avant build Store.
  - [ ] Prouver première lecture, non-répétition, upgrade vers une révision supérieure, offline et reduced-motion sur les deux plateformes.
- [x] PR-INTRO-STORE-001 — Tête de la PR `#43` intégrée dans `main` via `#50` après validations
  locales et CI ; PR source fermée avec commentaire de supersession, tandis que provenance, droits
  et preuves sur appareils restent des gates de release.
- [x] AUTH-003 — Terminer email OTP, mot de passe, identité, ville/GPS, devise et consentements.
- [x] AUTH-004 — Ajouter connexion mot de passe, oubli/réinitialisation, déconnexion et écrans SwiftUI équivalents.
- [x] PR-AUTH-004 — PR `#31` mergée après seconde `quality`/pgTAP verte et compilation SwiftUI Debug/Staging/Release verte.
- [x] BRAND-001 — Restaurer le wordmark officiel complet au lancement Android/iOS, assurer la continuité jusqu'à la première frame et verrouiller l'intégrité des assets en CI.
- [ ] BRAND-002 — Remplacer le monogramme Android de lancement rééchantillonné par la source haute définition du dépôt, verrouiller hash/géométrie, faire confirmer le master officiel et fournir les captures multi-API Android ainsi que le contrôle iOS.
  - [x] Séparer le canevas launcher 108 dp du splash 288 dp et générer les cinq densités directement depuis le master 1254 px.
  - [x] Verrouiller dimensions, hashes, géométrie, cercle sûr et câblage XML actif ; prouver l'idempotence et les refus négatifs.
  - [ ] Faire confirmer par le propriétaire de marque que `kwabor_icone_app.png` est le master officiel, ou fournir son remplacement avant validation perceptuelle finale.
  - [x] Produire et auditer les neuf captures CI API 30/31/36 en `mdpi`/`xhdpi`/`xxxhdpi` — run `30661731938` vert et intégrité technique 9/9.
  - [x] Produire une matrice perceptuellement recevable : les neuf preuves continues du run `30661731938` montrent HOME → monogramme → wordmark complet → intro.
  - [ ] Valider perceptuellement le raccord complet sur appareils Android Pixel/Samsung et iOS.
- [x] AUTH-005 — Intégrer Google Android/iOS, Apple iOS, activation Promoteur, ré-authentification et Edge Function `account-delete`.
  - [x] Implémentation fonctionnelle et documentation terminées sur la branche atomique.
  - [x] Validations finales, base Supabase éphémère, pgTAP/Deno, gates Gradle et compilation Kotlin iOS Simulator terminés.
  - [x] Build Xcode macOS, PR et CI validés avant fusion.
- [x] AUTH-UX-001 — Réduire l'inscription à quatre écrans email/un profil fédéré, rendre l'intro interactive, contextualiser la softwall et différer toute permission avant l'accueil ; portage local validé sur la ligne avancée Store-only.
- [x] AUTH-UX-002 — Dernière étape e-mail simplifiée et édition du profil vérifiée sur le Tecno avec `0.1.0-staging` au commit `9b2263f`.
- [x] PR-AUTH-UX-001 — AUTH-UX-001 intégrée dans `main` via `#50`, avec tests Swift et builds
  Xcode simulateur Debug/Staging/Release exact-head verts ; l'ancienne PR `#34` est fermée sans
  fusion avec commentaire de supersession.

### Offline, préférences et médias

- [x] OFFLINE-001 — Installer Room KMP, schémas exportés et DataStore KMP pour préférences légères.
  - [x] Implémenter le schéma Room v1 Explore, la rétention bornée, l'auto-réparation et les builders Android/iOS.
  - [x] Implémenter DataStore pour ville Explore, locale et devise, avec erreurs de stockage typées et cycle de vie Koin paresseux.
  - [x] Valider 218 tests shared, 160 tests Android, les gates globales, les APK debug/staging minifié et KSP sur les trois cibles iOS.
  - [x] Publier la PR empilée `#40` et obtenir les gates GitHub Actions `quality`/iOS vertes sur le run `30705934250`.
- [x] PR-OFFLINE-001 — Tête de la PR `#40` intégrée dans `main` via `#50` ; PR source fermée avec
  commentaire de supersession.
- [ ] OFFLINE-002 — Implémentation intégrée dans `main` via `#50` ; terminer la qualification
  physique de la persistance locale sensible conformément à ADR-0027.
  - [x] Android : placer Room dans `noBackupFilesDir`, exclure les neuf domaines cloud/D2D et
    basculer en mémoire si la politique disque échoue ; invalider le cache v2 historique.
  - [x] iOS : isoler Room dans un dossier exclu des sauvegardes, protégé et fail-closed avec repli
    mémoire ; invalider le cache v2 historique.
  - [x] Verrouiller les politiques sources, les manifestes fusionnés et la compilation Kotlin/Native par tests.
  - [x] Qualifier l’APK debug sur émulateur Android 11/API 30 : la cible 36 ne porte pas le flag
    runtime `ALLOW_BACKUP` et `bmgr backupnow` répond `Backup is not allowed`, sans jeu restaurable.
  - [ ] Qualifier avec `bmgr` les API 31/36.1 puis un transfert sur appareil Android/OEM ; confirmer
    notamment qu’aucune donnée privée n’entre dans le nouveau transfert Android↔iOS.
  - [ ] Exécuter le test filesystem sur simulateur macOS puis qualifier exclusion/protection sur appareil iOS.
- [x] SYNC-001 — Persister l'outbox, coalescer Like/Favori, appliquer idempotence, backoff et drain réseau/session.
  - [x] Ajouter Room v4 et les migrations non destructives `1/2/3 -> 4`, avec capacité bornée,
    coalescence, CAS et éviction fail-closed des lignes corrompues.
  - [x] Ajouter les setters Supabase idempotents et account-fenced, puis couvrir ACL, RLS,
    dépublication, retry et concurrence avec la suppression de compte.
  - [x] Intégrer hydratation, drain/backoff, foreground et retry à Explore/Favoris Android/iOS,
    cloisonnés par compte et epoch de session.
  - [x] Bloquer et purger l'outbox avant toute suppression de compte, y compris avant le sélecteur
    d'identité sociale, sans pouvoir cibler un autre compte après une course de session.
- [x] PR-SYNC-001 — PR `#59` fusionnée dans `main` au commit `0f785062`, vérifié par le run
  post-fusion `31378013483`.
- [ ] DRAFT-001 — Synchroniser les brouillons avec version optimiste et conservation des deux versions en conflit.
- [ ] MEDIA-001 — Créer buckets/RLS, uploads temporaires, validation, downsampling, dérivés et Edge Function `media-finalize`.

### Explore, recherche, détail et devises

- [x] CATALOG-002 — Ajouter un RPC de résumé catalogue paginé par curseur et supprimer le N+1 média.
- [x] PR-CATALOG-002 — Tête de la PR `#39` intégrée dans `main` via `#50` ; PR source fermée avec
  commentaire de supersession.
- [ ] EXPLORE-002 — Finaliser Explore Android/iOS : pagination, refresh, filtres, ville/GPS, sponsors et cache.
  - [x] EXPLORE-002A — Livrer le mur offline-first, la pagination/déduplication, le refresh non destructif,
    la ville persistée/GPS, les référentiels Room v2 et les catégories serveur réelles.
  - [ ] EXPLORE-002B — Versionner les tris/filtres prix-date-événement et le plafond sponsorisé côté serveur,
    puis les brancher sans classement client divergent.
    - [x] EXPLORE-002B1 — Ajouter `event_details`, ses invariants parent/enfant, ses grants/RLS,
      un seed canonique et sa couverture pgTAP sans modifier le classement catalogue existant.
    - [x] PR-EXPLORE-002B1 — Tête de la PR `#42` intégrée dans `main` via `#50` après le run
      `30729830885` vert ; PR source fermée avec commentaire de supersession.
    - [ ] EXPLORE-002B2 — Figer la popularité, les placements sponsorisés et les intervalles de dates,
      puis livrer le RPC/cursor v2 et les contrats mobile correspondants.
      - [x] EXPLORE-002B2A — Figer et tester côté serveur popularité, intervalles de dates, placement
        et plafond sponsorisé, sans raccorder d'UI dans ce lot.
      - [ ] EXPLORE-002B2B — Raccorder le contrat versionné aux clients Android/iOS sans classement
        client divergent.
        - [x] EXPLORE-002B2B1 — Livrer le socle mobile v2 : gateway KMP strict séparé du catalogue
          v1, tri serveur par onglet, pagination liée au curseur/snapshot, validation cumulative des
          deux sponsors, cache `explore-feed:v2` dans Room v3 avec lecture de secours v1, puis cartes
          natives Android/iOS alignées sur l'alt, la date, « Terminé » et « Sponsorisé ».
        - [ ] EXPLORE-002B2B2 — Livrer les filtres avancés Android/iOS avec le classement serveur.
          - [ ] Qualifier sur les deux plateformes les prix en XOF pour les établissements,
            les périodes civiles du Bénin pour les événements, la réinitialisation et le cache
            associé à chaque filtre.
          - [ ] Décider si le multi-ville étend le RPC actuel, qui accepte une seule ville, ou reste
            hors de ce contrat versionné.
          - [ ] Décider le coût et l'autorité du compteur live ainsi que le partage des filtres entre
            Explore et Search avant d'étendre le premier lot.
  - [x] PR-EXPLORE-002A — Tête de la PR `#41` intégrée dans `main` via `#50` après le run
    `30723036248` vert pour `quality`, iOS et Android API 30/31/36 ; PR source fermée avec commentaire
    de supersession.
- [x] EXPLORE-IOS-001 — Livrer Explore SwiftUI avec les mêmes états et capacités fonctionnelles que le mur Android disponible.
  - [x] Partager le runtime intents/état/effets, brancher le cache Room, la pagination, le refresh, la ville/GPS et les interactions avec soft wall d'authentification.
  - [x] Livrer la grille SwiftUI native, ses états chargement/vide/offline/erreur, l'image pipeline borné et les politiques d'accessibilité/adaptation.
  - [x] Ajouter un smoke test iOS simulateur qui rouvre Room et DataStore sur disque, le brancher à la CI macOS et borner son exécution.
  - [x] Passer la porte locale complète et trois revues indépendantes sans P0/P1/P2 résiduel.
- [x] PR-EXPLORE-IOS-001 — Tête de la PR `#44` intégrée dans `main` via `#50` après le run
  exact-head `30741677132` vert ; PR source fermée avec commentaire de supersession et preuve
  VoiceOver sur appareil toujours requise pour la release.
- [ ] HISTORY-001 — Conserver l’historique de recherche utile à Search, l’Assistant IA et au fil organique.
  - [x] ADR-0029 — Plafond serveur de 200 requêtes canoniques distinctes
    actives par compte, plafond local de 50 par scope et par appareil, personnalisation désactivée
    par défaut et resoumission canonique identique remontant l'entrée existante sans doublon.
  - [x] HISTORY-001-FOUNDATION — Partager la canonicalisation avec Search et livrer les modèles,
    scopes, préférences, demandes et contrats repository en domaine Kotlin pur, avec texte expurgé
    des représentations de diagnostic et tests des invariants.
  - [x] HISTORY-001A — Créer l’autorité Supabase propriétaire avec upsert/liste/effacement bornés,
    appliquer le plafond serveur de 200, la cascade de suppression de compte et la couverture pgTAP ;
    garder la rétention glissante proposée de 180 jours inactive jusqu'à validation Juridique/DPO.
    - [x] RPC `*_v1`, RLS propriétaire, grants RPC-only, préférence désactivée, verrou concurrent
      par compte, plafond 200 et purge de compte livrés sans activer la rétention.
    - [x] Run exact-head `30938251112` vert : 85 assertions HISTORY, 899 assertions pgTAP au total
      et 11 assertions de concurrence HISTORY, sans déploiement automatique d’environnement distant.
  - [ ] HISTORY-001B — Capturer uniquement les requêtes soumises, appliquer le plafond local de 50
    par scope et appareil, isoler invité/comptes dans Room, synchroniser le même compte et proposer
    l’import invité explicitement.
    - [x] Rédiger ADR-0031 en statut proposé : génération, révisions, tombstones sans texte,
      watermark, idempotence, isolation de session et transition V1/V2.
    - [ ] Faire arbitrer tous les gates et acteurs listés dans ADR-0031 — Produit, Sécurité,
      Juridique/DPO et Opérations — avant toute migration V2, outbox Room ou activation de
      synchronisation.
  - [ ] HISTORY-001C — Ajouter récents Android/iOS, effacement unitaire/global et contrôle distinct
    de personnalisation désactivé par défaut, sans texte libre dans analytics ou logs ; purger les
    signaux dérivés avec le compte et ne fournir à l’IA/au fil organique que des signaux structurés
    et bornés. L'activation de la personnalisation reste bloquée jusqu'à validation Juridique/DPO.
- [ ] SEARCH-001 — Livrer récents durables, autocomplétion, résultats, filtres et fallback texte offline.
  - [x] SEARCH-001A — Livrer la recherche lexicale versionnée publiée-only, pagination, résultats
    Android/iOS et repli Room borné sans persistance de requête.
    - [x] Implémentation KMP, Compose, SwiftUI, RPC/RLS/grants, tests ciblés et ADR locaux.
    - [x] Prouver le commit exact par la CI GitHub parallèle, dont Xcode Debug/Staging/Release, puis
      l'intégrer dans `main` via `#50`.
  - [ ] SEARCH-001B — Livrer les suggestions, les filtres avancés et le raccord aux récents de HISTORY-001.
    - [x] SEARCH-001B1 — Intégrer les suggestions Android/iOS et vérifier le RPC public en mode
      invité sur staging. La réponse est bornée à six fiches publiées et le catalogue en cache
      sert de repli hors ligne. Les frappes restent hors de l'historique de recherche.
    - [x] Vérifier la saisie, la sélection et l'ouverture de la fiche sur le Tecno.
    - [ ] Vérifier le même parcours sur un iPhone physique.
- [ ] DETAIL-001 — Livrer le DetailSheet paramétrable avec médias officiels, champs typés, carte et billetterie externe.
  - [x] DETAIL-001A — Livrer le read model atomique publié-only `get_catalog_detail_v1`, ses champs typés,
    contraintes/ACL, son mapping KMP strict et les garde-fous honnêtes du mur Android.
  - [x] PR-DETAIL-001A — Tête de la PR `#45` intégrée dans `main` via `#50` après le run exact-head
    `30759824206` vert ; PR source fermée avec commentaire de supersession.
  - [x] DETAIL-001B — Livrer le DetailSheet Android Compose connecté au read model, sans stub ni CTA factice.
    - [x] Brancher les six variantes, les médias officiels, les champs typés, les horaires, les prix XOF,
      les lieux et les états chargement/introuvable/offline/erreur.
    - [x] Rafraîchir localement les statuts temporels, borner les libellés courts SQL/Kotlin et couvrir
      concurrence, Unicode, médias, accessibilité et politique d'actions par tests.
  - [x] PR-DETAIL-001B — Tête de la PR `#46` intégrée dans `main` via `#50` après le run exact-head
    `30775732082` vert ; PR source fermée avec commentaire de supersession.
  - [x] DETAIL-IOS-001 — Livrer l'écran détail SwiftUI natif avec parité fonctionnelle et accessibilité.
  - [x] PR-DETAIL-IOS-001 — Tête de la PR `#47` intégrée dans `main` via `#50` après le run exact-head
    `30780564021` vert ; PR source fermée avec commentaire de supersession et preuve VoiceOver sur
    appareil toujours requise pour la release.
  - [ ] Qualifier la galerie des photos officielles en plein écran sur Android et iOS, avec balayage,
    commandes accessibles de navigation, zoom et retour à la photo consultée.
- [ ] REVIEWS-001 — Ajouter avis paginés, création/édition, photos, likes et réponse Promoteur.
  - [ ] Qualifier le contrat de lecture des avis publiés et sa projection prénom ou pseudonyme
    sur la base éphémère, puis raccorder la section des avis sur les deux clients natifs.
  - [ ] Qualifier la création et la modification par l’auteur, avec révision et mise en attente de
    modération, puis raccorder le formulaire Android et iOS.
- [ ] ACTIONS-001 — Ajouter partage, itinéraire, contact, signalement, guide et claim.
  - [x] ACTIONS-001A — Livrer les actions externes réellement disponibles sur Android/iOS : itinéraire,
    téléphone, WhatsApp, site, email, menu et billetterie, avec désactivation des événements terminés.
  - [x] PR-ACTIONS-001A — Tête de la PR `#48` intégrée dans `main` via `#50` ; PR source fermée avec
    commentaire de supersession et matrice exact-head de `#50` remplaçant l'ancienne preuve API 36
    incomplète sans relâcher les critères d'acceptation.
  - [x] GUIDE-001B — Livrer la découverte publique « Trouver un guide » : contrat RPC
    versionné, filtres destination/langue/spécialité, pagination, cartes et ouverture du détail sur
    Android Compose et iOS SwiftUI, sans nouvel onglet racine ni sponsoring.
  - [x] PR-GUIDE-001B — GUIDE-001B intégrée dans `main` via `#50` après validation sur base Supabase
    éphémère et builds
    Xcode simulateur exact-head verts ; la preuve VoiceOver/appareil reste ouverte.
  - [x] ACTIONS-001C1 — Livrer la route interne stricte de fiche Android/iOS : validation
    UUID partagée, dernier lien valide restaurable, attente intro/bootstrap/E3, ouverture Accueil puis
    détail, acquittement conditionnel et invalidation lors des resets sensibles.
  - [x] PR-ACTIONS-001C1 — ACTIONS-001C1 intégrée dans `main` via `#50`, avec PolicyTests Swift et
    builds Xcode simulateur verts ; le parcours connecté sur appareils configurés reste une gate de release.
  - [ ] ACTIONS-001C — Livrer partage et signalement réels avec contrats serveur et parcours natifs.
    - [ ] ACTIONS-001C2 — Après validation des décisions de
      [`l'audit du 3 août`](docs/audits/2026-08-03-actions-001c-reporting-readiness.md), livrer le
      signalement fortement typé d'une fiche : RPC idempotent, RLS/ACL, UI Android/iOS et analytics
      sans PII.
  - [ ] ACTIONS-001D — Livrer le claim sécurisé relié aux organisations vérifiées et aux droits RLS.
- [ ] FX-001 — Livrer `exchange-rates-sync` avec Open Exchange Rates, cache sept jours du dernier taux valide puis repli XOF.

### Profil, paramètres, Social et contribution

- [ ] PROFILE-001 — Livrer profils personnel/public, publications, contenus, favoris, statistiques et édition.
  - [x] FAVORITES-001A — Livrer une lecture paginée propriétaire et un écran Favoris Android/iOS
    minimal ouvrant le détail ; conserver l'outbox persistante et les filtres avancés dans des lots
    séparés.
    - [x] FAVORITES-001A1 — Livrer l'autorité Supabase : read model propriétaire keyset, filtre par
      type, mutation idempotente, retrait d'une fiche dépubliée, purge de compte et concurrence ;
      conserver les RPC legacy jusqu'au raccord KMP atomique.
    - [x] FAVORITES-001A2 — Raccorder repository/runtime partagé puis les écrans Android/iOS natifs,
      avec cloisonnement par session, synchronisation bidirectionnelle avec Explore, pagination et
      accessibilité ; conserver Room et l'outbox persistante dans SYNC-001.
- [ ] SETTINGS-001 — Livrer sécurité, sessions, préférences, thème, langue/devise/date, légal et Danger Zone.
  - [x] Afficher la version de l’application et ouvrir les CGU et la politique de confidentialité
    actives depuis Paramètres → À propos sur Android et iOS.
  - [x] SETTINGS-001A — Séparer Profil et Paramètres sur Android/iOS, afficher l'identité et la méthode
    de connexion, puis livrer déconnexion et suppression de compte sans faux réglage.
  - [x] SETTINGS-001B — Exposer les trois consentements d'observabilité réels dans Paramètres sur
    Android/iOS, couper immédiatement les portes applicatives lors d'un retrait et persister les
    maintenances fournisseur asynchrones jusqu'à leur succès.
    - [x] Android : retirer l'initialisation Firebase automatique, garder Crashlytics manuel et rendre
      les purges diagnostics/FID crash-safe, réessayables et protégées contre les callbacks obsolètes.
    - [x] Android : retirer les permissions d'attribution héritées et vérifier les manifestes fusionnés
      debug/staging/release dans la gate Gradle.
    - [x] Android : rejeter après évaluation Gradle toute dépendance Firebase hors `androidApp` et
      verrouiller l'inventaire exact des scripts de build audités.
    - [x] Android/iOS : verrouiller les sources auditées et interdire tout accès Firebase hors des
      adaptateurs plateforme approuvés.
- [ ] SOCIAL-001 — Ajouter schéma/RLS feed, follows, post likes, médias, compteurs et pagination.
- [ ] SOCIAL-002 — Livrer le feed photo/diaporama Android avec mention ≤ 25 %, Like, suivi et partage.
- [ ] SOCIAL-IOS-001 — Livrer le feed SwiftUI avec parité fonctionnelle et accessibilité.
- [ ] SOCIAL-003 — Livrer le composeur, rattachement obligatoire, ordre, alt text, progression/retry et watermark.
- [ ] LISTING-001 — Livrer menu `+`, ListingWizard, polygone Bénin, champs typés, brouillons et preview réelle.
- [ ] MISSING-001 — Livrer « Signaler un lieu manquant » sans droit de création de fiche.

### Modération, traduction et notifications

- [ ] MOD-001 — Livrer `moderate-content` : validation, déduplication/GPS, texte/image, risque et quarantaine fail-closed.
- [ ] MOD-OPS-001 — Ajouter RPC opérateur sécurisés, journal d'audit et recours sans nouveau client applicatif.
- [ ] TRANSLATION-001 — Traduire à l'affichage avec cache serveur en conservant toujours le texte source.
- [ ] NOTIF-001 — Ajouter préférences, tokens device, campagnes, lecture/masquage et RLS.
- [ ] NOTIF-002 — Livrer `notifications-dispatch`, remise FCM/APNs, quotas sponsorisés, silence nocturne, retry et deep links.
- [ ] NOTIF-003 — Livrer le centre et les réglages de notifications Android.
- [ ] NOTIF-IOS-001 — Livrer le centre et les réglages de notifications SwiftUI.

### Organisations, promotion, paiement et IA

- [ ] B2B-001 — Relier fiches, claims, campagnes et budgets aux organisations avec droits RLS cumulatifs.
- [ ] B2B-002 — Ajouter vérification à score, recours/escalade et gestion des membres sans auto-attribution critique.
- [ ] B2B-003 — Livrer dashboard Promoteur Android/iOS : fiches, avis, équipe, stats, facturation, claims et guide.
- [ ] PAYMENT-001 — Ajouter devis serveur, ledger, idempotence, événements webhook et reçus.
- [ ] PAYMENT-002 — Livrer `payment-create-fedapay` et `payment-webhook-fedapay` avec signature, anti-replay et rapprochement.
- [ ] PAYMENT-003 — Livrer promotion/paiement Android/iOS et prouver sandbox puis transactions live MTN/Moov.
- [ ] AI-001 — Ajouter pgvector et indexer uniquement les fiches publiées avec `text-embedding-3-small`.
- [ ] AI-002 — Livrer `ai-discover`, recherche hybride, validation 3–5 fiches et réponses structurées.
- [ ] AI-003 — Ajouter routage OpenAI → Gemini → OpenRouter, quotas, budget et alertes serveur.
- [ ] AI-004 — Livrer assistant Android/iOS et « Surprenez-moi » pondéré sans génération libre.

### Qualification, bêta et publication

- [x] BETA-SCOPE-001 — Accepter le profil de livraison V1 bêta fermée catalogue dans ADR-0036,
  sans déclarer la V1 complète du PRD terminée.
- [x] BETA-PLAN-001 — Définir l'objectif unique, le chemin critique, les tâches, les gates et la
  stratégie de tests proportionnée dans `docs/closed-beta-delivery-plan.md`.
- [x] BETA-CATALOG-001 — Livrer un manifeste vérifié de 60 fiches complètes : 15 lieux,
  15 événements, 15 hôtels et 15 restaurants, répartis à parts égales entre Cotonou, Ouidah et
  Porto-Novo.
- [x] BETA-MEDIA-001 — Générer, revoir et optimiser 180 JPEG 3:4 réalistes, sans EXIF/GPS,
  avec alt unique et manifeste SHA-256 ; aucun visuel ne doit être embarqué dans les apps.
- [x] BETA-SEED-001 — Ajouter un seed démo idempotent séparé du seed canonique, un bucket Storage
  staging sans écriture client, un upload immuable et les tests prouvant exactement 60 fiches.
- [x] BETA-NAV-001 — Restreindre Android/iOS à l'allowlist `Explorer · Compte`, retirer les
  placeholders et traiter les deep links des racines différées sans écran mort.
  - L'aperçu Android affiche les cinq icônes dans une capsule flottante sans bordure. Les destinations
    différées sont désactivées. La recherche compacte et ses libellés contextuels sont validés
    sur le Tecno. Le fond de l'icône active épouse l'arrondi de la barre aux extrémités.
- [x] BETA-OBS-001 — Instrumenter localement le dénominateur crash-free par session applicative
  sans PII, uniquement avec Analytics et Diagnostics consentis, avec seuil d'inactivité de
  30 minutes, révocation durable et parité de cycle de vie Android/iOS. La preuve Firebase sur
  staging et les sessions réelles de cohorte restent ouvertes.
- [ ] BETA-STAGING-001 — Charger le corpus en staging, prouver rollback, offline, performances,
  accessibilité et builds signés avant d'ouvrir la cohorte ; provisioning et preuves opérateur suivis
  dans [l'issue #61](https://github.com/urbainmorel/KWABOR/issues/61). La réussite du job CI
  `supabase_database` sur une base éphémère ne clôt pas ce ticket.
  - Le 8 décembre 2026, le mainteneur reporte la distribution interne en attendant les comptes
    Apple Developer et Google Play Console et poursuit le développement V1.
  - [x] BETA-STAGING-001A — Les Environments GitHub sont sans bypass administrateur et limités aux
    branches protégées. L'accès staging via pooler TLS et la politique du mainteneur unique sur
    `main` pour le catalogue fictif sont validés. L’ADR-0039 définit la politique de mainteneur
    unique pour Auth et les canaux internes.
  - [x] BETA-STAGING-001B — Livrer sans exécution live les workflows plan/apply/verify Auth,
    sauvegarde/restauration B6.02, migrations et archivage exact des quatre fixtures.
  - [x] BETA-STAGING-001C — Terminer le jalon catalogue sur le Tecno. La preuve de staging
    reconstructible prévue par ADR-0038, la migration ACL, l'archivage, les 180 médias et les
    60 fiches sont vérifiés. Sur le Tecno, le parcours invité, les photos et la recherche sont
    validés. Une fiche déjà consultée s'ouvre après un redémarrage hors ligne et la recherche
    fonctionne à la reconnexion avec l'APK `0.1.0-staging` du commit `cb8e376`.

- [ ] QUAL-001 — Ajouter tests Compose/Roborazzi, XCTest/XCUITest, contrats Edge Functions et E2E critiques.
- [ ] SEC-001 — Vérifier RLS négative, IDOR, account delete, replay, rate limiting, secrets, médias et migrations.
  - [x] SEC-001A — Fermer les contournements OAuth/onboarding, Social, membres, claims, signalements et classification des fiches ; hotfix ACL séparé de la taxonomie et 316 assertions pgTAP sur base éphémère vertes.
  - [x] SEC-001B — Faire deux revues techniques, publier la PR brouillon `#35` et obtenir `quality` + `iOS simulator build` verts.
  - [x] SEC-001C — PR `#35` fusionnée dans `main` le 4 août 2026 ; déploiement et preflight restent
    couverts séparément par SEC-001D/E.
  - [ ] SEC-001D — Exécuter la préflight des données historiques, prouver sauvegarde/restauration et approuver toute quarantaine avant déploiement persistant.
  - [ ] SEC-001E — Qualifier Storage, rate limiting, secrets, advisors et tests IDOR restants sur staging.
  - [x] SEC-001F — Retirer mot de passe, ID token et nonce du body `account-delete` grâce à un client
    Auth éphémère avec `MemorySessionManager` et `LogLevel.NONE` ; limiter le body à
    `idempotency_key`, puis vérifier côté serveur identité, AMR fraîche et session live par RPC
    atomique avant toute mutation. La reprise après redémarrage conserve une sentinelle de profil
    pseudonymisée, privée et non modifiable, puis utilise une nouvelle session éphémère si Auth
    existe encore ; après suppression Auth, seule la réconciliation serveur termine le tombstone.
    Tests Kotlin ciblés Android et compilation des tests Kotlin/Native iOS X64 verts, Deno 20/20,
    base Supabase éphémère et 753 assertions pgTAP ainsi que la porte globale
    `spotlessCheck detekt check` vertes.
- [ ] PERF-A11Y-001 — Prouver P75 Explore, AA, TalkBack/VoiceOver, mémoire et consommation data.
  - [x] PERF-A11Y-001A — Instrumenter localement le first usable viewport Explore Android/iOS avec
    horloge monotone, confirmation de rendu, générations anti-doublon et consentement diagnostics
    fail-closed.
  - [ ] PERF-A11Y-001B — Exécuter et archiver B7.10 sur appareils physiques : par plateforme,
    10 mesures cold et 20 warm sous le profil réseau gelé, sans mesure simulée.
- [x] DOC-001 — Livrer README, index, setup, architecture, data model, testing, environment, deployment et contribution.
- [ ] OPS-001 — Livrer runbooks auth, push, paiement, sauvegarde/PITR, incident et rollback.
  - [x] OPS-001A — Livrer le runbook Auth/session/suppression avec diagnostics en lecture seule,
    seuils cron, reprises autorisées, no-go explicites et revue indépendante.
  - [ ] OPS-001B — Raccorder les alertes non-PII, prouver cron/fallback et exécuter l'exercice staging.
- [ ] BETA-001 — Exécuter la bêta 10 Android/5 iOS sur sept jours avec zéro P0/P1 et ≥ 99,5 % sans crash.
- [ ] STORE-ANDROID-001 — Produire AAB signé, fiche Play, privacy/data safety et plan de rollout.
- [ ] STORE-IOS-001 — Produire archive/TestFlight, fiche App Store, privacy et validation de signature.
- [ ] RELEASE-001 — Valider rollback, flags de coupure, sauvegardes/PITR et rollout 5 % → 25 % → 50 % → 100 %.

## Hors V1

- Anglais, vidéo/commentaires Social, voix IA et statistiques avancées : V1.1.
- TikTok et langues PT/DE/ES/IT : V1.2+.
- Réservation de table/chambre et billetterie intégrée : V2+.
- Tout autre client applicatif : exclu du produit.
