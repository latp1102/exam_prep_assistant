# 17. DevOps & Deployment

This document describes the checked-in local Docker Compose setup and the additional work required before a public production deployment. No public deployment URL, domain, TLS termination, or automatic deployment workflow is configured in this repository.

## 17.1. Docker Compose topology

`docker-compose.yml` runs three services on Docker Compose's default network:

1. **`db`** — MySQL 8.0, with a persistent `db-data` volume and a `mysqladmin ping` health check. Container port 3306 is published to host port `MYSQL_HOST_PORT` (default 3307).
2. **`api`** — built from the root `Dockerfile`. The multi-stage image builds with Gradle 8.12/JDK 17 and runs on Eclipse Temurin 17 JRE. It waits for the database health check and stores uploaded files in `uploads-data`. Host port defaults to 8080.
3. **`web`** — built from `frontend/Dockerfile`. The image builds the React/Vite app with Node 20 (`npm install`, `npm run build`) and serves it using Nginx 1.27 Alpine on host port 80. The mounted `nginx/nginx.conf` serves the SPA and proxies `/api/`, `/actuator/health`, `/swagger-ui/` and `/v3/api-docs` to the API.

MySQL and uploaded files persist in named Docker volumes. Compose currently defines no health checks for `api` or `web`; the API health endpoint is available at `/actuator/health`.

## 17.2. Local setup and environment

Copy `.env.example` to `.env` and set at least unique `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD`, and a random `JWT_SECRET` of 32 or more characters. Set `AI_API_KEY` for Gemini/OpenAI features; an AI key is not needed for non-AI learning flows. Set both `BOOTSTRAP_ADMIN_EMAIL` and `BOOTSTRAP_ADMIN_PASSWORD` only if an initial administrator is needed.

```bash
docker compose up -d --build
docker compose ps
```

Local endpoints:

- Web: `http://localhost`
- API health: `http://localhost/actuator/health`
- Swagger UI: `http://localhost/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost/v3/api-docs`
- Direct API port (also published): `http://localhost:8080`

Compose's example/default values are for local development only. Do not expose the database, default credentials, or development JWT secret to an untrusted network. `docker compose down -v` deletes database and upload data.

## 17.3. Test and CI commands

Backend tests use H2 with MySQL compatibility mode and do not require a separately running MySQL server:

```powershell
.\gradlew.bat test bootJar
```

Frontend:

```bash
cd frontend
npm ci
npm test
npm run build
```

The checked-in `.github/workflows/ci.yml` runs backend `gradle test bootJar` and frontend `npm install` plus `npm run build` on pushes and pull requests targeting `main` or `develop`. It does **not** currently run frontend unit tests or build/scan Docker images.

## 17.4. Production deployment checklist (not yet implemented)

Before exposing this application publicly:

1. Provision a domain and configure DNS, firewall rules, and HTTPS/TLS termination. The checked-in Nginx config listens on port 80 only; it has no TLS listener or HSTS header. Put a maintained TLS reverse proxy/load balancer in front of it, or add and test a production TLS configuration.
2. Provide strong, unique secrets and database credentials through the deployment platform's secret manager. Do not commit `.env` or real AI credentials. Restrict `CORS_ALLOWED_ORIGINS` to the deployed frontend origin.
3. Reassess the published database/API ports, network exposure, upload/storage capacity, access controls, resource limits, and logging/monitoring for the chosen host.
4. Configure and test scheduled database backups and restore procedures; the Compose file provides persistent volumes, not a backup job.
5. Configure a real AI provider key only if AI features are enabled. Verify provider/model availability, quotas, and cost controls.
6. Deploy a pinned release, run database migration and smoke tests, then verify registration/login, uploads, exams, dashboard, and recovery from service/database restarts.

No VPS/domain, production secrets, sample login, public demo URL, automatic deployment workflow, TLS certificate, or backup schedule is supplied by the repository. These are deployment prerequisites, not features currently delivered by the Compose configuration.
