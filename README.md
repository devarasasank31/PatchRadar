# PatchRadar

**AI-Assisted Pull Request Risk Analyzer**

PatchRadar analyses GitHub pull requests, identifies potentially affected components,
detects risky changes and recommends tests before a pull request is merged.

> This README is expanded in the documentation phase. See [PROJECT_STATUS.md](PROJECT_STATUS.md)
> for the live build status.

## Repository layout

```text
PatchRadar/
├── backend/     Spring Boot 3 (Java 21) analysis engine
├── frontend/    React + Vite + TypeScript dashboard
├── docs/         Architecture and design documentation
└── docker-compose.yml
```

## Quick start

```bash
docker compose up -d db
cd backend && ./mvnw spring-boot:run
cd frontend && npm install && npm run dev
```
