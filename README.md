# DevConnect Lab 01

Group: Group A
Name: Angel Singh (2029-batch)

## Setup

Requires Java 17 and PostgreSQL.

Set database credentials with environment variables (do not commit them):

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/devconnecta"
$env:DB_USERNAME="devconnect_a"
$env:DB_PASSWORD="<your-password>"
.\mvnw.cmd spring-boot:run
```

The API starts on `http://localhost:8080`.

## Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/developers` | List developers |
| GET | `/api/v1/developers/{id}` | Get developer |
| GET | `/api/v1/developers/search?skill=Java&name=...&count=10` | Search developers by skill |
| POST | `/api/v1/developers` | Create developer |
| PUT | `/api/v1/developers/{id}` | Replace developer |
| PATCH | `/api/v1/developers/{id}` | Partially update developer |
| GET | `/api/v1/projects` | List projects |
| GET | `/api/v1/projects/{id}` | Get project |
| GET | `/api/v1/projects/search?skill=Spring` | Search projects by technology |
| GET | `/api/v1/projects/developers/{id}` | Projects owned or joined by developer |
| POST | `/api/v1/projects` | Create project |
| PUT | `/api/v1/projects/{id}` | Replace project |
| PATCH | `/api/v1/projects/{id}` | Partially update project |

## Request fields

### Developer create/PUT
`name`, `email`, `phoneNumber`, `bio`, `githubUrl`, `linkedInUrl`, `yearsOfExperience`, `skills`.
IDs and timestamps are server-generated. For PATCH, omitted fields are unchanged; JSON `null` is treated as unchanged.

### Project create/PUT
`projectTitle`, `description`, `ownerId`, `githubUrl`, `techStack`.
IDs and `createdAt` are server-generated. For PATCH, omitted fields are unchanged; JSON `null` is unchanged.

## Verification

- Created and retrieved developers and projects.
- Listed records and performed PUT/PATCH updates.
- Verified PATCH leaves omitted fields unchanged.
- Searched matching and nonmatching skills.
- Retrieved projects by developer.
- Verified unknown IDs and duplicate email/phone/title conflicts.
- Tests use an isolated H2 database and do not require PostgreSQL.

## Postman

See `postman_collection.json` for a request checklist.
