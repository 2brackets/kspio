<div align="center">
  <img src="web/src/assets/logo.png" alt="Kspio Logo" width="200">
</div>

[![Testing](https://github.com/2brackets/kspio/actions/workflows/ci.yml/badge.svg)](https://github.com/2brackets/kspio/actions/workflows/ci.yml)

# Kspio

A self-hosted user-management application built with React, Spring Boot and PostgreSQL.

## Features

- 🔑 Local sign-in with user and admin roles
- 👥 Admin tools to create, search, update and delete users
- 👤 Profile management for names, email addresses and passwords
- 🛡️ Self-hosted with PostgreSQL storage
- 🎨 Responsive React interface

## Architecture

- **Frontend:** React + TypeScript + Vite + Tailwind CSS
- **Backend:** Java Spring Boot
- **Database:** PostgreSQL
- **Containerization:** Docker & Docker Compose

## Prerequisites

- Docker & Docker Compose
- Node.js 20+ (for local development)
- Java 21+ (for local development)
- Maven 3.9+ (for local development)

## Quick Start

### Using Docker Compose (Recommended)

Copy the example environment file and replace the sample passwords before starting:

```bash
cp .env.example .env

# Start all services
docker compose --env-file .env -f deploy/docker/compose.dev.yaml up -d

# View logs
docker compose --env-file .env -f deploy/docker/compose.dev.yaml logs -f

# Stop services
docker compose --env-file .env -f deploy/docker/compose.dev.yaml down
```

Or use the alias:
```bash
alias docker-dev='docker compose --env-file .env -f deploy/docker/compose.dev.yaml'
docker-dev up -d
```

### Local Development

Start PostgreSQL first using the database service from the development Compose file:

```bash
docker compose --env-file .env -f deploy/docker/compose.dev.yaml up -d db
```

Run the web app in one terminal:

```bash
cd web
npm ci
npm run dev
```

Run the backend in another terminal from the project root. Export the environment variables from `.env` before starting it:

```bash
set -a
. ./.env
set +a
cd core
mvn spring-boot:run
```

## Testing and Linting

Run web checks from the `web` directory:
```bash
npm test
npm run lint
npx prettier --check .
```

Core tests require PostgreSQL on `localhost:5432`. Start the Compose database and export the environment variables from `.env` as shown above, then run from the `core` directory:

```bash
mvn test
mvn checkstyle:check
```

## Project Structure

```text
kspio/
├── .github/workflows/ # GitHub Actions
├── core/              # Spring Boot backend and Flyway migrations
├── deploy/docker/     # Docker Compose configuration
├── web/               # React frontend
├── .env.example       # Environment variable template
└── Dockerfile         # Multi-stage build
```

## CI/CD

The **Testing** GitHub Actions workflow runs on pushes and pull requests to `main` and `develop`. It runs ESLint, Prettier and Checkstyle first, then runs Core and Web tests in parallel. The Core job starts a PostgreSQL 17 service for its tests.

## Environment Variables

Copy `.env.example` to `.env` in the project root and replace the sample passwords:

```env
DB_USERNAME=kspio
DB_PASSWORD=password123
DB_PORT=5432

AUTH_MODE=local          # local | keycloak | open
ADMIN_USER_EMAIL=your@email.com
ADMIN_USER_PASSWORD=your_password
```

## Contributing

Pull requests are welcome! Please ensure:
- Code passes linting
- Tests pass
- Commits follow conventional commits

## License

See [LICENSE](LICENSE) file for details.

## Authors

- **2brackets** - Initial work and maintenance

---

Made with ❤️ by [2brackets](https://2brackets.com)

<div align="center">
  <img src="web/src/assets/2brackets.png" alt="2brackets" width="100">
</div>
