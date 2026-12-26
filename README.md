# Event Management API

REST API for managing and booking events, with dashboard statistics and revenue analytics. A plain HTML and JavaScript frontend is in `events-frontend/`.

## Tech stack

Java 21, Spring Boot, Spring Data JPA, Bean Validation, MySQL

## API

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/events` | List events, with paging |
| GET | `/api/events/{id}` | Get one event |
| POST | `/api/events` | Create an event |
| PUT | `/api/events/{id}` | Update an event |
| DELETE | `/api/events/{id}` | Delete an event |
| POST | `/api/events/{id}/book` | Book an event |
| GET | `/api/events/dashboard/stats` | Dashboard statistics |
| GET | `/api/events/dashboard/revenue` | Revenue analytics |

## Run locally

1. Create a MySQL database named `event_management_db`.
2. Set your database username and password in `src/main/resources/application.properties`.
3. Start the API:

```bash
./mvnw spring-boot:run
```

4. Open `events-frontend/index.html` in a browser. It calls `http://localhost:8080/api/events`.

## Structure

`controller` → `service` → `repository`, with DTOs for requests and a global exception handler for errors.
