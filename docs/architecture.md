# HookRelay — High-Level System Design

## 1. Architecture Overview

HookRelay follows a modular monolith architecture, with a React frontend, Spring Boot backend and MySQL database.

The system is designed to support reliable asynchronous webhook delivery while maintaining clear business module boundaries.

## 2. Architecture Components

- React management dashboard
- Spring Boot REST API
- Authentication and authorization layer
- Project management module
- API key management module
- Webhook endpoint and subscription module
- Event ingestion module
- Persistent delivery queue
- Delivery worker pool
- Retry scheduler
- Monitoring module
- MySQL relational database

## 3. Module Responsibilities

| Module | Responsibility |
|---|---|
| Auth | User identity and authentication |
| Project | Project ownership and management |
| API Key | Producer authentication |
| Endpoint | Destination and subscription management |
| Event | Event ingestion and idempotency |
| Delivery | Queue processing, retries and webhook delivery |
| Monitoring | Delivery history, metrics and operational visibility |

Modules communicate through defined service interfaces. Cross-module business logic should not directly access another module's repository.

## 4. Event Ingestion Flow

1. Producer submits an event with its project API key and idempotency key.
2. System authenticates the producer and validates the payload.
3. System checks event uniqueness within the project.
4. Matching active subscriptions are identified.
5. Event and delivery records are persisted within one transaction.
6. Transaction is committed.
7. API returns HTTP 202 Accepted.
8. Background workers process eligible delivery records.

Events without matching subscriptions remain stored with zero deliveries.

## 5. Persistent Queue and Concurrency

MySQL stores delivery records as a persistent work queue.

Workers claim eligible records using short database transactions and concurrency controls.

Each claim receives an expiry time and unique ownership token. Completion updates must verify claim ownership.

External HTTP calls execute outside database transactions.

Expired claims are recovered and unfinished work is rescheduled, subject to retry limits.

Worker concurrency and queue batch sizes shall be bounded and configurable.

## 6. Delivery Lifecycle

- PENDING: Awaiting processing.
- PROCESSING: Claimed by a worker.
- DELIVERED: Successfully delivered.
- RETRY_SCHEDULED: Awaiting retry.
- FAILED: Terminal failure for the current delivery cycle.
- CANCELLED: Work cancelled before dispatch.

Each delivery attempt is recorded separately.

Manual replay starts another delivery cycle while retaining historical attempts.

## 7. Retry Strategy

The delivery engine uses configurable exponential backoff with jitter.

The initial default retry delays are 30, 60, 120 and 240 seconds, with a maximum of five attempts including the initial attempt.

Network failures, timeouts, HTTP 408, HTTP 429 and HTTP 5xx responses are retryable. Valid Retry-After instructions may influence scheduling within configured limits.

Other HTTP 4xx responses and redirects are treated as terminal failures.

## 8. Idempotency and Reliability

Event ingestion uses a project-scoped unique idempotency key.

Repeating an identical request with the same key returns the existing event reference. Reusing the key for a different request returns a conflict response.

Events and delivery records are persisted atomically.

The system supports at-least-once delivery with bounded retries. Successful delivery cannot be guaranteed when a destination remains unavailable.

Consumers should use a stable delivery identifier to deduplicate requests.

## 9. Security Architecture

- JWT authentication for dashboard users.
- Project API keys for producer applications.
- Secure password hashing.
- Hash raw API keys before storage.
- Protect recoverable webhook signing secrets through encryption and restricted access.
- Sign outgoing webhook requests using HMAC-SHA256 with a timestamp and delivery identifier.
- Validate project ownership for protected resources.
- Enforce payload and response size limits.
- Protect outbound requests against SSRF, DNS rebinding and redirects.
- Restrict production outbound destinations to validated public HTTPS endpoints.
- Exclude credentials and sensitive payloads from application logs.

## 10. Observability

- Structured application logs
- Event and delivery identifiers
- Delivery success and failure metrics
- Queue depth
- Retry counts
- HTTP response latency
- Spring Boot Actuator health checks

## 11. Deployment Architecture

The MVP consists of a React frontend, Spring Boot backend and MySQL database.

Docker is used for containerized deployment.

GitHub Actions executes automated builds, tests and deployment workflows once hosting infrastructure is available.

## 12. Architecture Decisions

| Decision | Reason |
|---|---|
| Modular monolith | Reduce operational complexity while maintaining module boundaries |
| MySQL persistent queue | Support durable work processing without introducing a broker initially |
| Asynchronous processing | Decouple API response time from external service latency |
| At-least-once semantics | Handle uncertain delivery outcomes realistically |
| React dashboard | Provide a centralized management interface |
| Monorepo | Simplify coordinated full-stack development |
| GitHub Actions | Automate engineering verification and deployment |

## 13. Future Evolution

The architecture may evolve to incorporate Apache Kafka, Redis, independently deployed delivery workers, distributed tracing and horizontal scaling after the MVP.

Migration decisions will be based on measured system requirements.

## 14. Document Status


Version: 1.0

Status: Proposed architecture baseline

## 15. System Architecture Diagram

```mermaid
flowchart TD
    R[React Dashboard] --> A[Spring Boot REST API]
    P[Producer Application] --> A

    subgraph Backend
        A --> S[Authentication]
        S --> M[Project and Endpoint Management]
        S --> E[Event Ingestion]
        E --> Q[Persistent Delivery Queue]
        Q --> W[Delivery Workers]
        W --> T[Retry Scheduler]
        T --> Q
    end

    M --> DB[(MySQL)]
    Q --> DB
    DB --> Q
    W --> C[Consumer Applications]
    W --> L[Delivery History]
    L --> DB
```