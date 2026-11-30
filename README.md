# FlowSuite - Multi-Tenant SaaS Workspace Platform

FlowSuite is a complete Java and vanilla-JavaScript workspace platform for managing
organizations, employees, projects, tasks, customers and subscriptions.

## 1. Project Introduction

FlowSuite provides each organization with a private workspace and role-aware access.
It is suitable for a final-year software engineering project and demonstrates
authentication, database relationships, REST API development, tenant isolation,
responsive UI design and reporting.

## 2. Problem Statement

Small teams often manage customers, projects and tasks in disconnected tools.
FlowSuite centralizes these activities while ensuring that users can access only
the records belonging to their organization.

## 3. Objectives

- Provide secure account registration and login.
- Separate all private data by organization.
- Manage projects, tasks and customers through CRUD APIs.
- Display team and workspace information in a responsive dashboard.
- Support MySQL and Docker deployment.
- Provide CSV reports through a Python utility.

## 4. Main Features

- JWT authentication and BCrypt password hashing
- Organization registration and settings
- Organization-scoped project, task and customer CRUD
- Dashboard statistics and subscription information
- Employee/member directory
- Search and filtering
- Responsive desktop, tablet and mobile interface
- Swagger/OpenAPI documentation
- MySQL schema and seed scripts
- Python CSV reporting

## 5. Technology Stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 3.3 |
| Security | Spring Security, JWT, BCrypt |
| Database | MySQL 8.4; H2 for local development/tests |
| Frontend | HTML5, CSS3, Vanilla JavaScript |
| Reports | Python 3, pandas, mysql-connector-python |
| Build | Maven |
| Deployment | Docker Compose, Nginx |

## 6. System Architecture

The browser communicates with the Spring Boot REST API. Spring Security validates
JWT tokens, and `TenantContext` carries the organization ID for every request.
Repositories filter records by organization ID. JPA entities persist data in MySQL.

```text
Browser / Nginx
      |
      v
Spring Boot REST API
      |
      v
MySQL 8.4

Python Reports -> MySQL -> CSV files
```

Additional detail is available in:

- `documentation/architecture.md`
- `documentation/database-design.md`

## 7. Database Design

The main tables are `organizations`, `users`, `memberships`, `plans`,
`subscriptions`, `projects`, `tasks`, `customers` and `audit_logs`.
Projects, tasks and customers contain an organization foreign key.
Memberships connect users to organizations. The unique membership constraint
prevents duplicate organization membership.

Initialize the database with:

```sql
SOURCE database/schema.sql;
SOURCE database/seed.sql;
```

## 8. Prerequisites

- Java 21
- Maven 3.9+
- Python 3.10+
- MySQL 8.4 or Docker Desktop

## 9. Local Development

### Option A: H2 local API

The default configuration uses H2 and requires no external database.

```powershell
cd backend/flowsuite-api
mvn spring-boot:run
```

In another terminal:

```powershell
cd frontend
python -m http.server 3000
```

Open `http://localhost:3000/index.html`.

### Option B: MySQL

Copy `.env.example` to `.env` and replace development values.
Do not commit `.env`.

PowerShell:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3307/flowsuite_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USER="flowsuite"
$env:DB_PASSWORD="change-me"
$env:DB_DRIVER="com.mysql.cj.jdbc.Driver"
$env:JWT_SECRET="replace-with-a-long-random-development-secret"

cd backend/flowsuite-api
mvn spring-boot:run
```

## 10. Docker

Docker Compose includes a MySQL health check and waits for MySQL to become healthy
before starting the API.

```powershell
docker compose up --build
```

Services:

- Frontend: `http://localhost:3000`
- API: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui/index.html`
- MySQL: port `3307`

Stop and remove containers:

```powershell
docker compose down
```

## 11. API Endpoints

All private endpoints require `Authorization: Bearer <JWT>`.

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/auth/register` | Create a workspace and owner |
| POST | `/api/auth/login` | Authenticate and return JWT |
| POST | `/api/auth/logout` | Logout acknowledgement |
| GET | `/api/dashboard` | Organization dashboard statistics |
| GET/PUT | `/api/organization` | Read/update organization |
| GET/POST | `/api/projects` | List/create projects |
| PUT/DELETE | `/api/projects/{id}` | Update/delete a project |
| GET/POST | `/api/tasks` | List/create tasks |
| PUT/DELETE | `/api/tasks/{id}` | Update/delete a task |
| GET/POST | `/api/customers` | List/create customers |
| PUT/DELETE | `/api/customers/{id}` | Update/delete a customer |
| GET | `/api/employees` | List organization members |
| GET | `/api/subscriptions/current` | Current subscription |
| GET | `/api/subscriptions/plans` | Available plans |
| POST | `/api/subscriptions/change/{planName}` | Change the plan |

Successful responses use:

```json
{
  "success": true,
  "data": {},
  "message": null
}
```

## 12. Testing

Run backend tests:

```powershell
mvn -f backend/flowsuite-api/pom.xml test
```

Build the executable JAR:

```powershell
mvn -f backend/flowsuite-api/pom.xml package -DskipTests
```

Run the JAR:

```powershell
java -jar backend/flowsuite-api/target/flowsuite-api-1.0.0.jar
```

The integration tests cover registration, invalid login and cross-organization
project update rejection.

## 13. Python Reports

```powershell
cd python-scripts/reports
python -m pip install -r requirements.txt

$env:DB_HOST="127.0.0.1"
$env:DB_PORT="3307"
$env:DB_NAME="flowsuite_db"
$env:DB_USER="flowsuite"
$env:DB_PASSWORD="change-me"
$env:REPORT_OUTPUT_DIR="."

python generate_reports.py
```

The script creates `projects_report.csv`, `tasks_report.csv` and
`customers_report.csv`. Database credentials are read only from environment
variables.

## 14. Security Notes

- Passwords are hashed with BCrypt.
- JWT secrets must be set to a strong environment-provided value in production.
- Private records are filtered and verified by organization context.
- Password hashes are excluded from JSON serialization.
- Do not place Stripe, SMTP or database secrets in frontend JavaScript.

## 15. External Services

Stripe and SMTP integrations are not active. Billing is represented through
database plans and subscriptions only. Reset-password pages are demonstration
screens until an SMTP provider is configured. Add credentials as server-side
environment variables if these features are implemented.

## 16. Limitations and Future Scope

- No invitation or team-user creation workflow is implemented.
- Billing changes are local subscription records, not Stripe charges.
- Password reset is UI-only until SMTP delivery is configured.
- Audit log UI is not exposed through a dedicated frontend page.
- Future work: refresh tokens, audit-log UI, email invitations, payment integration,
  role-based permissions and automated browser tests.
