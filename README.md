# HookRelay

A reliable webhook delivery and event management platform built using Java, Spring Boot, React and MySQL.

## Overview

HookRelay simplifies communication between applications by providing persistent event storage, asynchronous webhook delivery, automated retries, idempotency and delivery monitoring.

## Planned Features

- User authentication and authorization
- Project and API key management
- Webhook endpoint configuration
- Event type subscriptions
- Asynchronous event processing
- Persistent delivery queue
- Automated retry mechanism
- Idempotent event publishing
- Webhook request signing
- Delivery history and manual replay
- React monitoring dashboard

## Technology Stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot |
| Frontend | React, Vite |
| Database | MySQL |
| Database migrations | Flyway |
| Security | Spring Security |
| Testing | JUnit, Mockito, Testcontainers |
| Containerization | Docker |
| CI/CD | GitHub Actions |

## Architecture

HookRelay follows a modular monolith architecture designed for maintainability and future scalability.

## Project Structure

- backend/ — Spring Boot application
- frontend/ — React application
- docs/ — Engineering documentation
- .github/ — GitHub Actions workflows

## Documentation

- [Software Requirements Specification](docs/requirements.md)
- [High-Level System Design](docs/architecture.md)
- [Database Design](docs/database-design.md)

## Engineering Practices

- Agile development
- GitHub Issues and Projects
- Feature branches
- Pull request workflow
- Conventional commits
- Automated testing
- Continuous integration

## Project Status

Currently under active development.

Sprint 0: Engineering foundation and application initialization.

## Author

Kalmesh Mallappa Dyamannavar

## License

MIT License