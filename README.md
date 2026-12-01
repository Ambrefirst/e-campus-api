# E-Campus - API

Backend REST monolithique de l’application de gestion de la vie étudiante **e-Campus**. Le frontend sera développé séparément avec Flutter.

## Modèle

Les classes, propriétés Java, champs JSON et objets de la base sont en français : `Etudiant` (`prenom`, `nom`), `Matiere` (`code`, `nom`, `coefficient`), `Enseignant` (`prenom`, `nom`, `adresseMail`, `matieres`) et `Note` (`note`, `dateEnregistrement`, `etudiant`, `matiere`, `enseignant`). `note` représente une note individuelle ; une moyenne sera calculée séparément à partir de plusieurs notes.

## Prérequis

- Java 17 ou plus récent
- IntelliJ IDEA (ou Maven)
- PostgreSQL et pgAdmin

## Créer la base et les tables dans pgAdmin

Pour une base neuve, crée `e_campus` dans pgAdmin, ouvre son Query Tool, puis exécute `sql/schema-initial.sql` avec **F5**. Ce script initialise les cinq tables en français et doit être utilisé uniquement sur une base vierge.

## Démarrer l’API

Ouvre le dossier du projet dans IntelliJ IDEA comme projet Maven. Dans **Run → Edit Configurations…**, sélectionne `EcampusApiApplication` et renseigne les variables d’environnement :

- `DB_URL=jdbc:postgresql://localhost:5432/e_campus`
- `DB_USERNAME=postgres` (ou le nom de ton utilisateur PostgreSQL)
- `DB_PASSWORD=` le mot de passe de cet utilisateur

Lance `EcampusApiApplication`. L’API écoute sur `http://localhost:8081`. La validation JPA vérifie que les tables existent sans modifier le schéma.

## Tester avec Postman

Choisir **Body → raw → JSON** pour les requêtes qui ont un corps. Tous les noms JSON sont maintenant français. Les requêtes `PUT` remplacent la ressource avec un corps complet ; `PATCH` ne modifie que les champs envoyés.

Pour lancer tous les tests CRUD automatiquement, importe `postman/e-campus-tests-crud.postman_collection.json` dans Postman, démarre l’API, puis lance la collection avec le **Runner**. La collection crée ses propres enregistrements de test, récupère les IDs, teste les routes et supprime ces enregistrements à la fin. Si une requête échoue avant la fin, des données de test peuvent rester dans la base.

### Étudiants — `/api/etudiants`

```http
GET    http://localhost:8081/api/etudiants
GET    http://localhost:8081/api/etudiants/1
POST   http://localhost:8081/api/etudiants
PUT    http://localhost:8081/api/etudiants/1
PATCH  http://localhost:8081/api/etudiants/1
DELETE http://localhost:8081/api/etudiants/1
```

Corps `POST` et `PUT` :

```json
{"prenom":"Amina","nom":"Mba"}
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
{"note":15.5,"etudiantId":1,"matiereId":1,"enseignantId":1}
```

Corps `PATCH` :

```json
{"note":17}
```

Créer d’abord l’étudiant, la matière et l’enseignant, puis remplacer les IDs d’exemple par ceux renvoyés par l’API. Les réponses utilisent également les noms français, par exemple `dateEnregistrement`, `etudiant`, `matiere` et `enseignant`.

Codes attendus : `GET` 200, `POST` 201, `PUT`/`PATCH` 200, `DELETE` 204, identifiant absent 404.

Les routes gardent leurs URL actuelles ; les noms JSON, le code métier et le schéma SQL sont désormais en français. Chaque personne qui clone le dépôt crée et configure sa propre base PostgreSQL ; aucun mot de passe n’est inclus dans Git.
