# e-Campus - API

## Concept

**e-Campus** est une application de gestion de la vie étudiante permettant aux étudiants de consulter leur profil et leur parcours scolaire, et à l’administration de gérer les dossiers, les enseignements, les résultats et les démarches étudiantes.

Le périmètre couvre les étudiants, les enseignants, les classes, les matières, les notes et relevés, les demandes de documents, les emplois du temps, les annonces et notifications, les absences, ainsi que le suivi des frais de scolarité. Les rôles exposés par le contrat API sont `ADMINISTRATOR`, `TEACHER` et `STUDENT`.

Les routes et les propriétés JSON anglaises sont le contrat canonique. Les anciennes routes et propriétés françaises restent acceptées en entrée pour faciliter la transition, mais les réponses JSON utilisent les noms anglais.

Le backend est une API REST monolithique. Le frontend Flutter est développé dans un dépôt séparé : `Ambrefirst/e-campus-ui` (dossier local `e_campus_ui`).

## Documentation du projet

| Document | Rôle |
|---|---|
| [`RESUME_API_ET_UI.md`](RESUME_API_ET_UI.md) | État vérifié de l'API, lecture de la maquette de référence et écarts avec l'UI Flutter |
| [`docs/PLAN_ACTION.md`](docs/PLAN_ACTION.md) | Plan d'action priorisé (API, Flutter, design, rôles, animations, livraison) |
| [`CONTRIBUTING.md`](CONTRIBUTING.md) | Workflow Git, conventions API, migrations, tests et checklist de PR |
| [`CHANGELOG.md`](CHANGELOG.md) | Historique des évolutions notables |
| [`README.md`](README.md) | Version anglaise du guide de démarrage et du contrat API |

## Structure et dépendances

Le code applicatif est organisé en packages dédiés sous `com.ecampus.api` :

- `entity` : entités JPA, avec les accesseurs générés par Lombok (`@Getter`).
- `repository` : interfaces Spring Data JPA.
- `service` : services métier qui appliquent les règles et orchestrent les repositories.
- `controller` : contrôleurs REST Spring MVC.
- `dto` : objets de requête et de réponse de l’API.
- `config` : configuration Spring, sécurité, CORS et initialisation du compte administrateur.

La classe de démarrage `EcampusApiApplication` reste dans le package racine pour que Spring détecte automatiquement les packages applicatifs. Le POM utilise Spring Boot 4 avec `spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-data-rest` et Lombok. Les contrôleurs annotés `@RestController` fournissent les routes métier actuelles. Spring Data REST est présent mais sa détection est limitée aux repositories annotés (`spring.data.rest.detection-strategy=annotated`) : aucun repository n’est exposé automatiquement pour le moment. Cela permet de l’activer progressivement sans contourner les règles métier ou les autorisations.

## Modèle

Les noms des classes, propriétés Java et champs de base restent en français (`Etudiant`, `Matiere`, `Enseignant`, `Note`), tandis que les champs et valeurs JSON exposés utilisent l’anglais (`firstName`, `name`, `score`, etc.). Les alias français restent acceptés dans les requêtes. `Note` porte un type d’évaluation (`QUIZ`, `HOMEWORK`, `EXAM`, `PRACTICAL`, `ORAL`, `OTHER`) et une période facultative au format `AAAA-AAAA-S1` ou `AAAA-AAAA-S2`. Les anciennes notes sans période sont présentées comme `UNSPECIFIED`. Chaque correction de valeur est historisée avec l’auteur et l’horodatage ; l’étudiant ne peut pas modifier ses notes.

## Prérequis

- Java 17 ou plus récent
- IntelliJ IDEA (ou Maven)
- PostgreSQL et pgAdmin

## Créer la base et les tables dans pgAdmin

Pour une base neuve, crée uniquement la base `e_campus` dans pgAdmin. Flyway crée et versionne les tables au premier démarrage (`src/main/resources/db/migration`). Sur une base déjà initialisée avec `sql/schema-initial.sql`, Flyway enregistre la version de référence puis applique les migrations suivantes. Pour une ancienne base étudiant/enseignant/matière/note, exécute une fois `sql/schema-fonctionnalites.sql`, puis démarre l’API. Hibernate reste en validation seule (`ddl-auto=validate`) et ne modifie jamais le schéma.

## Démarrer l’API

Ouvre le dossier du projet dans IntelliJ IDEA comme projet Maven. Dans **Run → Edit Configurations…**, sélectionne `EcampusApiApplication` et renseigne les variables d’environnement :

- `DB_URL=jdbc:postgresql://localhost:5432/e_campus`
- `DB_USERNAME=postgres` (ou le nom de ton utilisateur PostgreSQL)
- `DB_PASSWORD=` le mot de passe de cet utilisateur
- `APP_ADMIN_USERNAME=admin`
- `APP_ADMIN_PASSWORD=` un mot de passe initial de 12 à 72 caractères
- `APP_JWT_SECRET=` une clé aléatoire d’au moins 32 octets (par exemple `openssl rand -base64 32`)

Au premier démarrage, le compte administrateur initial est créé si les deux variables `APP_ADMIN_*` sont renseignées. Si aucun administrateur n’existe et que ces variables sont absentes, l’application refuse de démarrer. Il n’est jamais possible de créer un compte par une route publique. L’API écoute sur `http://localhost:8081`.

`POST /api/auth/token` échange un identifiant et un mot de passe contre un jeton Bearer valable une heure (`{"identifiant":"amina","motDePasse":"..."}`). Le client Flutter envoie ensuite `Authorization: Bearer <accessToken>`. HTTP Basic reste disponible pour compatibilité et les tests Postman. `GET /api/announcements` et `GET /api/institution` sont publics ; les anciennes routes `/api/annonces` et `/api/etablissement` restent également disponibles. Les autres routes nécessitent une authentification. Les accès d’administration sont réservés au rôle `ADMINISTRATOR`. Un enseignant ne peut saisir ou corriger que les notes de ses matières affectées. Un étudiant accède à ses propres données via `/api/student-portal`, sans fournir d’identifiant étudiant dans l’URL. Configure une clé JWT propre à chaque environnement, conserve-la hors de Git et utilise HTTPS hors développement local.

## Tester avec Postman

Choisir **Body → raw → JSON** pour les requêtes qui ont un corps. Les exemples français ci-dessous utilisent les alias historiques acceptés en entrée ; les réponses utilisent les propriétés anglaises. Les requêtes `PUT` remplacent la ressource avec un corps complet ; `PATCH` ne modifie que les champs envoyés.

La collection Postman standard à importer est `postman/e-Campus API - tests.postman_collection.json`; l’environnement local est `postman/e-Campus Local.postman_environment.json`. Après import, renseigne `adminUsername` et `adminPassword`, démarre l’API, puis lance toute la collection dans l’ordre avec **Runner**. Les requêtes vérifient l’accès public/protégé et le CRUD matière, étudiant, enseignant et note. Elles créent des données temporaires puis les suppriment dans le dossier final. À utiliser uniquement sur une base de développement ; si l’exécution s’interrompt avant le nettoyage, supprime les enregistrements de test restants. Ne partage pas l’environnement avec un vrai mot de passe.

### Étudiants — `/api/etudiants`

```http
GET    http://localhost:8081/api/etudiants
GET    http://localhost:8081/api/etudiants/1
POST   http://localhost:8081/api/etudiants
PUT    http://localhost:8081/api/etudiants/1
PATCH  http://localhost:8081/api/etudiants/1
DELETE http://localhost:8081/api/etudiants/1
```

Corps `POST` et `PUT` (la classe est facultative) :

```json
{"prenom":"Amina","nom":"Mba","classeId":1}
```

Corps `PATCH` :

```json
{"nom":"Mba-Nguema"}
```

### Matières — `/api/matieres`

```http
GET    http://localhost:8081/api/matieres
GET    http://localhost:8081/api/matieres/1
POST   http://localhost:8081/api/matieres
PUT    http://localhost:8081/api/matieres/1
PATCH  http://localhost:8081/api/matieres/1
DELETE http://localhost:8081/api/matieres/1
```

Corps `POST` et `PUT` :

```json
{"code":"INFO101","nom":"Informatique","coefficient":3}
```

Corps `PATCH` :

```json
{"coefficient":4}
```

### Enseignants — `/api/enseignants`

```http
GET    http://localhost:8081/api/enseignants
GET    http://localhost:8081/api/enseignants/1
POST   http://localhost:8081/api/enseignants
PUT    http://localhost:8081/api/enseignants/1
PATCH  http://localhost:8081/api/enseignants/1
DELETE http://localhost:8081/api/enseignants/1
```

Corps `POST` et `PUT` :

```json
{"prenom":"Paul","nom":"Nziengui","adresseMail":"paul.nziengui@example.com","matieres":[1]}
```

Corps `PATCH` :

```json
{"adresseMail":"paul.n@example.com"}
```

`matieres` contient les identifiants des matières affectées. Créer d’abord la matière et réutiliser son ID.

### Notes — `/api/notes`

```http
GET    http://localhost:8081/api/notes
GET    http://localhost:8081/api/notes/1
POST   http://localhost:8081/api/notes
PUT    http://localhost:8081/api/notes/1
PATCH  http://localhost:8081/api/notes/1
DELETE http://localhost:8081/api/notes/1
```

Corps `POST` et `PUT` :

```json
{"note":15.5,"etudiantId":1,"matiereId":1,"enseignantId":1,"typeEvaluation":"EXAMEN","periode":"2026-2027-S1"}
```

Corps `PATCH` :

```json
{"note":17}
```

Créer d’abord l’étudiant, la matière et l’enseignant, puis remplacer les IDs d’exemple par ceux renvoyés par l’API. Les réponses utilisent les noms anglais, par exemple `recordedAt`, `student`, `subject` et `teacher`.

Codes attendus : `GET` 200, `POST` 201, `PUT`/`PATCH` 200, `DELETE` 204, identifiant absent 404.

Pour les listes volumineuses, des routes paginées et filtrables sont disponibles sans changer les routes de liste existantes :
`GET /api/etudiants/page?page=0&taille=20&q=amina`, ainsi que `/api/enseignants/page`, `/api/matieres/page` et `/api/notes/page`.
`page` commence à 0, `size` vaut de 1 à 100 (20 par défaut) et `q` filtre par nom/prénom, e-mail, code/nom de matière ou étudiant/matière selon la ressource. L’ancien paramètre `taille` reste accepté. La réponse contient `content`, `page`, `size`, `totalElements`, `totalPages`, `first` et `last`.

### Demandes de documents

```http
GET    http://localhost:8081/api/mon-espace/demandes
POST   http://localhost:8081/api/mon-espace/demandes
DELETE http://localhost:8081/api/mon-espace/demandes/1
GET    http://localhost:8081/api/demandes
PATCH  http://localhost:8081/api/demandes/1
```

Corps `POST` :

```json
{"type":"ATTESTATION","description":"Attestation de scolarité pour l'année en cours"}
```

Les types canoniques sont `CERTIFICATE`, `ENROLLMENT_CERTIFICATE`, `TRANSCRIPT`, `COMPLAINT` et `OTHER`; les anciennes valeurs françaises restent acceptées en entrée. Une demande démarre à `PENDING`; l’étudiant peut l’annuler tant qu’elle n’est pas clôturée. L’administration liste toutes les demandes et les fait passer à `IN_PROGRESS`, `COMPLETED` ou `REJECTED` avec une réponse facultative. Les réponses d’API utilisent toujours les valeurs anglaises :

```json
{"status":"COMPLETED","adminResponse":"Your certificate is available from the office."}
```

### Comptes et espaces

L’administrateur crée un profil étudiant ou enseignant, puis lui associe un compte :

```http
POST http://localhost:8081/api/comptes
```

```json
{"username":"amina","password":"a-12-character-password","role":"STUDENT","studentId":1}
```

Les rôles canoniques `TEACHER` (avec `teacherId`) et `ADMINISTRATOR` (sans profil associé) sont également disponibles; les anciens rôles français restent acceptés en entrée. `GET /api/comptes`, `PUT /api/comptes/{id}` et `DELETE /api/comptes/{id}` permettent à l’administration de gérer les accès. Les mots de passe sont stockés sous forme BCrypt ; un compte étudiant ou enseignant ne peut être associé qu’à un seul profil.

`GET /api/auth/me` renvoie le compte connecté. L’étudiant utilise `GET /api/mon-espace/profil` pour son profil, sa classe, ses notes et sa moyenne pondérée par coefficient. Son emploi du temps est à `/api/mon-espace/emploi-du-temps`; ses notifications sont à `/api/mon-espace/notifications` et peuvent être marquées lues avec `PUT /api/mon-espace/notifications/{id}/lue`.

L’enseignant consulte son profil, son emploi du temps et ses notes sous `/api/mon-espace-enseignant`. Il saisit une note avec `POST /api/mon-espace-enseignant/notes` (`{"note":15.5,"etudiantId":1,"matiereId":1,"typeEvaluation":"EXAMEN","periode":"2026-2027-S1"}`) et peut corriger sa valeur avec `PATCH /api/mon-espace-enseignant/notes/{id}` (`{"note":17}`). Les historiques sont consultables par l’administration avec `GET /api/notes/{id}/historique` et par l’enseignant propriétaire avec `GET /api/mon-espace-enseignant/notes/{id}/historique`. La matière doit lui avoir été affectée par l’administration.

### Classes et emploi du temps

L’administration gère les classes par `GET/POST /api/classes`, `PUT/DELETE /api/classes/{id}`. Exemple :

```json
{"code":"L1-INFO","nom":"Licence 1 Informatique","anneeScolaire":"2025-2026"}
```

`PUT /api/classes/etudiants/{etudiantId}` avec `{"classeId":1}` affecte un étudiant. L’administration gère les séances avec `POST /api/emploi-du-temps`, `PUT/DELETE /api/emploi-du-temps/{id}`. Une séance contient `jour` (valeurs Java `MONDAY` à `SUNDAY`), `heureDebut`, `heureFin` (`HH:mm`), `salle`, `classeId`, `matiereId` et `enseignantId`. Les conflits d’horaire sur une classe, un enseignant ou une salle sont refusés. Les étudiants et enseignants consultent leur propre emploi du temps dans leur espace.

### Annonces, établissement, absences et frais

- L’administration publie ou modifie les annonces avec `POST/PUT/DELETE /api/annonces`; `GET /api/annonces` ne renvoie que les annonces publiées. À la publication, une notification est créée pour chaque compte étudiant existant.
- `GET /api/etablissement` renvoie les informations publiques. L’administration les crée ou modifie avec `PUT /api/etablissement`.
- L’administration enregistre et examine les absences via `/api/administration/absences`. L’étudiant déclare une absence avec `POST /api/mon-espace/absences` (par exemple `{"dateDebut":"2026-12-09T09:00:00","dateFin":"2026-12-09T10:00:00","motif":"Rendez-vous médical"}`, sans identifiant étudiant), consulte `/api/mon-espace/absences` et soumet un texte justificatif avec `PATCH /api/mon-espace/absences/{id}/justification`. Seuls les comptes étudiants propriétaires peuvent accéder à leurs absences. Le calendrier hebdomadaire est exportable en ICS via `/api/mon-espace/emploi-du-temps.ics` ou `/api/mon-espace-enseignant/emploi-du-temps.ics`; les séances se répètent chaque semaine conformément au modèle actuel.
- L’administration crée et suit les frais avec `/api/administration/frais`; les étudiants consultent les leurs à `/api/mon-espace/frais`. Comme choisi pour cette version, le suivi permet de marquer manuellement un frais payé et n’intègre aucun prestataire de paiement.

Les données personnelles et scolaires sont protégées par rôles. Chaque personne qui clone le dépôt configure sa propre base PostgreSQL et ses identifiants initiaux ; aucun mot de passe n’est inclus dans Git.
