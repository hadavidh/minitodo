# Mini Todo Pipeline (Spring Boot Java 21 + React + Postgres 18)

Objectif : un projet **minimaliste** pour s'entraîner à construire un pipeline CI/CD sur `git push` :

1. tests unitaires (backend + frontend)
2. tests API (intégration) (backend)
3. tests E2E Selenium WebDriver (UI)
4. build d'images Docker "prod"

## Architecture

- `backend/` : Spring Boot (API REST + Flyway + JPA)
- `frontend/` : React (Vite) avec appels `/api/*` (proxy en dev / nginx en prod)
- `docker-compose.yml` : Postgres 18 + backend + frontend
- `.github/workflows/ci.yml` : pipeline GitHub Actions

## Lancer en local (Docker)

```bash
docker compose up --build
```

- Frontend : http://localhost:3000
- Backend API : http://localhost:8080/api/todos
- Health : http://localhost:8080/actuator/health

## Lancer en local (dev sans Docker)

### DB

```bash
docker run --name pg18 -e POSTGRES_DB=minitodo -e POSTGRES_USER=minitodo -e POSTGRES_PASSWORD=minitodo -e PGDATA=/var/lib/postgresql/18/docker -p 5432:5432 -d postgres:18
```

### Backend

```bash
cd backend
mvn test
mvn spring-boot:run
```

### Frontend

```bash
cd frontend
npm install
npm run dev
```

## Tests

### Unit tests

```bash
mvn -f backend/pom.xml test
npm --prefix frontend install
npm --prefix frontend test
```

### API tests (Testcontainers + Postgres 18)

```bash
mvn -f backend/pom.xml -Papi-tests verify
```

### E2E Selenium

1) Démarre le stack (DB + backend + frontend)
2) Lance :

```bash
mvn -f backend/pom.xml -Pe2e-tests -Dapp.baseUrl=http://localhost:3000 verify
```

> En CI, la job `e2e` utilise un Chrome dans un container Selenium (`selenium/standalone-chrome`) et passe `-Dselenium.remoteUrl=...`.
