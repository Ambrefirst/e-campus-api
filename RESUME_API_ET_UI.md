# Résumé — État de l'API e-Campus, maquette de référence et UI Flutter

Date de vérification : 18 décembre 2026
Périmètre : dépôt `e-campus-api` (branche de travail `chore/assainir-api-et-docs`) et prototype Flutter externe `e_campus_ui`.

> Ce document est un état des lieux factuel. La feuille de route complète et priorisée se trouve dans [`docs/PLAN_ACTION.md`](docs/PLAN_ACTION.md).

---

## 1. Est-ce que l'API fonctionne aujourd'hui ?

**Oui pour le socle actuel**, vérifié le 18/12/2026 :

- `mvn clean test` : **BUILD SUCCESS, 16 tests sur 16 OK** (10 classes de tests).
- Démarrage sur le port `8081` OK ; Flyway valide les migrations `V1` à `V3`.
- Smoke test réel effectué avec PostgreSQL local :
  - `401` sur route protégée sans authentification ;
  - connexion HTTP Basic + JWT admin OK ;
  - CRUD `subjects`, `classes`, `students`, `teachers`, `accounts`, `grades` OK ;
  - affectation d'un étudiant à une classe (`PATCH /api/students/{id}` avec `classId`, `PUT /api/classes/students/{id}`) OK ;
  - historique de note (`GET /api/grades/{id}/history`, `PATCH` d'une note) OK ;
  - portail étudiant : `profile`, `timetable`, `notifications`, `absences`, `tuition-fees` → `200` ;
  - un compte étudiant sur une route d'administration → `403` ;
  - annonces publiques et informations établissement → `200`.

### Limites restantes côté API

- `POST /api/auth/token` accepte `username` (ou l'alias `identifiant`), **pas `email`** : testé, renvoie `400` (`Validation failed for field 'username'`). Or l'écran de connexion Flutter utilise un email.
- Pas de **refresh token**, pas de `logout`, pas de changement de mot de passe.
- `GET /api/auth/me` renvoie seulement identifiant + rôle : pas de prénom/nom, `studentId`/`teacherId`, classe, avatar.
- Format d'erreur encore simple (`message`/`path`/`timestamp`), sans `code` ni `fields[]` stables pour Flutter.
- Les `LocalDateTime` n'ont pas d'offset de fuseau ; le contrat doit être fixé (UTC ou offset).
- Les notifications sont rattachées uniquement aux étudiants, pas aux comptes enseignants.
- Les annonces sont globales : pas de `scope`, auteur, classe, matière, épingle, expiration, ni publication par un enseignant.
- La moyenne étudiante ne filtre pas encore par période ou matière.
- Les rôles exposés sont `STUDENT`, `TEACHER`, `ADMINISTRATOR` ; les anciennes routes/alias français restent acceptés en entrée mais les réponses sont en anglais.
- Le dépôt Git était dans un état d'index inhabituel (déplacements et fichiers fantômes indexés) : **nettoyé dans le cadre du lot 0** sur la branche `chore/assainir-api-et-docs`.

---

## 2. Lecture de la maquette de référence (`social-navigation-preview.html`)

La maquette s'appelle « Prototype de navigation · 03 ». Elle simule deux rôles (Étudiante, Enseignante), en mobile et en ordinateur, avec :

- **Navigation principale** : Accueil, Cours, Calendrier, Communauté, Profil + Messages.
- **Accueil** : raccourcis de cours, fil mêlant support de cours, travail à faire, post communautaire et note privée, prochaines échéances, raccourci messages.
- **Cours** : matières avec enseignant et groupe ; détail avec onglets **Aperçu, Supports, Travail à faire, Notes, Discussion** ; séances par période avec ressources ; actions enseignant « Ajouter une séance / un support ».
- **Calendrier** : vues semaine/agenda, filtres **Tout, Cours, À rendre, Évaluations, Campus**, rappels, distinction explicite entre travail hors classe (TP, exercices, projets) et devoir surveillé.
- **Communauté** : fil étudiant distinct des annonces officielles, filtres Pour toi / Mes classes / Campus, publication texte + photo/vidéo, visibilité campus/classe, réponses, « Utile », signalement.
- **Messages** : conversations directes et de classe, onglet demandes (ami / message), accepter, ignorer, refuser, signaler, fil de discussion.
- **Profil** : carte d'identité + avatar carré, bouton Modifier réservé au propriétaire, bio, informations nommées libres, liens nom + URL, statut de visibilité.
- **Photo** : sélection JPG/PNG/WEBP ≤ 5 Mo, aperçu, règles de conformité, consentement, envoi d'une demande qui **ne remplace la photo qu'après validation**.
- **Confidentialité** : notes et échanges limités aux destinataires, pas de classement public de popularité.

### Corrections par rapport aux annotations de la maquette

La maquette contient des annotations devenues fausses pour ce dépôt :

| Affirmation de la maquette | Réalité vérifiée dans `e-campus-api` |
|---|---|
| « API actuelle : étudiants, matières, enseignants et notes » | Il y a aussi classes, comptes/rôles/JWT, emploi du temps, absences, frais, demandes de documents, annonces, notifications, portails étudiant/enseignant, administration, établissement. |
| « Aucune authentification ni autorisation » | Faux : Spring Security, JWT Bearer, HTTP Basic, rôles `STUDENT`/`TEACHER`/`ADMINISTRATOR`, restrictions par route et par ressource. |
| « Les inscriptions des étudiants à une classe restent à ajouter » | Fait : `classe_id` sur `etudiant`, `PUT /api/classes/students/{id}` et `PATCH /api/students/{id}`. |
| « Le schéma v2 ajoute classes, séances et supports, travaux, profils, posts, contacts, conversations, événements, recherche, rappels, médias » | Seule une partie existe (classes, séances). Les migrations Flyway présentes sont `V1` à `V3` ; supports, travaux, profils enrichis, posts, contacts, conversations, événements, recherche, rappels et médias **ne sont pas implémentés**. |
| « Ces données existent dans l'API de laboratoire » (travail à faire) | Aucune API de laboratoire dans ce dépôt : les écrans correspondants du prototype Flutter sont statiques. |

### Écart réel maquette ↔ API actuelle

| Élément de la maquette | API actuelle | À ajouter (voir plan) |
|---|---|---|
| Connexion email + session | JWT sur `username` uniquement, pas de refresh/logout | Alias email, refresh/logout, mot de passe, `/auth/me` enrichi |
| Classes, matières, enseignants, rattachement étudiant | Existant | Relation pédagogique explicite cours ↔ classe ↔ enseignant |
| Emploi du temps hebdomadaire | Existant (`/api/timetable`, portails, ICS) | Séances datées avec contenu de leçon et ressources |
| Supports / leçons PDF, DOC, ZIP, liens | **Absent** | Tables leçons/ressources, stockage fichiers, endpoints téléversement/téléchargement |
| Travail à faire hors classe (TP, exercices, projets) | **Absent** | Table devoirs/travaux, consignes, échéance, publication, suivi |
| Évaluations surveillées | Seulement un type de note `EXAM` | Modèle de calendrier distinguant travail hors classe et examen surveillé |
| Calendrier fusionné + événements campus | Seulement emploi du temps hebdo + export ICS | Endpoint calendrier par plage de dates, événements campus, rappels |
| Notes privées + historique | Existant (notes, période, type, historique) | Filtres période/matière, moyennes, dernière note, saisie enseignant |
| Profil (bio, infos libres, liens) | Profil de base via portail | Champs éditables + validation + visibilité |
| Photo de profil avec validation admin | **Absent** | Upload, statuts `PENDING/APPROVED/REJECTED`, file de validation admin |
| Fil communautaire (posts, réponses, Utile, sauvegarde, signalement) | **Absent** | Tables posts/médias/réactions/commentaires/sauvegardes/signalements + modération |
| Messages directs et de classe, demandes | **Absent** | Conversations, membres, messages, non-lus, demandes de contact/message |
| Annonces officielles ciblées | Annonces globales publiées | `scope`, `classId`/`subjectId`, auteur, catégorie, épingle, expiration |
| Notifications typées + compteurs | Notifications étudiant simples | Types, cible de navigation, `read-all`, notifications enseignants, compteurs dashboard |
| Institution (fuseau, devise, année, semestre, logo) | Infos de base | Métadonnées supplémentaires |
| Administration | CRUD socle + absences/frais/demandes documents | Validation photos, modération communauté, statistiques, audit |

---

## 3. État du prototype Flutter externe

Dépôt GitHub : [`Ambrefirst/e-campus-ui`](https://github.com/Ambrefirst/e-campus-ui) (dossier local conservé : `C:\Users\AMBER\SDDI4Cours\Dev.NativeAndroid_proj\e_campus_ui`).

- 12 fichiers Dart : `main.dart`, `models.dart`, `state.dart`, `theme.dart` et 8 écrans (`login`, `main_shell`, `home`, `courses`, `course_detail`, `calendar`, `community`, `profile`).
- `flutter analyze` : **aucun problème relevé** (Flutter 3.41.1, Dart 3.11.0) ; `flutter test` : **2 tests widget OK** (écran de connexion, puis accueil simulé) ; CI GitHub Actions verte.
- **Tout est encore mocké** : aucune dépendance HTTP, authentification simulée par sous-chaîne dans l'email, données statiques dans `AppState`, rafraîchissement et uploads simulés.
- Points forts à conserver : identité visuelle cohérente (papier chaud, bordeaux, or, verre), coque mobile/desktop, navigation sociale, onglets de cours, calendrier filtrable, édition du profil, double-tap cœur, panneau de recherche et notifications.
- Problèmes concrets relevés (détail et priorités dans `e-campus-ui/docs/AUDIT_UI.md`) :
  - compteurs et badges codés en dur (`3`, `2`, nombre total de notifications au lieu des non-lues) ;
  - actions factices (photo « envoyée » immédiatement, téléchargements, signalements, ajout de support sans fichier, recherche locale) ;
  - onglets Notes / Travail à faire / Discussion du cours vides ;
  - calendrier figé en janvier 2027, filtres `Campus` et vue Agenda absents de l'interface alors que l'état les prévoit ;
  - fil et messagerie dans des `SingleChildScrollView` + `ListView(shrinkWrap)` : pas de pagination paresseuse, animations et états de chargement/erreur/vide absents ;
  - `BackdropFilter` répété sur chaque carte (risque de saccade sur mobile modeste) ;
  - mode sombre partiel (les cartes et textes restent clairs) ;
  - bascule de rôle locale sur desktop (contournement de permissions) et aucune interface Administration ;
  - polices `Georgia`/`Segoe UI` non embarquées, tailles 7–11 px nombreuses, contrastes et zones tactiles à revoir ;
  - test widget de départ incohérent avec l'état déconnecté (corrigé au lot 0) et débordements horizontaux connexion/accueil (corrigés au lot 0, raccourcis de cours rendus défilables) ;
  - migration SDK à planifier : Flutter ≥ 3.47 déprécie `package:flutter/material.dart` au profit de `package:material_ui/material_ui.dart` ; la CI épingle donc Flutter 3.41.1.

---

## 4. Priorité recommandée

Le détail (tâches, critères d'acceptation, dépendances, estimations) est dans [`docs/PLAN_ACTION.md`](docs/PLAN_ACTION.md).

1. **Lot 0 — Assainissement et outillage** : dépôts propres, documentation, CI, conventions Git, test Flutter réparé.
2. **Lot 1 — Socle académique fiable (P0)** : auth email/refresh, profil/photo, cours + leçons + ressources, travaux + calendrier, notes par période, notifications/annonces, dashboards ; branchement Flutter du socle.
3. **Lot 2 — Communauté et messagerie (P1)** : API sociale complète, fil paginé et animé, médias, réactions, commentaires, modération, messagerie.
4. **Lot 3 — Espaces Enseignant et Administration (P1/P2)** : interfaces et endpoints dédiés, pilotage par permissions serveur.
5. **Lot 4 — Expérience, finitions et livraison (P2)** : design system final, mode sombre complet, accessibilité, performances, recherche, seed, Docker, CI/CD, release.

**Règle de conception retenue** : une app d'école qui emprunte les codes sociaux (fil, réactions, messages, fluidité) sans perdre la clarté scolaire. Chaque nouveauté affichée dans l'accueil doit renvoyer à sa source (cours, calendrier, message). Les notes et données académiques restent privées ; pas de classement public de popularité ; les travaux hors classe (TP, exercices, projets) restent distincts des examens surveillés.
