# DevConnect API (Group B — Lab 01)

Spring Boot REST API for managing **Developers**, **Skills**, **Projects**, and **Project Members** using DTO boundaries, service-layer entity mapping, and Spring Data JPA queries backed by PostgreSQL.

---

## Group Information
- **Group**: Group B
- **Starter Repository**: `github.com/ayushsharmasst/DevConnectGroupB`
- **Package**: `com.devconnect.DevConnect`

---

## Setup & Database Configuration

1. **Create PostgreSQL database and user locally** (matching your local Postgres installation):
   ```sql
   CREATE USER devconnect_b WITH PASSWORD 'your_local_password';
   CREATE DATABASE devconnectB OWNER devconnect_b;
   ```
2. **Configure credentials without committing passwords**:
   `src/main/resources/application.properties` reads database settings from environment variables or an untracked `application-local.properties` file:
   - Environment variables:
     - `DB_URL` (default: `jdbc:postgresql://localhost:5432/devconnectB`)
     - `DB_USERNAME` (default: `devconnect_b`)
     - `DB_PASSWORD` (no default password committed)
   - Or create `application-local.properties` in the project root (ignored by `.gitignore`):
     ```properties
     spring.datasource.url=jdbc:postgresql://localhost:5432/devconnectB
     spring.datasource.username=devconnect_b
     spring.datasource.password=your_local_password
     ```
3. **Run the application**:
   ```bash
   ./mvnw spring-boot:run
   ```
   (On Windows PowerShell: `.\mvnw.cmd spring-boot:run`)
4. **Run automated integration tests** (uses H2 in PostgreSQL compatibility mode):
   ```bash
   ./mvnw test
   ```

---

## Endpoints

### Health
| Method | Path | Description | Status Codes |
|---|---|---|---|
| `GET` | `/health` | Basic health message | `200 OK` |
| `GET` | `/api/v1/status` | Service metadata & timestamp | `200 OK` |

### Developer Module (`/api/v1/developers`)
| Method | Path | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/developers` | Create a developer profile | `201 Created`, `400 Bad Request`, `404 Not Found` (unknown `skillId`), `409 Conflict` |
| `GET` | `/api/v1/developers` | List all developers | `200 OK`, `204 No Content` |
| `GET` | `/api/v1/developers/{id}` | Retrieve developer by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/developers/{id}` | Full replacement of developer | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of developer | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/developers/search?skill=...` | Case-insensitive skill search | `200 OK`, `204 No Content`, `400 Bad Request` |

### Project Module (`/api/v1/projects`)
| Method | Path | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/projects` | Create a project | `201 Created`, `400 Bad Request`, `404 Not Found` (unknown `ownerId` / member `developerId`), `409 Conflict` |
| `GET` | `/api/v1/projects` | List all projects | `200 OK`, `204 No Content` |
| `GET` | `/api/v1/projects/{id}` | Retrieve project by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/projects/{id}` | Full replacement of project | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update of project | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/projects/search?skill=...` | Search projects by owner or member skill | `200 OK`, `204 No Content`, `400 Bad Request` |
| `GET` | `/api/v1/projects/developer/{developerId}` | List projects owned by or enrolling a developer | `200 OK`, `204 No Content`, `404 Not Found` (unknown `developerId`) |

---

## DTO Contracts & PUT vs. PATCH Semantics

### Developer DTOs
- **Request (`DeveloperCreateRequestDto`, `DeveloperPutRequestDto`, `DeveloperPatchRequestDto`)**:
  - Required non-null fields: `name`, `email`, `phoneNumber`, `bio`
  - Optional fields: `city`, `linkedInURL`, `githubInURL`, `yearsOfExperience`, `skills` (array of `{ skillId?, name?, category? }`)
  - Server-controlled (excluded from requests): `developerId`, `createdAt`, `updatedAt`, `ownedProjects`, `enrolledProjects`
- **Response (`DeveloperResponseDto`)**:
  - `developerId`, `name`, `email`, `phoneNumber`, `bio`, `city`, `linkedInURL`, `githubInURL`, `yearsOfExperience`, `createdAt`, `updatedAt`
  - `skills`: bounded `SkillSummaryDto` (`skillId`, `name`, `category`)
  - `ownedProjects`: bounded `ProjectSummaryDto` (`projectId`, `title`, `status`)
  - `enrolledProjects`: bounded `ProjectMembershipSummaryDto` (`projectId`, `title`, `status`, `memberRole`)

### Project DTOs
- **Request (`ProjectCreateRequestDto`, `ProjectPutRequestDto`, `ProjectPatchRequestDto`)**:
  - Required non-null fields: `title`, `description`, `ownerId`, and `status` (`OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`; defaults to `OPEN` on `POST` if omitted)
  - Optional fields: `members` (array of `{ developerId, memberRole? }`, where `memberRole` defaults to `CONTRIBUTOR` and duplicate `developerId` entries return `409 Conflict`)
  - Server-controlled (excluded from requests): `projectId`, `createdAt`, `updatedAt`
- **Response (`ProjectResponseDto`)**:
  - `projectId`, `title`, `description`, `status`, `createdAt`, `updatedAt`
  - `owner`: bounded `DeveloperSummaryDto` (`developerId`, `name`, `email`)
  - `members`: bounded `ProjectMemberResponseDto` (`id`, `developerId`, `developerName`, `developerEmail`, `memberRole`, `joinedAt`)

### PUT vs. PATCH Behavior
- **`PUT`**: Full replacement of all client-editable fields. Preserves server-managed IDs and `createdAt`, updates `updatedAt`. Omitted or `null` optional fields (`city`, `linkedInURL`, `githubInURL`, `yearsOfExperience`, `skills`, `members`) are cleared (`null` or empty list).
- **`PATCH`**: Partial update using field-presence tracking (`*Provided` flags):
  - **Omitted fields** remain completely unchanged.
  - **Explicit `null` on nullable fields** (`city`, `linkedInURL`, `githubInURL`, `yearsOfExperience`, `skills`, `members`) clears the field to `null` (or empty list for `skills`/`members`).
  - **Explicit `null` (or blank string) on required non-nullable fields** (`name`, `email`, `phoneNumber`, `bio`, `title`, `description`, `status`, `ownerId`) is rejected with `400 Bad Request`.

---

## Verification & Postman Collection
- **Postman Collection**: [postman/DevConnect.postman_collection.json](postman/DevConnect.postman_collection.json)
- **Automated Integration Tests**: [DevConnectApiIntegrationTest.java](src/test/java/com/devconnect/DevConnect/DevConnectApiIntegrationTest.java) covering create/get/list/PUT/PATCH, skill search (matching & nonmatching, distinct results), projects by developer ID, unknown ID (`404`), duplicate/conflict cases (`409`), explicit `null` handling in `PATCH`, and bounded DTO JSON responses.
