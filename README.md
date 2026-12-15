# DevConnect API — Lab 01

**Group:** A (the supplied `DevConnect-2` starter)
**Stack:** Java 17, Spring Boot, Spring Data JPA, PostgreSQL

This repository completes the Developer and Project modules. Controllers accept and return DTOs; services map DTOs to JPA entities; repositories perform persistence and skill/relationship queries.

The layered design and DTO/JPA conventions follow the supplied [Spring Boot class notes](https://github.com/ayushsharmasst/SpringBoot-Class-Notes) (Lectures 2–6).

## Local setup

1. Install Java 17 and PostgreSQL.
2. In PostgreSQL, create a local role and database. Choose your own password and keep it out of source control:

   ```sql
   CREATE ROLE devconnect_a LOGIN PASSWORD 'choose-a-local-password';
   CREATE DATABASE devconnecta OWNER devconnect_a;
   ```

3. In PowerShell, set the connection details for the current terminal and start the API:

   ```powershell
   $env:DEVCONNECT_DB_URL = 'jdbc:postgresql://localhost:5432/devconnecta'
   $env:DEVCONNECT_DB_USERNAME = 'devconnect_a'
   $env:DEVCONNECT_DB_PASSWORD = 'your-local-password'
   .\mvnw.cmd spring-boot:run
   ```

   `application.properties` reads these variables and contains no database password. Hibernate uses `ddl-auto=update` for this lab database. The default URL and username are `jdbc:postgresql://localhost:5432/devconnecta` and `devconnect_a`.

4. Skills are reference records; this project does not include a Skill management API. Add the skills you need in PostgreSQL and use their generated IDs in request bodies:

   ```sql
   INSERT INTO skills (name, category) VALUES ('Java', 'Backend') RETURNING skill_id;
   INSERT INTO skills (name, category) VALUES ('Spring Boot', 'Backend') RETURNING skill_id;
   ```

5. The API listens on `http://localhost:8080`. A request file covering the lab flows is in [`requests/devconnect.http`](requests/devconnect.http).

## Endpoints

| Method | Path | Result |
| --- | --- | --- |
| POST | `/api/v1/developers` | Create developer; `201`, duplicate email/phone `409` |
| GET | `/api/v1/developers` | List developers; empty list is `200 []` |
| GET | `/api/v1/developers/{id}` | Get one developer; missing ID is `404` |
| PUT | `/api/v1/developers/{id}` | Replace editable profile fields; missing ID is `404` |
| PATCH | `/api/v1/developers/{id}` | Update supplied profile fields; missing ID is `404` |
| GET | `/api/v1/developers/search?skill=Java` | Search developers by skill name; no matches is `200 []` |
| POST | `/api/v1/projects` | Create project; `201` |
| GET | `/api/v1/projects` | List projects; empty list is `200 []` |
| GET | `/api/v1/projects/{id}` | Get one project; missing ID is `404` |
| PUT | `/api/v1/projects/{id}` | Replace editable fields and owner; missing ID is `404` |
| PATCH | `/api/v1/projects/{id}` | Update supplied fields; missing ID is `404` |
| GET | `/api/v1/projects/search?skill=Java` | Search projects by technology; no matches is `200 []` |
| GET | `/api/v1/projects/developers/{id}` | Projects owned by or joined by a developer; no matches is `200 []` |

Unknown related developer or skill IDs return `404`. Developer email and phone number are unique; attempted duplicates return `409`.

## DTO fields

### Developer requests

- Create and PUT accept `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`, optional `githubUrl`, optional `linkedInUrl`, and optional `skillIds` (an array of existing skill IDs).
- Create requires name, email, phone number, bio, and years of experience. PUT requires the same fields. An omitted `skillIds` list on create or PUT means no skills.
- PATCH accepts any subset of those fields. Omitted or explicit `null` values are left unchanged. An empty string clears the optional URL fields. `skillIds: []` clears skills; omitted or `null` `skillIds` leaves them unchanged.
- Responses contain `id`, profile fields, skill names, `activeProjectCount`, `createdAt`, and `updatedAt`. IDs and timestamps are managed by the server.

### Project requests

- Create and PUT accept `projectTitle`, `description`, optional `githubUrl`, `ownerId`, and optional `techStackIds` (an array of existing skill IDs). Create and PUT require title, description, and owner ID. PUT may change the owner. An omitted technology list on create or PUT means an empty list.
- PATCH accepts any subset. Omitted or explicit `null` values are left unchanged. An empty string clears `githubUrl`. `techStackIds: []` clears the technology stack; omitted or `null` `techStackIds` leaves it unchanged.
- Responses contain `id`, title, description, `githubUrl`, bounded owner fields (`ownerId`, `ownerName`), technology names, and `createdAt`. IDs and timestamps are server-managed.

## Verification and submission

- Request checklist: [`requests/devconnect.http`](requests/devconnect.http). Run it against a configured local PostgreSQL database; after PATCH, GET the record again to confirm omitted values remain unchanged.
- Verified with Java 17 and Maven: `.\mvnw.cmd -DskipTests package` completed successfully, and the Spring application context test passed against a disposable PostgreSQL instance.
- Completed an HTTP smoke run against a separate disposable PostgreSQL instance. It covered create/list/get/PUT/PATCH for both modules; matching and nonmatching skill searches; projects by developer; omitted-field preservation and empty-list relationship clearing; duplicate developer `409`; missing records and unknown owner `404`; and persisted records after restarting the application.
- The smoke run used a temporary database and temporary credentials under Maven's ignored `target` directory; those resources were removed after verification. Configure your own PostgreSQL role/database and seed skill rows before running locally, as described above.
- The source, setup instructions, and request checklist are ready. This starter arrived without a GitHub remote. For submission, create or select your own GitHub repository, push this project, verify that the latest files are visible to the instructor, then submit that repository URL through the [lab form](https://forms.gle/q7ZYxrNwAwsBNYpT9). Do not submit the instructor starter URL.
