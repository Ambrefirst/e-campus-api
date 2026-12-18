# Guide de contribution — e-Campus API

Merci de garder le dépôt lisible et traçable. Ce document s'applique au backend ; le client Flutter a son propre `CONTRIBUTING.md` dans le dépôt `e-campus-ui`.

## 1. Prérequis et démarrage local

- Java 17 minimum (Java 21 recommandé, utilisé en CI).
- Maven, PostgreSQL 15+.
- Variables d'environnement : voir `README.md` (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `APP_ADMIN_USERNAME`, `APP_ADMIN_PASSWORD`, `APP_JWT_SECRET`).
- Ne jamais commiter de secret, mot de passe réel ou fichier `.env`.

Commandes de base :

```shell
mvn test
mvn spring-boot:run
```

## 2. Branches et commits

- `main` est la branche stable : **pas de push direct**, pas de force-push.
- Créer une branche courte depuis `main` : `feat/...`, `fix/...`, `docs/...`, `chore/...`, `refactor/...`.
- Commits au format [Conventional Commits](https://www.conventionalcommits.org/) :
  - `feat(api): ajouter l'alias email sur /api/auth/token`
  - `fix(api): corriger la validation des notes`
  - `docs: mettre à jour le plan d'action`
  - `chore(ci): ajouter le workflow Maven`
- Référencer l'ID du plan quand il existe (`API-101`, `API-104`, `UI-202`…).

## 3. Règles de contrat API

- Routes et champs JSON canoniques en **anglais** ; les alias français restent acceptés en entrée pour la compatibilité, jamais dans les nouvelles réponses.
- `PUT` remplace, `PATCH` modifie partiellement, `DELETE` renvoie `204`.
- Toute nouvelle route doit avoir des règles d'autorisation explicites (`@PreAuthorize` ou contrôle dans le service) et des tests.
- Les erreurs doivent rester cohérentes ; à partir du Lot 1, utiliser le format normalisé (`code`, `message`, `fields[]`, `traceId`).
- Les dates doivent être documentées (UTC/offset) et sérialisées de façon stable.
- Ne pas exposer les repositories directement : les règles métier vivent dans les services.

## 4. Base de données et migrations

- Toute évolution de schéma passe par une nouvelle migration Flyway `V4+` nommée explicitement (`V4__...sql`).
- Ne jamais modifier une migration déjà appliquée en production (`V1`–`V3` sont le socle).
- Mettre à jour `sql/schema-initial.sql` / `sql/schema-fonctionnalites.sql` uniquement s'ils servent encore de bootstrap documenté, sans casser les bases existantes.
- Penser aux index, contraintes d'unicité et clés étrangères pour les nouvelles tables.

## 5. Tests et vérifications avant PR

```shell
mvn clean test
```

- Ajouter ou adapter les tests pour chaque correction/feature (services avec Mockito, contrôleurs/DTO, règles d'autorisation).
- Vérifier qu'aucun fichier généré (`target/`, logs, `.idea/`, exports Postman locaux) n'est ajouté.
- Mettre à jour la documentation concernée : `RESUME_API_ET_UI.md`, `docs/PLAN_ACTION.md` (statut de la tâche), `CHANGELOG.md`, et `README.md`/`README.fr.md` si les routes ou le démarrage changent.
- Si vous modifiez les routes ou les tests manuels, mettre à jour la collection Postman canonique (`postman/e-Campus API - tests.postman_collection.json`) et l'environnement local.

## 6. Checklist Pull Request

- [ ] La branche part de `main` et son nom est explicite.
- [ ] Le titre et la description expliquent le quoi, le pourquoi et l'ID du plan.
- [ ] `mvn clean test` passe localement (et la CI est verte).
- [ ] Les règles de permission et la confidentialité sont vérifiées.
- [ ] Les migrations Flyway sont additives et nommées.
- [ ] La documentation et le CHANGELOG sont à jour.
- [ ] Aucun secret, donnée personnelle réelle ou artefact généré n'est commité.
