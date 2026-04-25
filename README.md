# Family League - Prediction Platform Backend

## Overview
This is a Spring Boot backend for a sports prediction platform, designed for leagues like IPL 2026. It supports user registration, authentication, match and league management, predictions, scoring, leaderboards, and admin features.

---

## Features
- **User Management:** Registration, login, roles (admin, user), JWT authentication.
- **Teams & Players:** CRUD operations for teams and players (admin only).
- **Leagues & Matches:** Create leagues, schedule matches, manage real-world standings.
- **Predictions:** Users can submit predictions for match winner, toss winner, and player of the match.
- **Scoring:** Automatic calculation of points based on match results and user predictions.
- **Leaderboards:** View rankings, scores, and standings per league and match.
- **Admin Tools:** Manage teams, players, matches, results, and send notifications.
- **Swagger UI:** Interactive API documentation and testing at `/swagger-ui.html`.

---

## API Endpoints (Highlights)

### Authentication
- `POST /api/auth/register` — Register a new user
- `POST /api/auth/login` — Login and receive JWT token

### Teams & Players (Admin)
- `POST /api/admin/teams` — Create team
- `GET /api/admin/teams` — List teams
- `PUT /api/admin/teams/{id}` — Update team
- `POST /api/admin/teams/{id}/players` — Add player
- `GET /api/admin/teams/{id}/players` — List players

### Leagues & Matches
- `POST /api/admin/leagues` — Create league (admin)
- `POST /api/admin/leagues/{id}/matches` — Add match to league (admin)
- `GET /api/leagues/{leagueId}/standings` — Real team standings

### Predictions
- `POST /api/matches/{id}/prediction` — Submit prediction
- `PUT /api/matches/{id}/prediction` — Update prediction
- `GET /api/matches/{id}/prediction/me` — View my prediction
- `GET /api/matches/{id}/predictions` — View all predictions (after lock)

### Results & Scoring (Admin)
- `POST /api/admin/matches/{id}/result` — Publish match result
- `GET /api/leagues/{leagueId}/matches/{matchId}/scores` — Point breakdown per user

### Leaderboards
- `GET /api/leagues/{leagueId}/leaderboard` — Full leaderboard
- `GET /api/leagues/{leagueId}/leaderboard/me` — My rank and score

---

## Data Flow Example
1. **User registers and logs in.**
2. **User joins a league and submits predictions for matches.**
3. **Admin publishes match results.**
4. **System recalculates scores and updates leaderboards.**
5. **Users view their points and ranks.**

---

## Development & Testing
- **Run locally:**
  ```sh
  ./mvnw spring-boot:run
  ```
- **API testing:** Use Swagger UI or tools like Postman/curl.
- **Database seeding:** Use CommandLineRunner or SQL scripts for initial data (see `Ipl2026DataSeeder` example).

---

## Technologies Used
- Java 17
- Spring Boot 4
- Spring Data JPA
- Spring Security (JWT)
- Lombok
- PostgreSQL
- Swagger (springdoc-openapi)

---

## Project Structure
- `controller/` — REST API controllers
- `service/` — Business logic
- `repository/` — Data access
- `entity/` — JPA entities
- `dto/` — Request/response objects
- `exception/` — Error handling
- `config/` — Configuration classes

---

## Notes
- All admin endpoints require `ADMIN` role and JWT authentication.
- All user actions (predictions, viewing leaderboard) require authentication.
- See Swagger UI for full API documentation and try out endpoints interactively.

