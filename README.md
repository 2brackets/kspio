<div align="center">
  <img src="web/src/assets/logo.png" alt="Kspio Logo" width="200">
</div>

![Lint](https://github.com/2brackets/kspio/actions/workflows/lint.yml/badge.svg)
![Test](https://github.com/2brackets/kspio/actions/workflows/test-core.yml/badge.svg)

# Kspio

A self-hosted platform for securely sharing secrets, passwords and sensitive information. End-to-end encrypted, with one-time links and automatic expiration. Built for privacy, simplicity and control.

## 🚀 Features

- 🔐 End-to-end encrypted secret sharing
- 🔗 One-time links with automatic expiration
- 🛡️ Self-hosted for complete control
- 🎨 Modern, responsive UI
- 🔑 Secure authentication
- 👥 Multi-user support with admin panel

## 🏗️ Architecture

- **Frontend:** React + TypeScript + Vite + Tailwind CSS
- **Backend:** Java Spring Boot
- **Database:** PostgreSQL
- **Containerization:** Docker & Docker Compose

## 📋 Prerequisites

- Docker & Docker Compose
- Node.js 20+ (for local development)
- Java 21+ (for local development)
- Maven 3.9+ (for local development)

## 🚀 Quick Start

### Using Docker Compose (Recommended)

```bash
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

```bash
# Install dependencies
cd web && npm install
cd ../core && mvn clean install

# Run web dev server
cd web && npm run dev

# Run core (requires PostgreSQL)
cd core && mvn spring-boot:run
```

## 🧪 Testing & Linting

```bash
# Lint code
cd web && npm run lint
cd core && mvn checkstyle:check

# Run tests
cd core && mvn test
```

## 📁 Project Structure

```
kspio/
├── web/              # Frontend (React + Vite)
├── core/             # Backend (Spring Boot)
├── database/         # Database migrations
├── cli/              # CLI tools
├── deploy/docker/    # Docker Compose configs
├── env/              # Environment variables
├── .github/workflows # CI/CD pipelines
└── Dockerfile        # Multi-stage build
```

## 🔄 CI/CD

This project uses GitHub Actions for automated testing and linting:

- **Lint Workflow** - Runs ESLint and Maven checkstyle
- **Test Workflow** - Runs unit tests (triggered after lint passes)

## 📝 Environment Variables

Create a `.env` file in the root directory:

```env
DB_USERNAME=kspio
DB_PASSWORD=password123
DB_PORT=5432

AUTH_MODE=local          # local | keycloak | open
ADMIN_USER_EMAIL=your@email.com
ADMIN_USER_PASSWORD=your_password
```

## 🤝 Contributing

Pull requests are welcome! Please ensure:
- Code passes linting
- Tests pass
- Commits follow conventional commits

## 📄 License

See [LICENSE](LICENSE) file for details.

## 👥 Authors

- **2brackets** - Initial work and maintenance

---

Made with ❤️ by [2brackets](https://2brackets.com)

<div align="center">
  <img src="web/src/assets/2brackets.png" alt="2brackets" width="100">
</div>
