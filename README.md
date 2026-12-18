# e-Campus API

e-Campus is a REST API for student administration: students, teachers, classes, subjects, grades, document requests, timetables, announcements, notifications, absences and tuition tracking. The repository contains the Java/Spring Boot backend; the Flutter client lives in the separate [`e-campus-ui`](https://github.com/Ambrefirst/e-campus-ui) repository.

The public API uses English resource paths and JSON field names. French route and request-field aliases are kept temporarily for existing local clients and Postman tests. Java package and database identifiers remain in French for now; user-facing labels belong in the client and should be localized there.

## Project documentation

| Document | Purpose |
|---|---|
| [`RESUME_API_ET_UI.md`](RESUME_API_ET_UI.md) | Verified API status, review of the reference mockup (`social-navigation-preview.html`) and gaps with the Flutter prototype |
| [`docs/PLAN_ACTION.md`](docs/PLAN_ACTION.md) | Prioritized product and technical roadmap (API, Flutter, design, roles, animations, delivery) |
| [`CONTRIBUTING.md`](CONTRIBUTING.md) | Git workflow, API conventions, migrations, tests and PR checklist |
| [`CHANGELOG.md`](CHANGELOG.md) | Notable project changes |
| [`README.fr.md`](README.fr.md) | French developer setup and API contract notes |

The Flutter client lives in a separate repository: `Ambrefirst/e-campus-ui` (local working folder `e_campus_ui`). Its `docs/` contain the UI audit, design system/motion guidelines and screen-to-endpoint mapping.

## Technology

- Java 17+
- Spring Boot 4, Spring MVC, Spring Data JPA and Spring Security
- PostgreSQL with Flyway migrations
- Maven

The application is organized into `entity`, `repository`, `service`, `controller`, `dto` and `config` packages. Business rules live in services; repositories are not exposed as public REST resources.

## Getting started

Create a PostgreSQL database named `e_campus`, then configure these environment variables in your IDE or deployment environment:

```text
DB_URL=jdbc:postgresql://localhost:5432/e_campus
DB_USERNAME=postgres
DB_PASSWORD=<your-local-password>
APP_ADMIN_USERNAME=admin
APP_ADMIN_PASSWORD=<12-to-72-character-password>
APP_JWT_SECRET=<at-least-32-random-bytes>
```

For example, `openssl rand -base64 32` generates a suitable JWT secret. Keep secrets outside Git and use a different key in every environment. The API listens on `http://localhost:8081`.

Flyway creates a new database schema on first startup and applies later migrations. Existing databases initialized with the earlier schema are baselined and upgraded automatically. For an older database that only contains the original student/teacher/subject/grade tables, run `sql/schema-fonctionnalites.sql` once before starting the application. Hibernate validates the schema but does not modify it (`ddl-auto=validate`).

On first startup, the administrator account is created when both `APP_ADMIN_*` variables are set. If no administrator exists and the variables are missing, startup fails. Public account creation is not available.

## Authentication and authorization

Exchange credentials for a one-hour access token:

```http
POST /api/auth/token
Content-Type: application/json

{"username":"amina","password":"your-password"}
```

Send the returned token as `Authorization: Bearer <accessToken>`. HTTP Basic remains available for Postman and compatibility. `GET /api/announcements` and `GET /api/institution` are public; other routes require authentication. Administration is restricted to administrators. Teachers may manage grades only for their assigned subjects, and students can access only their own portal data. Use HTTPS outside local development.

## Main API resources

| Resource | Routes |
|---|---|
| Students | `/api/students` |
| Teachers | `/api/teachers` |
| Subjects | `/api/subjects` |
| Grades | `/api/grades` |
| Classes | `/api/classes` |
| Accounts | `/api/accounts` |
| Document requests | `/api/student-portal/document-requests` |
| Timetable | `/api/timetable` |
| Announcements | `/api/announcements` |
| Institution information | `/api/institution` |
| Student portal | `/api/student-portal` |
| Teacher portal | `/api/teacher-portal` |
| Administration | `/api/admin` |

Standard CRUD endpoints use `GET`, `POST`, `PUT`, `PATCH` and `DELETE` where applicable. `PUT` replaces a resource; `PATCH` changes only supplied fields. Missing resources return 404, validation errors 400, and conflicting state 409.

Example student:

```http
POST /api/students
Content-Type: application/json

{"firstName":"Amina","lastName":"Mba","classId":1}
```

Example grade:

```json
{
  "score": 15.5,
  "studentId": 1,
  "subjectId": 1,
  "teacherId": 1,
  "evaluationType": "EXAM",
  "term": "2026-2027-S1"
}
```

Grade types are `QUIZ`, `HOMEWORK`, `EXAM`, `PRACTICAL`, `ORAL` and `OTHER`. Terms use `YYYY-YYYY-S1` or `YYYY-YYYY-S2`; grades without period information use `UNSPECIFIED`. Historical French enum values remain accepted as input aliases. Grade changes record the previous and new values, timestamp and actor; administrators and the responsible teacher can read the history.

Paginated, searchable lists are available at `/api/students/page`, `/api/teachers/page`, `/api/subjects/page` and `/api/grades/page`. Parameters are `page` (zero-based, default `0`), `size` (1–100, default `20`) and optional `q`. Responses include `content`, `page`, `size`, `totalElements`, `totalPages`, `first` and `last`.

Students can declare an absence at `POST /api/student-portal/absences` without sending a student ID; ownership is derived from the authenticated account. Students and teachers can export their weekly timetable as an iCalendar file at `/api/student-portal/timetable.ics` and `/api/teacher-portal/timetable.ics`.

Tuition records support manual status tracking only; no bank or payment provider is integrated.

## Postman and tests

Import `postman/e-Campus API - tests.postman_collection.json` and `postman/e-Campus Local.postman_environment.json`. The collection uses a development database, creates temporary records and cleans them up; do not run it against production data.

Run the test suite with:

```shell
mvn test
```

## Internationalization

Use English for API contracts and developer documentation. Keep student-facing text, announcements and other user content in the language selected by the institution or user. The Flutter client should provide localized labels and locale-aware dates, times and currencies; do not translate stored user content automatically.
