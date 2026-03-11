# Device Notes – Backend Assessment

## Tech Stack
| Item | Version |
|------|---------|
| Java | 1.8 |
| Spring Boot | 2.7.14 |
| Database | MySQL 8.x |
| Migration | Liquibase |
| Build Tool | Maven 3.x |

---

Part A – Architecture Warm-up (Written Answers)
1.Controller, Service, and Repository Responsibilities

Controller layer is mainly responsible for handling HTTP requests and responses. It maps URLs to methods, reads request headers, parameters, and body, then passes the data to the service layer. It should not contain business logic.

Service layer contains the actual business logic of the application. All validations, rules, and processing happen here. It also manages transactions and coordinates calls between different repositories. This layer decides how the application should behave.

Repository layer interacts directly with the database. It performs CRUD operations and custom queries using Spring Data JPA. Sorting, filtering, and pagination should be handled at the database level through repository queries.


2. Database Transactions and @Transactional

A database transaction is a group of operations that are executed as one unit. Either all operations succeed and get committed, or if any operation fails, everything is rolled back. This helps maintain data consistency and reliability.

@Transactional should be used when:

Multiple database operations must succeed or fail together.

Data consistency is important.

A method performs write operations.

It should be avoided when:

The method only performs simple read operations.

It is used at the controller layer.

A transaction is not really needed, as it adds overhead.

In this project, the createNote method uses @Transactional because it writes data. The listNotes method can use read-only transactions.



3. Why DTOs Instead of Returning JPA Entities Directly

DTOs are used to transfer data between layers safely and cleanly.

They help separate database structure from API responses.

Sensitive fields in entities are not exposed to clients.

They prevent lazy loading issues while sending responses.

They allow us to design API responses independently from database tables.



4. What Problem Liquibase Solves

Liquibase is used to manage database schema changes.

In teams with multiple developers and environments, database structures can easily become inconsistent.

Liquibase solves this problem by:

Keeping all database changes in version-controlled changelog files.

Automatically applying only new changes when the application starts.

Maintaining a history of changes in the database.

Ensuring all environments use the same schema.




## Part B – Setup & Running Instructions

### Prerequisites
- JDK 1.8 installed (`java -version` should show 1.8.x)
- Maven 3.6+ installed
- MySQL 8.x running locally

### Step 1 – Create the Database

Log into MySQL and run:

```sql
CREATE DATABASE device_notes_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

> The datasource URL already includes `createDatabaseIfNotExist=true` as a fallback.

### Step 2 – Configure Credentials

Open `src/main/resources/application.properties` and update:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/device_notes_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=pooja@1010
```

### Step 3 – Build & Run

```bash
# From the project root directory:
mvn clean package -DskipTests
java -jar target/device-notes-1.0.0.jar
```

Or run directly with Maven:

```bash
mvn spring-boot:run
```

Liquibase will automatically create the `device_note` table on first startup.

### Step 4 – Test the API

**Create a Note:**
```bash
curl -X POST http://localhost:8080/api/v1/devices/1/notes \
  -H "Content-Type: application/json" \
  -H "X-User: john.doe" \
  -d '{"note": "Device rebooted during maintenance"}'
```

Expected response `201 Created`:
```json
{
  "id": 1,
  "deviceId": 1,
  "note": "Device rebooted during maintenance",
  "createdBy": "john.doe",
  "createdAt": "2024-01-15T10:30:00"
}
```

**List Notes:**
```bash
curl http://localhost:8080/api/v1/devices/1/notes?limit=5
```

**Error Scenarios:**

Missing X-User header → 400:
```bash
curl -X POST http://localhost:8080/api/v1/devices/1/notes \
  -H "Content-Type: application/json" \
  -d '{"note": "test"}'
```

Invalid limit → 400:
```bash
curl http://localhost:8080/api/v1/devices/1/notes?limit=200
```

---

## Assumptions & Design Decisions

| # | Assumption / Decision |
|---|----------------------|
| 1 | **No foreign key to `device` table.** The `device` table does not exist in this environment. The `device_id` column is a plain BIGINT with a NOT NULL constraint and an index, but no FK constraint. This is explicitly mentioned as allowed in the assessment. |
| 2 | **MySQL instead of PostgreSQL.** The dialect is set to `MySQL8Dialect`. The Liquibase changelog uses standard SQL types compatible with MySQL 8. |
| 3 | **`@PrePersist` for `created_at`.** The timestamp is set via JPA lifecycle callback, giving consistent UTC-based timestamps regardless of DB server timezone config. |
| 4 | **No authentication/authorisation.** The `X-User` header is treated as a plain string identity, not a verified JWT/session. Adding Spring Security would be the natural next step. |
| 5 | **Limit defaults to 20 in the service.** If the `limit` query parameter is absent, the service applies the default. This keeps the controller thin. |
| 6 | **DB-level ordering and limiting.** `findByDeviceIdOrderByCreatedAtDesc(deviceId, Pageable)` pushes `ORDER BY created_at DESC LIMIT ?` directly to MySQL — no in-memory sorting. |

---

## Error Response Format

All error responses follow this consistent structure:

```json
{
  "status": 400,
  "error": "Validation Failed",
  "message": "Note must not be blank.",
  "details": null,
  "timestamp": "2024-01-15T10:30:00"
}
```

| HTTP Status | Scenario |
|-------------|----------|
| 400 | Missing X-User header |
| 400 | Blank or oversized note |
| 400 | limit out of range (< 1 or > 100) |
| 400 | Non-numeric limit value |
| 500 | Unexpected server error |

---

## Project Structure

```
device-notes/
├── src/main/java/com/assessment/devicenotes/
│   ├── DeviceNotesApplication.java          # Entry point
│   ├── controller/
│   │   └── DeviceNoteController.java        # HTTP mapping only
│   ├── service/
│   │   └── DeviceNoteService.java           # Business rules, validation, transactions
│   ├── repository/
│   │   └── DeviceNoteRepository.java        # DB queries via Spring Data JPA
│   ├── entity/
│   │   └── DeviceNote.java                  # JPA entity
│   ├── dto/
│   │   ├── CreateNoteRequest.java           # Request body DTO
│   │   ├── NoteResponse.java                # Response DTO
│   │   └── ErrorResponse.java              # Error response DTO
│   └── exception/
│       ├── GlobalExceptionHandler.java      # Centralised error handling
│       ├── MissingHeaderException.java
│       └── ValidationException.java
├── src/main/resources/
│   ├── application.properties               # Config (update DB credentials here)
│   └── db/changelog/
│       ├── db.changelog-master.xml
│       └── 001-create-device-note-table.xml
└── pom.xml
```
