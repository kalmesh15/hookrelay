# HookRelay — Database Design

## 1. Overview

HookRelay uses MySQL with InnoDB and a relational database architecture to maintain data integrity, persistent event storage and reliable asynchronous delivery.

Database migrations will be managed using Flyway.

## 2. Database Conventions

- Database name: hookrelay
- Table and column names: snake_case
- Primary keys: BIGINT AUTO_INCREMENT
- Foreign keys: BIGINT
- Timestamp type: DATETIME(6), stored in UTC
- Character encoding: utf8mb4
- Status values: VARCHAR with controlled application values and database constraints
- Idempotency keys and event types: case-sensitive comparison
- Mandatory attributes and foreign keys: NOT NULL unless explicitly optional

## 3. Entity Definitions

### 3.1 Users

Stores registered developer accounts.

Columns: id, full_name, email, password_hash, status, created_at, updated_at.

Constraints: Primary key on id; unique normalized email.

### 3.2 Projects

Stores developer application workspaces.

Columns: id, user_id, name, description, status, created_at, updated_at.

Relationship: users.id → projects.user_id.

### 3.3 API Keys

Stores producer authentication credentials.

Columns: id, project_id, name, key_identifier, key_hash, status, created_at, last_used_at, revoked_at.

Constraints: Unique key_identifier.

Relationship: projects.id → api_keys.project_id.

Raw API key secrets must not be persisted.

### 3.4 Webhook Endpoints

Stores webhook destinations and protected signing secrets.

Columns: id, project_id, name, url, secret_ciphertext, status, created_at, updated_at.

Relationships: projects.id → webhook_endpoints.project_id.

Endpoint destination URLs remain immutable in the MVP. Changing a destination requires registering a new endpoint and disabling the old one.

### 3.5 Endpoint Subscriptions

Stores event type subscriptions for webhook endpoints.

Columns: id, endpoint_id, event_type, created_at.

Constraints: UNIQUE(endpoint_id, event_type).

Relationship: webhook_endpoints.id → endpoint_subscriptions.endpoint_id.

### 3.6 Events

Stores published business events.

Columns: id, project_id, event_type, payload, idempotency_key, request_hash, created_at.

Payload type: JSON.

Constraints: UNIQUE(project_id, idempotency_key).

Relationship: projects.id → events.project_id.

The request hash identifies conflicting reuse of an idempotency key. Request fingerprinting rules will be defined during API implementation.

### 3.7 Deliveries

Stores persistent webhook delivery jobs.

Columns: id, project_id, event_id, endpoint_id, status, cycle_number, attempt_count, max_attempts, next_attempt_at, claim_token, lease_expires_at, delivered_at, created_at, updated_at.

Constraints:

- UNIQUE(event_id, endpoint_id)
- Non-negative attempt_count
- Positive cycle_number and max_attempts
- Composite foreign keys enforce matching project ownership for events and endpoints

The status and next_attempt_at columns determine job eligibility for processing.

Claim tokens and leases support concurrent workers and interrupted work recovery.

### 3.8 Delivery Attempts

Stores historical HTTP delivery attempts.

Columns: id, delivery_id, cycle_number, attempt_number, outcome, http_status_code, duration_ms, error_message, started_at, completed_at.

Constraints: UNIQUE(delivery_id, cycle_number, attempt_number).

Relationship: deliveries.id → delivery_attempts.delivery_id.

An attempt record is created when work is claimed. Its outcome is updated after the request completes. Interrupted attempts with uncertain results are recorded as UNKNOWN.

## 4. Entity Relationships

- User → Projects: One-to-Many
- Project → API Keys: One-to-Many
- Project → Webhook Endpoints: One-to-Many
- Project → Events: One-to-Many
- Webhook Endpoint → Subscriptions: One-to-Many
- Webhook Endpoint → Deliveries: One-to-Many
- Event → Deliveries: One-to-Many
- Delivery → Delivery Attempts: One-to-Many

## 5. Delivery Status Values

- PENDING
- PROCESSING
- DELIVERED
- RETRY_SCHEDULED
- FAILED
- CANCELLED

## 6. Attempt Outcome Values

- IN_PROGRESS
- SUCCESS
- RETRYABLE_FAILURE
- PERMANENT_FAILURE
- UNKNOWN

## 7. Indexing Strategy

| Table | Index |
|---|---|
| users | UNIQUE(email) |
| projects | INDEX(user_id) |
| api_keys | UNIQUE(key_identifier) |
| api_keys | INDEX(project_id) |
| webhook_endpoints | INDEX(project_id, status) |
| endpoint_subscriptions | UNIQUE(endpoint_id, event_type) |
| events | UNIQUE(project_id, idempotency_key) |
| events | INDEX(project_id, created_at, id) |
| deliveries | UNIQUE(event_id, endpoint_id) |
| deliveries | INDEX(status, next_attempt_at, id) |
| deliveries | INDEX(status, lease_expires_at) |
| deliveries | INDEX(project_id, created_at, id) |
| delivery_attempts | UNIQUE(delivery_id, cycle_number, attempt_number) |

Additional indexes required by foreign keys will be included in the physical schema.

## 8. Transaction Management

Event ingestion shall persist the event and associated initial deliveries in a single database transaction.

Delivery claiming shall use a short transaction to claim work, update the delivery state and create an attempt record.

External HTTP calls shall occur outside database transactions.

Delivery completion shall update the attempt record and delivery status within another transaction, verifying ownership of the claim.

Expired claims shall be recovered subject to the configured retry limit.

## 9. Data Integrity

- Enforce foreign key relationships.
- Enforce mandatory fields.
- Prevent duplicate idempotency keys within a project.
- Prevent duplicate deliveries for the same event and endpoint.
- Prevent duplicate attempt numbers within the same delivery cycle.
- Enforce consistent project ownership across deliveries.
- Preserve historical attempts after manual replay.
- Avoid destructive cascading deletion of event history.

## 10. Database Migration Strategy

Flyway will manage incremental SQL migrations.

Schema changes shall be version controlled.

Applied migrations must not be edited. Subsequent changes require new migrations.

Hibernate schema validation will be used after database initialization.

## 11. Data Security

- Store password hashes instead of raw passwords.
- Store protected API key verifiers.
- Encrypt recoverable webhook signing secrets.
- Restrict database credentials using application configuration.
- Exclude sensitive data from logs.
- Enforce project ownership in application-level authorization.

## 12. Future Considerations

- Event retention and archival policies
- Table partitioning
- Database read replicas
- Advanced query optimization
- Message broker integration
- Independent delivery worker scaling

## 13. Document Status

Version: 1.0

Status: Proposed database design baseline

## 14. Entity Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ PROJECTS : owns
    PROJECTS ||--o{ API_KEYS : contains
    PROJECTS ||--o{ WEBHOOK_ENDPOINTS : configures
    PROJECTS ||--o{ EVENTS : publishes
    WEBHOOK_ENDPOINTS ||--o{ ENDPOINT_SUBSCRIPTIONS : subscribes
    EVENTS ||--o{ DELIVERIES : generates
    WEBHOOK_ENDPOINTS ||--o{ DELIVERIES : receives
    DELIVERIES ||--o{ DELIVERY_ATTEMPTS : records
```