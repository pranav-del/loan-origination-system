# Loan Origination System

A Spring Boot backend that processes loan applications concurrently, supports agent-manager review hierarchies, and sends mock notifications.

## Tech Stack

- **Java 17** + **Spring Boot 3.2**
- **MySQL 8** (runtime) / **H2** (tests)
- **Spring Data JPA** (Hibernate)
- **Lombok** (boilerplate reduction)

## Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.0+

## Setup & Run

### 1. Create the database

```sql
CREATE DATABASE loan_db;
```

### 2. Update credentials (if needed)

Edit `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/loan_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
    username: root
    password: root
```

### 3. Build and run

```bash
cd loan-origination-system
mvn clean install
mvn spring-boot:run
```

The app starts on `http://localhost:8080`. Tables are auto-created via `schema.sql` and seed agents are loaded from `data.sql`.

### 4. Run tests

```bash
mvn test
```

Tests use an in-memory H2 database — no MySQL needed.

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/loans` | Submit a new loan application |
| GET | `/api/v1/loans?status={s}&page={n}&size={m}` | Fetch loans by status (paginated) |
| GET | `/api/v1/loans/status-count` | Real-time count of loans per status |
| PUT | `/api/v1/agents/{agentId}/loans/{loanId}/decision` | Agent approves/rejects a loan |
| GET | `/api/v1/customers/top` | Top 3 customers by approved loans |

## How It Works

### Loan Submission
POST a loan → status becomes `APPLIED` → background processor picks it up.

### Automated Processing (Multithreaded)
A scheduled job runs every 10 seconds, picks up `APPLIED` loans, and submits them to a thread pool (5 threads). Each thread:
1. Simulates a 2-5 second system check delay
2. Applies rules:
   - Loan > 5 lakh or BUSINESS type → `UNDER_REVIEW`
   - Otherwise → 70% chance `APPROVED_BY_SYSTEM`, 30% `REJECTED_BY_SYSTEM`

### Thread Safety
- **Application level:** `ConcurrentHashMap` prevents the same loan from being submitted to the pool twice.
- **Database level:** `SELECT ... FOR UPDATE` (pessimistic lock) ensures only one thread can decide a loan's fate.

### Agent Review
If a loan goes to `UNDER_REVIEW`:
- Auto-assigned to the first available agent
- Push notification sent to the agent and their manager
- Agent can then APPROVE or REJECT via the decision endpoint

### Notifications (Mocked)
`NotificationService` is an interface with a mock implementation that logs and persists to DB. Swap it for a real SMS/push gateway later without changing any business logic.

## Database Schema

```
agents (agent_id PK, name, manager_id FK→agents, is_available)
loans  (loan_id PK, customer_name, customer_phone, loan_amount, loan_type, application_status, assigned_agent_id FK→agents)
notifications (id PK, type, recipient, message, loan_id FK→loans)
```

Self-referencing `agents.manager_id` supports the full agent-manager hierarchy.

## Project Structure

```
com.los/
├── config/           ThreadPool configuration
├── controller/       REST endpoints (Loan, Agent, Customer)
├── exception/        Global error handling
├── model/
│   ├── dto/          Request/Response objects
│   ├── entity/       JPA entities
│   └── enums/        LoanType, LoanStatus, NotificationType
├── repository/       Spring Data JPA repositories
└── service/
    ├── notification/  NotificationService interface + mock
    ├── LoanService              CRUD + queries
    ├── AgentService             Assignment + decisions
    ├── LoanDecisionService      Rule engine (transactional)
    └── LoanProcessorService     Scheduler + thread pool
```

## Postman Collection

Import `postman/LOS_API_Collection.json` into Postman for ready-to-use requests with success and failure test cases.
