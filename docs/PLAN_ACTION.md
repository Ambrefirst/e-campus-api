# Plan d'action eCampus — API, Flutter, design et livraison

Dernière mise à jour : 18 décembre 2026
Statut global : **socle API vérifié, prototype Flutter encore mocké**.
Documents liés :
- [`RESUME_API_ET_UI.md`](../RESUME_API_ET_UI.md) — état factuel vérifié.
- Dépôt frontend : `e-campus-ui` → `docs/AUDIT_UI.md`, `docs/DESIGN_SYSTEM.md`, `docs/API_MAPPING.md`.
- [`CONTRIBUTING.md`](../CONTRIBUTING.md) — conventions Git et qualité.

> Légende des statuts : **Fait** (vérifié), **Partiel** (existe mais incomplet), **À faire** (validé dans le plan), **À valider** (idée proposée, pas une exigence tant qu'elle n'est pas arbitrée).
> Légende des tailles : **S** ≤ 1 j, **M** 2–3 j, **L** 4–6 j, **XL** > 6 j (ordre de grandeur développeur, hors design).

---

## 1. Vision produit et principes directeurs

### 1.1 Ce que l'on construit

eCampus est une **application de gestion scolaire augmentée d'une couche sociale** :
- le socle scolaire reste la priorité : cours, supports, travaux, échéances, notes privées, absences, démarches ;
- les codes des réseaux sociaux (fil, réactions, commentaires, messages, profil, notifications, micro-interactions) servent la **vie étudiante et l'entraide**, sans diluer l'information académique ;
- chaque rôle possède son espace et ses permissions : **Étudiant**, **Enseignant**, **Administrateur**.

### 1.2 Règles non négociables

1. **Source de vérité** : une nouveauté peut apparaître dans l'accueil, mais elle renvoie toujours à sa source (cours, calendrier, annonce, message).
2. **Séparation officiel / communautaire** : annonces officielles et publications étudiantes ne se mélangent jamais dans le même flux sans distinction visuelle claire.
3. **Confidentialité** : notes, dossier scolaire, absences, frais, messages et données de santé/scolarité ne sont visibles que des ayant-droits. Pas de classement public de popularité ni de scores d'élèves exposés.
4. **Pas de fausse fonctionnalité** : tant qu'une action n'est pas branchée, elle est soit retirée, soit explicitement étiquetée « démo » dans un environnement de développement. Aucun faux badge, faux compteur, faux téléchargement ou faux envoi en production.
5. **Travail hors classe ≠ examen surveillé** : on ne renomme pas tout en « Projets ». Les types sont explicites : TP, exercice, projet, évaluation surveillée, contrôle continu, oral, etc.
6. **Profil** : bio, informations nommées et liens modifiables uniquement par le propriétaire ; les visiteurs voient le résultat final sans bouton « Modifier ».
7. **Permissions côté serveur** : l'interface masque ce qui n'est pas autorisé, mais le serveur reste seul juge (`403` sinon). La bascule de rôle locale de démonstration disparaît de la version de production.
8. **Fluidité ≠ décoration** : animations courtes, utiles et respectueuses de « réduire les animations » ; performances mesurées avant ajout d'effets coûteux.
9. **Traçabilité** : chaque évolution significative met à jour le code, les tests, le plan/CHANGELOG et la doc d'API concernée.

### 1.3 Ce qui est bon de faire, à éviter ou à reporter

| Décision | Éléments |
|---|---|
| **À faire prioritairement** | Auth réelle et fiable ; profil éditable + photo modérée ; cours/leçons/ressources ; travaux et calendrier fusionné ; notes privées filtrables ; annonces/notifications typées ; dashboards ; couche réseau Flutter et refonte de l'état ; communauté et messagerie complètes ; interfaces Enseignant/Admin ; accessibilité et performances. |
| **À garder du prototype** | Palette papier/bordeaux/or, carte d'identité profil, navigation à 5 onglets, coque desktop, onglets de cours, filtres calendrier, feed distinct des annonces, double-tap cœur, recherche/modale notifications, ton visuel sobre. |
| **À corriger avant toute nouvelle feature** | Index Git/documentation ; test widget cassé ; faux compteurs et actions simulées ; `SingleChildScrollView` + listes `shrinkWrap` ; blur sur chaque carte ; mode sombre partiel ; polices non embarquées ; petits textes < 12 px ; bascule de rôle locale. |
| **À éviter** | Fil infini sans fin ni repère ; classement public de popularité ; Likes visibles comme mesure de valeur scolaire ; notifications agressives ; upload sans limite de taille/type ; stockage de secrets dans le dépôt ; modification de migrations Flyway déjà appliquées ; suppression de l'historique Git. |
| **À reporter / valider plus tard** | Stories 24 h, sondages, chat temps réel complet (WebSocket/SSE), présence « en ligne », gamification, cartographie du campus, push FCM, thèmes dynamiques. |

---

## 2. État vérifié au 18 décembre 2026

### 2.1 Backend (`e-campus-api`)

- Spring Boot 4 / Java 21 à l'exécution (cible POM 17), PostgreSQL + Flyway, JWT, Spring Security.
- Socle existant : comptes/rôles, étudiants, enseignants, matières, classes et rattachement, séances/emploi du temps + ICS, notes + types + périodes + historique, absences, frais de scolarité, demandes de documents, annonces globales, notifications étudiantes, portails étudiant/enseignant, administration, établissement.
- 16 tests unitaires OK ; smoke tests réels OK ; limites détaillées dans `RESUME_API_ET_UI.md`.

### 2.2 Frontend (`e_campus_ui`)

- Prototype Flutter Material 3, `provider`, 12 fichiers Dart, `flutter analyze` propre.
- Interface mobile + desktop, 5 sections (Accueil, Cours, Agenda, Communauté, Profil), login simulé.
- **100 % mocké** : pas de client HTTP, pas de stockage sécurisé, pas de routing déclaratif, état unique `AppState` mêlant données et navigation. Deux tests widget de base passent (écran de connexion, puis accueil étudiant simulé) ; la couverture réelle reste à construire.

### 2.3 GitHub

- `Ambrefirst/e-campus-api` : dépôt public. Travail propre poussé sur la branche `chore/assainir-api-et-docs` (3 commits) et PR [#2](https://github.com/Ambrefirst/e-campus-api/pull/2) ouverte ; `main` et `copilot/etat-appli` intactes. CI verte (run `50328357280`).
- `Ambrefirst/e-campus-ui` : dépôt public créé et poussé sur `main` (commits `454ba8d` → `bd93004`) ; CI verte sur Flutter 3.41.1 (run `50329332790`). Dossier local `e_campus_ui` conservé pour ne pas casser l'IDE local.
- Gouvernance : `CONTRIBUTING.md`, modèles de PR, workflows CI, `CHANGELOG.md` dans chaque dépôt.

---

## 3. Architecture cible

### 3.1 Backend

- Rester sur un **monolithe modulaire** Spring Boot (pas de microservices).
- Packages par domaine ou par couche actuelle (`controller`, `service`, `repository`, `entity`, `dto`) ; à terme découper les services trop larges (`ServiceScolaire`, `GestionScolaireService`) par domaine.
- **Contrat API** : chemins et JSON en anglais ; alias français conservés en entrée uniquement pour compatibilité ; erreurs normalisées (RFC 7807 ou format `{code, message, fields[], traceId}`) ; dates ISO-8601 avec fuseau ou UTC explicite ; pagination `page/size/sort` ou curseur pour le fil social.
- **Stockage médias** : abstraction `StorageService` (disque local en dev, S3/MinIO en prod), validation MIME/taille, noms aléatoires, URLs signées ou endpoint de téléchargement contrôlé.
- **Migrations** : Flyway `V4+` uniquement pour les nouveaux changements, jamais de modification de `V1`–`V3` après déploiement.
- **Temps réel** : commencer par REST + rafraîchissement optimiste/polling raisonnable ; SSE ou WebSocket (`typing`, présence, nouveaux messages) en option Lot 2/4 après validation.
- **Recherche** : requêtes SQL indexées par type pour le MVP ; pas de moteur externe avant besoin réel.

### 3.2 Flutter

- **Feature-first** :
  ```text
  lib/
    app/            # bootstrap, router, thème, permissions
    core/           # http client, stockage sécurisé, erreurs, formats, widgets partagés
    features/
      auth/
      home/
      courses/
      calendar/
      grades/
      community/
      messaging/
      notifications/
      profile/
      teacher/
      admin/
    shared/         # design system, composants
  ```
- **État** : `ChangeNotifier`/`Riverpod` (choisir une seule approche ; `Provider` actuel suffit pour commencer) + repositories par domaine ; `AppState` fourre-tout éclaté en états de feature.
- **Réseau** : `dio` ou `http` + intercepteur JWT, rafraîchissement de session, mapping JSON typé (`json_serializable` ou modèles manuels), gestion centralisée des erreurs et annulation de requêtes.
- **Session** : tokens dans `flutter_secure_storage` (mobile) / stockage mémoire + refresh pour desktop/web ; jamais de mot de passe conservé.
- **Navigation** : `go_router` avec routes par rôle et redirections ; deep links notifications ; conservation de l'état des onglets.
- **Responsive** : `NavigationBar` en mobile, `NavigationRail` en desktop/tablette ; grilles adaptatives ; largeur de lecture maîtrisée.
- **Configuration** : `--dart-define` (`API_BASE_URL`, `ENABLE_DEMO_PREVIEW=false` par défaut) ; le mode démo n'est actif qu'en debug.
- **Qualité** : `flutter analyze`, tests unitaires/widgets, tests d'intégration sur les parcours critiques, golden tests sur le design system.

### 3.3 Matrice des rôles et permissions

| Capacité | Visiteur | Étudiant | Enseignant | Administrateur |
|---|---|---|---|---|
| Voir annonces publiques / infos établissement | ✅ | ✅ | ✅ | ✅ |
| Se connecter / rafraîchir / se déconnecter | ✅ | ✅ | ✅ | ✅ |
| Voir son profil, modifier bio/infos/liens | — | ✅ (soi) | ✅ (soi) | ✅ (soi) |
| Demander un changement de photo | — | ✅ (soi) | ✅ (soi) | ✅ (soi) |
| Valider / refuser une photo | — | — | — | ✅ |
| Voir ses cours, leçons, ressources | — | ✅ (inscrits) | ✅ (affectés) | ✅ (supervision) |
| Publier leçon/ressource | — | — | ✅ (ses cours) | ✅ |
| Voir travaux et calendrier personnel | — | ✅ | ✅ (ses classes) | ✅ |
| Créer travail / échéance / annonce de cours | — | — | ✅ (ses classes/matières) | ✅ |
| Voir et saisir les notes | — | ✅ (les siennes, lecture) | ✅ (ses matières) | ✅ |
| Voir l'historique des notes | — | — | ✅ (ses matières) | ✅ |
| Déclarer / justifier une absence | — | ✅ (déclarer) | consulter ses classes | ✅ (traiter) |
| Demandes de documents | — | ✅ (créer/annuler) | — | ✅ (traiter) |
| Frais de scolarité | — | ✅ (consulter) | — | ✅ (gérer) |
| Fil communautaire (lire/publier/réagir/commenter) | — | ✅ (campus/classes) | ✅ | ✅ |
| Signaler un contenu | — | ✅ | ✅ | ✅ |
| Modérer posts/messages signalés | — | — | — | ✅ |
| Messagerie directe / groupe de classe | — | ✅ (autorisés) | ✅ (ses classes) | ❌ par défaut (sauf procédure signalement encadrée) |
| Recherche globale | — | ✅ (périmètre autorisé) | ✅ | ✅ |
| CRUD comptes, classes, matières, emploi du temps | — | — | — | ✅ |
| Statistiques d'administration | — | — | — | ✅ |

Règles complémentaires :
- Un étudiant ne peut jamais lire les notes, absences, frais ou messages d'un autre étudiant.
- Un enseignant ne voit que les classes/matières qui lui sont affectées ; il ne peut pas modifier une note hors de ses matières.
- L'admin ne consulte pas les messages privés en dehors d'un signalement ou d'une obligation légale, avec journal d'audit.
- Les uploads sont limités (ex. photo 5 Mo JPG/PNG/WEBP ; ressources 25 Mo PDF/DOC/ZIP/IMAGE/LIEN) et vérifiés côté serveur.

---

## 4. Lots de travail priorisés

### Lot 0 — Assainissement, documentation, GitHub et CI (Fait — 18/12/2026)

| ID | Tâche | Statut | Taille | Critère d'acceptation |
|---|---|---|---|---|
| GIT-01 | Nettoyer l'index Git de l'API, supprimer les artefacts Postman générés, ignorer `.env`, logs et dossiers Postman locaux | Fait | S | `git status` propre après commit ; seuls les exports Postman canoniques restent |
| GIT-02 | Créer le dépôt `e-campus-ui`, initialiser Git proprement, README réel, `.gitignore` vérifié | Fait | S | Dépôt public poussé sur `main`, CI verte, aucun `build/`, `.dart_tool/`, `.idea/` ni log versionné |
| DOC-01 | Rédiger `RESUME_API_ET_UI.md`, `docs/PLAN_ACTION.md`, `README`, `CONTRIBUTING`, `CHANGELOG` | Fait | M | Documents relus, liens valides, statuts explicites |
| DOC-02 | Créer `docs/AUDIT_UI.md`, `docs/DESIGN_SYSTEM.md`, `docs/API_MAPPING.md` côté UI | Fait | M | Chaque écran Flutter a un constat, une priorité et une action |
| CI-01 | Workflow GitHub Actions API (`mvn test`, Java 21) | Fait | S | Workflow présent et vert sur la PR #2 (run `50328357280`) |
| CI-02 | Workflow GitHub Actions UI (`flutter analyze`, `flutter test`) | Fait | S | Workflow épinglé sur Flutter 3.41.1 (Dart 3.11), vert sur `main` (run `50329332790`) |
| QA-01 | Réparer le test widget Flutter de départ | Fait | S | 2 tests widget passent : écran de connexion déconnecté, puis accueil étudiant après connexion simulée |
| GIT-03 | Ouvrir une PR propre pour l'API, sans écraser `main` ni `copilot/etat-appli` | Fait | S | PR #2 ouverte avec résumé, tests et checklist ; `main` et `copilot/etat-appli` intactes |
| ENV-01 | `.env.example`, `docker-compose.yml` (PostgreSQL + API), script de seed de démo séparé | À faire | M | Un nouveau développeur démarre l'API en < 10 min |
| API-001 | Publier un contrat OpenAPI/Swagger ou un document d'endpoints synchronisé | À faire | M | Contrat accessible et à jour |
| QA-02 | Ajouter tests d'intégration API (PostgreSQL réel ou Testcontainers) | À faire | L | Auth + parcours étudiant/enseignant/admin couverts |

### Lot 1 — Socle académique fiable (P0)

Objectif : un étudiant, un enseignant et un admin peuvent utiliser l'app avec de **vraies données**, sans fonctionnalité factice.

#### 1A. API

| ID | Tâche | Statut | Taille | Détail / acceptation |
|---|---|---|---|---|
| API-101 | Auth complète | Partiel | M | `POST /api/auth/token` accepte `username` **et** `email` ; `POST /api/auth/refresh` ; `POST /api/auth/logout` (révocation/rotation) ; `PUT /api/auth/password` ; `GET /api/auth/me` enrichi (`id`, `username`, `email`, `firstName`, `lastName`, `role`, `studentId`/`teacherId`, `classId`, `className`, `avatarUrl`, `permissions[]`). |
| API-102 | Contrat d'erreur + dates | À faire | M | Erreurs normalisées avec `code`, `message`, `fields[]`, `traceId` ; dates avec offset ou UTC (`Instant`/`OffsetDateTime`), règle documentée ; tests de contrat JSON mis à jour. |
| API-103 | Profil éditable et photo | À faire | L | Champs `bio`, `extraInfo[]` (nom + valeur), `links[]` (nom + URL validée), `visibility` ; `PATCH /api/student-portal/profile` et `/teacher-portal/profile` ; upload photo (`multipart`) taille/type contrôlés ; statuts `PENDING/APPROVED/REJECTED` + motif ; endpoints admin liste/validation/rejet ; la photo active ne change qu'après `APPROVED` ; endpoint public/authentifié de consultation de profil sans données privées. |
| API-104 | Cours, leçons, ressources | À faire | XL | Tables `cours`/`classe_matiere` (ou affectation cours ↔ classe ↔ enseignant), `lecon` (titre, résumé, période, date, ordre, publié), `ressource` (type `PDF/DOC/ZIP/IMAGE/LINK`, URL/fichier, taille, auteur, date) ; `GET /api/student-portal/courses`, `GET /api/student-portal/courses/{id}`, équivalents enseignant ; CRUD enseignant sur ses cours ; upload/téléchargement sécurisé ; compteur « nouveautés » réel. |
| API-105 | Travaux et calendrier | À faire | L | Table `travail` (type `HOMEWORK/PRACTICAL/PROJECT/SUPERVISED_EXAM/OTHER`, titre, consignes, `dueAt`, `publishedAt`, `classId`, `subjectId`, `createdBy`, pièces jointes) ; CRUD enseignant ; endpoints étudiant ; `GET /api/student-portal/calendar?from=&to=` et enseignant fusionnant séances, travaux, examens et `evenement_campus` ; CRUD admin événements campus ; export ICS enrichi. |
| API-106 | Notes par période/matière | Partiel | M | `GET /api/student-portal/grades?term=&subjectId=` ; moyenne générale, moyenne par matière, moyenne de période, `gradeCount`, dernière note ; conserver privé ; endpoint enseignant de saisie/correction avec audit. |
| API-107 | Annonces, notifications, dashboards | Partiel | L | Annonces : `scope` (`CAMPUS/CLASS/COURSE`), `classId`, `subjectId`, `author`, `category`, `pinned`, `expiresAt`, publication enseignant sur ses classes/matières ; notifications : types (`GRADE_PUBLISHED`, `ASSIGNMENT_PUBLISHED`, `DEADLINE_REMINDER`, `RESOURCE_ADDED`, `ANNOUNCEMENT`, `MESSAGE`, `REACTION`, `MENTION`…), `target`, `readAt`, pagination, `unreadOnly`, `PUT /api/notifications/read-all`, prise en charge des enseignants ; `GET /api/student-portal/dashboard` et `/teacher-portal/dashboard` avec compteurs réels ; metadata établissement (`timezone`, `locale`, `currency`, `academicYear`, `currentTerm`, `logoUrl`). |
| API-108 | Seed de démonstration | À faire | S | Profil Spring `dev` uniquement : jeu de données réaliste (étudiants, enseignants, classes, cours, ressources, posts) pour tester l'UI sans polluer la prod. |

#### 1B. Flutter

| ID | Tâche | Statut | Taille | Détail / acceptation |
|---|---|---|---|---|
| UI-101 | Socle technique Flutter | À faire | L | Client HTTP + `API_BASE_URL`, interception JWT/refresh, stockage sécurisé, modèles typés, repositories, `go_router`, gestion d'erreurs, `AppState` éclaté, thème centralisé. |
| UI-102 | Auth réelle | À faire | M | Login email/mot de passe, états chargement/erreur, mot de passe oublié (selon backend), persistance de session, déconnexion, garde de routes, suppression de la détection de rôle par email et de la bascule locale en prod. |
| UI-103 | Accueil réel | À faire | M | Salutation issue de `/auth/me`, raccourcis cours réels, prochaines échéances depuis le calendrier, notifications non lues, fil « nouveautés » avec liens vers la source, états vide/erreur/chargement, pull-to-refresh réel. |
| UI-104 | Cours et détail branchés | À faire | L | Liste des cours de l'étudiant, onglets Aperçu / Supports / Travail à faire / Notes / Discussion ; téléchargement réel ou ouverture externe ; pour l'enseignant : ajout de séance/support avec vrai fichier ou lien, sans faux « ajouté ». |
| UI-105 | Calendrier branché | À faire | L | Plage de dates réelle, vues semaine/agenda effectives, filtres Tout/Cours/À rendre/Évaluations/Campus, distinction travail hors classe / examen surveillé, détail événement, création enseignant avec formulaire complet (date, heure, type, classe), suppression des dates codées en dur. |
| UI-106 | Notes et profil | À faire | M | Notes privées par matière/période avec moyennes ; profil réel (bio/infos/liens), édition avec validation et annulation, photo avec aperçu + consentement + statut `PENDING/APPROVED/REJECTED`, liens cliquables, aucune action factice. |
| UI-107 | Notifications et annonces | À faire | M | Centre de notifications typées, compteur = non-lues, marquer comme lu / tout lire, navigation vers la cible ; annonces officielles séparées et filtrées par scope. |

### Lot 2 — Communauté et messagerie (P1) — le cœur « réseau social »

Objectif : un fil vivant, fluide et modéré, sans casser la priorité scolaire.

#### 2A. API

| ID | Tâche | Statut | Taille | Détail / acceptation |
|---|---|---|---|---|
| API-201 | Modèle social | À faire | XL | Tables `post` (auteur, contenu, scope `CAMPUS/CLASS/GROUP`, `classId`, `subjectId`, `visibility`, `status`, dates), `post_media` (type image/vidéo, URL, largeur/hauteur, ordre), `comment` (parent pour réponses), `reaction` (type `LIKE/HELPFUL`, contrainte unique user+post), `saved_post`, `report` (cible, motif, statut, modérateur). Endpoints paginés par curseur (`/api/community/posts?scope=&cursor=&limit=`), création/mise à jour/suppression, commentaires, réactions optimistes idempotentes, sauvegarde, signalement. Contrôle de visibilité : un post de classe n'est visible que des membres autorisés. |
| API-202 | Médias sociaux | À faire | M | Upload images compressées/vidéos courtes (limites MIME/taille), stockage local/S3, endpoint de service, suppression orpheline, modération a posteriori. |
| API-203 | Messagerie | À faire | XL | Tables `conversation` (type `DIRECT/CLASS`, `classId`), `conversation_member` (rôle, `lastReadAt`), `message` (contenu, médias éventuels, réponse, édité/supprimé), `contact_request` (type `FRIEND/MESSAGE`, statut `PENDING/ACCEPTED/IGNORED/REJECTED`). Endpoints : liste conversations avec dernier message + non-lus, messages paginés, envoi, marquer lu, demandes (créer/accepter/ignorer/refuser/signaler), création de conversation directe après acceptation ; règles : étudiant ↔ étudiant selon paramètres, enseignant ↔ classes autorisées, pas d'accès admin aux messages privés. |
| API-204 | Modération | À faire | M | File de signalements admin, masquage/suppression/avertissement, journal d'audit, notifications de décision ; règles de blocage simple (option). |
| API-205 | Notifications sociales | À faire | S | Événements : nouveau commentaire, réaction sur son post (agrégée), mention, nouveau message (agrégé), demande de contact, décision de modération. |
| API-206 | Temps réel | À valider | L | SSE ou WebSocket pour nouveaux messages, indicateur « en train d'écrire », présence. À ne lancer qu'après stabilisation REST ; prévoir fallback polling. |

#### 2B. Flutter — expérience communauté

| ID | Tâche | Statut | Taille | Détail / acceptation |
|---|---|---|---|---|
| UI-201 | Architecture du fil | À faire | L | Remplacer `SingleChildScrollView` + `ListView(shrinkWrap)` par `CustomScrollView` + `SliverList` paresseuse ; pagination/infinite scroll avec sentinelle ; états chargement (skeletons), vide, erreur, fin de liste ; pull-to-refresh réel ; conservation du scroll par onglet. |
| UI-202 | Carte post et interactions | À faire | L | Carte avec auteur (avatar réel ou initiales), scope, heure relative localisée, contenu, médias, réactions, commentaires, sauvegarde, menu (masquer avec annulation, signaler avec motif) ; **like optimiste** avec rollback en cas d'erreur ; double-tap : ne jamais retirer le like, animation cœur en burst + fondu + léger scale + retour haptique ; compteur animé ; bouton réaction accessible. |
| UI-203 | Composer et médias | À faire | L | Texte + sélection audience ; ajout photo/vidéo avec prévisualisation, compression, barre de progression et annulation ; publication optimiste ou confirmation claire ; limite de caractères visible ; accessibilité clavier. |
| UI-204 | Commentaires et détail post | À faire | L | Bottom sheet / page détail avec fil de commentaires et réponses imbriquées, saisie collée au clavier, envoi optimiste, likes de commentaires, mentions (selon backend) ; transition partagée fluide depuis la carte. |
| UI-205 | Filtres et navigation | À faire | S | Segments animés (pilule glissante) Pour toi / Mes classes / Campus ; en-tête repliable avec transition douce (pas de saut de 56 px) ; re-tap sur l'onglet actif remonte en haut avec animation. |
| UI-206 | Messages | À faire | L | Liste des conversations avec vrai compteur non-lus, dernier message, heure ; thread avec bulles animées en apparition, accusés de lecture, séparateurs de date, scroll intelligent, clavier géré, envoi optimiste ; onglet Demandes avec Accepter/Ignorer/Refuser/Signaler ; badge non-lus global réel ; indicateur « en train d'écrire » seulement si API-206 validé. |
| UI-207 | Profil public et enregistrés | À faire | M | Consultation du profil d'un pair sans bouton Modifier, statut de photo, liens cliquables, publications publiques ; écran « Enregistrés » réel ; paramètres de confidentialité et de notifications branchés ou retirés. |
| UI-208 | Modération côté UI | À faire | S | Signaler avec motif, confirmation, état « déjà signalé » ; retour visuel propre ; aucun simple SnackBar factice. |

#### 2C. Spécifications d'animation (à appliquer dans `DESIGN_SYSTEM.md`)

- Durées : micro-interactions 120–180 ms ; transitions de composant 200–280 ms ; transitions d'écran 280–350 ms ; jamais > 450 ms sur action fréquente.
- Courbes : `easeOutCubic` pour apparitions, `Curves.easeInOutCubicEmphasized` pour transitions partagées, ressorts discrets (`SpringSimulation`/`Curves.easeOutBack` très léger) pour réactions/badges.
- Double-tap cœur : burst 500–650 ms (scale 0.4 → 1.15 → 1.0 puis fondu), overlay centré sur l'image, haptique `lightImpact`, sans masquer le contenu.
- Feed : apparition en fondu + léger translate (8–12 px), stagger max 4 éléments, pas d'animation sur chaque scroll ; chargement en `shimmer` désactivé si réduire-animations ; images en `fadeIn` 200 ms.
- Commentaires : bottom sheet `showModalBottomSheet` avec `isScrollControlled`, poignée, animation d'ouverture 280 ms, `AnimatedSize`/`AnimatedSwitcher` pour les réponses.
- Messages : bulles en fondu + scale 0.96 → 1 (160 ms), indicateur de saisie à 3 points animés, badge non-lus avec petit rebond ; scroll auto uniquement si l'utilisateur est déjà en bas.
- Transitions d'onglets : `AnimatedSwitcher` avec `FadeThrough`/`SharedAxis` (280 ms), pilule de filtre glissante (`AnimatedAlign`/`AnimatedContainer`, 220 ms).
- Performance : limiter `BackdropFilter` aux barres flottantes, dialogues et en-têtes fixes ; cartes du feed en surfaces translucides sans blur (ou blur uniquement si device/profile le permet) ; `RepaintBoundary` autour des images ; respecter `MediaQuery.disableAnimations`.

### Lot 3 — Espaces Enseignant et Administration (P1/P2)

| ID | Tâche | Statut | Taille | Détail / acceptation |
|---|---|---|---|---|
| API-301 | Portail enseignant complet | Partiel | L | Classes et étudiants de ses classes, cours/leçons/ressources, travaux, saisie de notes + historique, annonces de cours, absences, messagerie de classe ; toutes les routes filtrées par affectation. |
| API-302 | Administration complète | Partiel | XL | Dashboard chiffré, comptes, étudiants/enseignants/classes/matières, affectations, emploi du temps, annonces, demandes de documents, absences, frais, **file de validation des photos**, **modération communauté**, journal d'audit. |
| UI-301 | Shell multi-rôles piloté par le serveur | À faire | L | Après `/auth/me`, routeur et navigation adaptés au rôle et aux permissions ; fin de la bascule Étudiante/Enseignante locale en build de production (éventuel mode aperçu debug explicitement signalé). |
| UI-302 | Écrans enseignant | À faire | L | Tableau de bord enseignant, mes classes, contenu de cours (ajout leçon/support avec vrai upload), travaux (création avec date/type/classe), notes (saisie/correction + historique), annonces, messagerie de classe. |
| UI-303 | Écrans administration | À faire | XL | Tableaux responsive (desktop prioritaire, cartes en mobile), filtres/recherche/pagination, formulaires CRUD, demandes de documents, validation photos, modération, statistiques lisibles ; garde de routes admin. |

### Lot 4 — Expérience, finitions et livraison (P2)

| ID | Tâche | Statut | Taille | Détail / acceptation |
|---|---|---|---|---|
| UI-401 | Design system final | À faire | M | Tokens couleurs/typo/espacement/rayons/ombres, polices embarquées (ex. Fraunces/Newsreader pour titres + Inter/Manrope pour texte, à valider), composants réutilisables (boutons, cartes, badges, champs, chips, dialogues), mode sombre complet tokenisé. |
| UI-402 | Accessibilité | À faire | M | Contraste AA, tailles minimum 12–13 px pour le corps, zones tactiles ≥ 44×44, `Semantics`/tooltips, support du texte agrandi, focus clavier desktop, réduction des animations. |
| UI-403 | Recherche et centre de notifications | À faire | M | Recherche globale serveur (cours, devoirs, posts, personnes selon permissions) avec debounce + historique ; en desktop, palette `Ctrl/Cmd+K` ; centre de notifications complet. |
| UI-404 | Performance et robustesse | À faire | M | Profilage scroll feed/messagerie, limitation blur, cache images, gestion hors-ligne/cache lecture seule, retry, timeouts, messages d'erreur actionnables. |
| API-401 | Recherche, préférences, OpenAPI | À faire | M | Endpoint `/api/search`, préférences de notifications par type/canal, documentation OpenAPI. |
| OPS-01 | Conteneurisation et CI/CD | À faire | M | `docker-compose` PostgreSQL + API + volume uploads, build image, workflow build APK/web, artefacts de release. |
| QA-401 | Tests et démo livrable | À faire | L | Tests unitaires/widgets/golden côté Flutter, tests d'intégration API, jeu de démo, captures d'écran, README de lancement, tag de version. |

---

## 5. Propositions « fun, fluide et authentique » (à valider)

Ces idées ne sont **pas des exigences** tant qu'elles ne sont pas cochées/validées. Elles sont classées par rapport valeur/effort.

### 5.1 Fluidité et micro-interactions (fort impact, effort raisonnable)

- **Optimistic UI** sur like, sauvegarde, envoi de message, commentaire : l'action répond immédiatement, rollback + toast discret si le serveur échoue.
- **Cœur double-tap** en burst + haptique + compteur animé (et non un simple fondu blanc).
- **Pilules de filtres animées** et transitions `FadeThrough` entre Fil / Messages ; en-tête repliable animé.
- **Skeletons shimmer** sur les listes au premier chargement, remplacés par les vraies données (jamais de faux contenus définitifs).
- **Bottom sheet commentaires** glissant, collée au clavier, avec réponse imbriquée.
- **Scroll-to-top animé** au re-tap de l'onglet actif ; conservation du scroll par onglet.
- **Barre de progression d'upload** réelle et annulable pour photos/ressources.
- **Haptique légère** sur réactions, envoi, changement d'onglet (mobile).
- **Transitions partagées** carte post → détail, avatar → profil (`Hero`/`SharedAxis`).
- **Pull-to-refresh** personnalisé et discret (animation courte, pas de spinner interminable).

### 5.2 Authenticité et confiance

- **Zéro faux contenu en production** : données réelles ou états vides soignés (« Aucune publication pour l'instant — lance la première »).
- **Source visible** : chaque carte d'accueil indique « Annonce de cours · Informatique », « Échéance · Calendrier », etc., avec navigation vers la source.
- **Heures relatives localisées** (« il y a 12 min », « hier ») calculées depuis l'API, pas codées en dur.
- **Statuts réels** : photo « en attente de validation » tant que l'admin n'a pas validé ; demandes de documents avec statut ; notes avec période et historique.
- **Profils crédibles** : vraie photo modérée ou avatar initiales cohérent, nom, rôle/classe, bio et liens cliquables.
- **Mode démo isolé** : `ENABLE_DEMO_PREVIEW=true` uniquement en debug, bandeau « Aperçu démo » visible, jamais dans le build de livraison.
- **États d'erreur humains** : « Impossible de charger le fil. Réessayer » avec action, pas d'écran blanc ni de spinner infini.

### 5.3 Vie sociale du campus (à valider)

| Idée | Valeur | Effort | Garde-fous |
|---|---|---|---|
| Réactions multiples (`J'aime`, `Utile`, `Bravo`) avec compteurs agrégés | Nuance l'expression sans compétition | M | Pas de classement public ; compteurs seulement sur le post |
| Sondages dans les posts de classe (ex. « Quel créneau pour la révision ? ») | Très utile pour la vie de classe | M | Réservé aux groupes/classes ; résultats visibles après vote |
| Groupes d'entraide / tags (`Entraide`, `Vie du campus`, `Annonces étudiantes`, `Événements`) | Structure le fil sans le noyer | S | Modération admin ; séparation officiel/communautaire |
| Stories campus 24 h (événements, clubs, rappels) | Dynamique et jeune | L | Optionnel, désactivable, pas de pressions ni de streaks publics |
| Trouver un binôme / partenaire de révision | Forte valeur étudiante | M | Basé sur cours/classes et préférences, pas de note personnelle exposée |
| Événements campus avec « Je participe » et rappel calendrier | Relie social et agenda | M | Compteur de participation simple, pas de classement |
| Badges privés de progression (objectifs personnels, séries de révision) | Motivation sans honte publique | M | Strictement privé, jamais visible des autres |
| Palette `Ctrl/Cmd+K` desktop | Sensation produit soignée | S | Recherche serveur avec permissions |
| Thème sombre complet + accent saisonnier discret | Confort et identité | M | Tokens validés, contraste AA |
| Widget / raccourci « Prochain cours » | Utilité quotidienne | M | Mobile uniquement, données locales autorisées |

### 5.4 Ce qui n'est pas recommandé

- Fil infini sans repère ni pagination claire : préférer un flux fini avec « Vous êtes à jour ».
- Classement public des étudiants les plus likés/populaires.
- Notifications push pour chaque like : agréger et permettre le réglage fin.
- Stories ou effets visuels qui retardent l'accès aux cours et aux notes.
- Ajouter du temps réel WebSocket avant d'avoir stabilisé le REST et la modération.

---

## 6. Séquencement indicatif

| Étape | Contenu | Résultat attendu |
|---|---|---|
| **Sprint 0 (fait)** | Nettoyage Git, dépôts, docs, CI, test Flutter | Bases propres et traçables |
| **Sprint 1** | Lot 1A Auth + erreurs + profil/photo + notes filtrées | API consommable par Flutter sans alias bancal |
| **Sprint 2** | Lot 1A Cours/leçons/ressources + travaux/calendrier + annonces/notifs/dashboards | Toutes les données du parcours étudiant disponibles |
| **Sprint 3** | Lot 1B Socle Flutter + auth + accueil/cours/calendrier/notes/profil branchés | Première version réellement fonctionnelle côté étudiant |
| **Sprint 4** | Lot 2A API communauté/messagerie + modération + seed | Backend social prêt et testé |
| **Sprint 5** | Lot 2B UI communauté/messagerie + animations | Fil et messages fluides, états réels |
| **Sprint 6** | Lot 3 API/UI enseignant puis admin | Trois rôles opérationnels avec permissions |
| **Sprint 7** | Lot 4 design system, accessibilité, perf, recherche, dark mode | Expérience finalisée |
| **Sprint 8** | Ops, Docker, CI/CD, tests, captures, release | Livrable propre et démontrable |

Chaque fin de sprint : `mvn test` vert, `flutter analyze` + tests verts, doc/CHANGELOG mis à jour, PR relue.

---

## 7. Qualité, sécurité et livraison

### 7.1 Definition of Done (toute tâche)

- Code relu via PR, pas de secret ni donnée personnelle dans le dépôt.
- Tests ajoutés ou mis à jour ; CI verte.
- Contrat API et doc mis à jour (`RESUME_API_ET_UI.md`, `PLAN_ACTION.md`, `API_MAPPING.md`, `CHANGELOG.md` selon le cas).
- Aucune fonctionnalité factice ni compteur codé en dur.
- Accessibilité de base vérifiée (libellés, contraste, zone tactile).
- Captures d'écran ajoutées à la PR pour tout changement visuel.

### 7.2 Sécurité et vie privée

- Mots de passe BCrypt, JWT secret hors dépôt, TTL court + refresh révocable.
- Validation systématique côté serveur des IDs de propriété (jamais faire confiance au client).
- Upload : vérification MIME réelle, taille, extension, stockage hors web root, noms aléatoires, antivirus/scan optionnel en prod.
- Journal d'audit : modification de notes, validation photo, actions de modération, accès admin sensibles.
- Pas de données de santé ; limiter les données personnelles au nécessaire ; prévoir export/suppression de compte conforme aux règles de l'établissement.
- CORS restreint par environnement ; HTTPS obligatoire hors local.

### 7.3 Observabilité et exploitation

- Logs structurés avec identifiant de requête (`traceId`) et sans données sensibles.
- Health check (`/actuator/health` à ajouter), métriques de base, sauvegardes PostgreSQL, stockage médias sauvegardé.
- Variables d'environnement documentées ; `.env.example` sans secrets réels.

---

## 8. Gouvernance documentaire et GitHub

### 8.1 Cartographie des documents

| Document | Dépôt | Rôle |
|---|---|---|
| `README.md` / `README.fr.md` | API | Démarrage, contrat, liens |
| `RESUME_API_ET_UI.md` | API | État factuel vérifié et écarts maquette/API/UI |
| `docs/PLAN_ACTION.md` | API | Feuille de route canonique et décisions |
| `CONTRIBUTING.md` | API + UI | Workflow Git, commits, PR, tests |
| `CHANGELOG.md` | API + UI | Historique des versions |
| `docs/AUDIT_UI.md` | UI | Audit écran par écran du prototype Flutter |
| `docs/DESIGN_SYSTEM.md` | UI | Tokens, composants, animations, accessibilité |
| `docs/API_MAPPING.md` | UI | Écrans ↔ endpoints existants/à venir |

### 8.2 Workflow Git

- `main` = état stable ; jamais de force-push.
- Branches courtes : `feat/...`, `fix/...`, `docs/...`, `chore/...`.
- Commits conventionnels : `feat(api): ...`, `fix(ui): ...`, `docs: ...`, `chore(ci): ...`.
- Une PR par sujet, description avec résumé, tests, captures, cases de checklist.
- Référencer les IDs du plan (`API-103`, `UI-202`…) dans les commits/PR pour la traçabilité.
- Ne pas commiter `.env`, secrets, `target/`, `build/`, `.dart_tool/`, `.idea/`, logs ni exports Postman générés.

### 8.3 Suivi de l'avancement

- Mettre à jour le statut dans `docs/PLAN_ACTION.md` à chaque PR terminée.
- Ajouter une entrée dans `CHANGELOG.md` (section `Unreleased`).
- Optionnel : transformer les lots en milestones GitHub et les IDs en issues lors du démarrage du développement actif.

---

## 9. Risques et points de vigilance

| Risque | Impact | Mitigation |
|---|---|---|
| Scope social qui retarde le socle scolaire | App inutilisable pour les cours | Lot 1 avant Lot 2 ; le social se branche sur des données réelles |
| Performance Flutter (blur, listes non paresseuses) | Scroll saccadé sur mobile modeste | Supprimer blur sur cartes, slivers, profiling, images redimensionnées |
| Données privées exposées (notes, messages) | Perte de confiance / incident | Autorisations serveur testées, pas d'accès admin aux messages privés, audit |
| Uploads non maîtrisés | Sécurité/stockage | Limites, MIME, stockage isolé, quotas |
| Modération absente | Contenus toxiques | Signalement + file admin + règles dès le Lot 2 |
| Dérive documentaire | Docs fausses | Mise à jour dans la Definition of Done, IDs de tâches |
| Migration de schéma risquée | Perte de données | Flyway additif, tests sur base réelle, sauvegardes |

---

## 10. Prochaines actions concrètes (ordre conseillé)

1. Relire et fusionner la PR [#2](https://github.com/Ambrefirst/e-campus-api/pull/2) de l'API (CI verte) puis vérifier l'état de `main`.
2. Le dépôt `e-campus-ui` est initialisé et sa CI est verte ; démarrer `UI-101`/`UI-102` dès que `API-101`/`API-102` sont disponibles.
3. Lancer **API-101 + API-102** (auth email/refresh, `/auth/me` enrichi, erreurs normalisées, fuseau).
4. En parallèle, préparer `docs/API_MAPPING.md` et le squelette Flutter (`UI-101`) pour brancher l'auth dès que API-101 est prêt.
5. Enchaîner API-103/104/105/106/107 puis UI-103 à UI-107.
6. Démarrer le Lot 2 uniquement quand le parcours étudiant de base est réellement utilisable de bout en bout.
7. Planifier un arbitrage produit sur la section 5 (idées à valider) avant le Lot 2 pour figer le périmètre du fil social.
