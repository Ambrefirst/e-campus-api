# Changelog — e-Campus API

Toutes les évolutions notables du projet sont consignées ici.
Format inspiré de [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/) ; versionnement sémantique à partir des premières livraisons.

## [Unreleased]

### Added

- Socle API e-Campus : authentification JWT et rôles, comptes, étudiants, enseignants, matières, classes et rattachement des étudiants, emploi du temps et export ICS, notes avec type/période/historique, absences, frais de scolarité, demandes de documents, annonces, notifications étudiantes, portails étudiant/enseignant, administration et informations établissement.
- Documentation projet : `README.fr.md`, `RESUME_API_ET_UI.md`, `docs/PLAN_ACTION.md`, `CONTRIBUTING.md`, `CHANGELOG.md`.
- Workflows GitHub Actions et modèle de Pull Request.

### Changed

- Nettoyage de l'index Git et suppression des artefacts Postman générés localement ; seuls les exports canoniques restent dans `postman/`.
- `.gitignore` complété (secrets, logs, artefacts Postman, IDE, système).

### Fixed

- Aucun correctif fonctionnel dans ce lot (documentation et organisation du dépôt uniquement).

## [0.0.1] — 2026-12-18

- État initial du dépôt `e-campus-api` (commit `09a1af9`).
