# 🎓 Multi-College Management System

A production-grade, full-stack **SaaS platform** for managing multiple colleges from a single centralized dashboard — built with **Spring Boot 3 + React (Vite)**.

Manage Colleges, Departments, Students, Faculty, Courses, Attendance, and Results, with rich analytics, charts, and a polished enterprise UI supporting dark/light mode.

---

## 📐 Architecture

```
college-mgmt-system/
├── backend/                 # Spring Boot 3 REST API (Java 17)
│   ├── pom.xml
│   └── src/main/java/com/collegems/
│       ├── controller/       # REST controllers
│       ├── service/          # Service interfaces
│       │   └── impl/         # Service implementations
│       ├── repository/       # Spring Data JPA repositories
│       ├── entity/           # JPA entities
│       ├── dto/
│       │   ├── request/      # Inbound request DTOs (validated)
│       │   └── response/     # Outbound response DTOs
│       ├── mapper/           # MapStruct entity <-> DTO mappers
│       ├── exception/        # Custom exceptions + global handler
│       ├── config/           # CORS, OpenAPI, JPA Auditing config
│       └── util/             # Pagination & statistics helpers
├── frontend/                 # React 18 + Vite SPA
│   └── src/
│       ├── components/
│       │   ├── layout/       # Sidebar, Header, AppLayout
│       │   ├── common/       # Modal, Loader, Pagination, etc.
│       │   ├── charts/       # Chart.js wrappers
│       │   ├── forms/        # Entity create/edit forms
│       │   └── tables/       # DataTable, RecentActivityList
│       ├── pages/             # Route-level pages
│       ├── services/          # Axios API clients
│       ├── hooks/             # useFetch, useDebounce, useColleges
│       ├── context/            # ThemeContext (dark/light mode)
│       ├── utils/              # Formatters, validation
│       └── styles/             # CSS design system
└── database/
    ├── 00_create_database.sql
    ├── 01_schema.sql        # DDL: tables, constraints, indexes
    └── 02_seed_data.sql     # Sample data (4 colleges, 11 depts, etc.)
```

### Tech Stack

| Layer       | Technology                                                            |
|-------------|------------------------------------------------------------------------|
| Backend     | Java 17, Spring Boot 3.3, Spring Data JPA, Hibernate, Lombok, MapStruct |
| Database    | PostgreSQL 14+                                                          |
| API Docs    | springdoc-openapi (Swagger UI)                                         |
| Frontend    | React 18, Vite 5, React Router 6, Axios, Chart.js, react-hot-toast     |
| Styling     | Hand-rolled CSS design system (CSS variables, no framework lock-in)    |

---

## ✅ Prerequisites

- **Java 17+** (`java -version`)
- **Maven 3.8+** (`mvn -version`)
- **Node.js 18+** and **npm 9+** (`node -v`, `npm -v`)
- **PostgreSQL 14+** running locally or accessible remotely

---

## 1️⃣ Database Setup

```bash
cd database

# 1. Create the database + dedicated role (run as the postgres superuser)
psql -U postgres -f 00_create_database.sql

# 2. Create schema: tables, constraints, indexes, triggers
psql -U college_admin -d college_management_db -f 01_schema.sql

# 3. Load sample seed data (4 colleges, departments, students, faculty, courses, attendance, results)
psql -U college_admin -d college_management_db -f 02_seed_data.sql
```

> Default credentials created by `00_create_database.sql`: user `college_admin` / password `college_admin_pass`, database `college_management_db`. Change these for any non-local environment.

**Alternative:** If you prefer Hibernate to generate the schema automatically, skip `01_schema.sql` and set `DDL_AUTO=update` (see below) — Hibernate will create matching tables on first boot. You can still run `02_seed_data.sql` afterward to populate sample data.

---

## 2️⃣ Backend Setup (Spring Boot)

```bash
cd backend

# Configure environment variables
export DB_HOST=localhost
export DB_PORT=5432
export DB_NAME=college_management_db
export DB_USERNAME=college_admin
export DB_PASSWORD=college_admin_pass
export DDL_AUTO=validate        # use 'update' if you skipped 01_schema.sql
export CORS_ALLOWED_ORIGINS=http://localhost:5173

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run

# OR run the packaged jar
java -jar target/college-management-system.jar
```

The API will be available at: **`http://localhost:8080/api`**

### Verify it's running

```bash
curl http://localhost:8080/api/actuator/health
# {"status":"UP"}
```

### 📘 Swagger / OpenAPI Documentation

Once the backend is running, open:

```
http://localhost:8080/api/swagger-ui/index.html
```

Raw OpenAPI JSON spec is available at `http://localhost:8080/api/v3/api-docs`.

---

## 3️⃣ Frontend Setup (React + Vite)

```bash
cd frontend

# Install dependencies
npm install

# Configure the API base URL
cp .env.example .env
# Edit .env if your backend runs on a different host/port:
# VITE_API_BASE_URL=http://localhost:8080/api

# Start the dev server
npm run dev
```

The app will be available at: **`http://localhost:5173`**

### Production build

```bash
npm run build      # outputs to frontend/dist
npm run preview    # preview the production build locally
```

Deploy the contents of `frontend/dist` to any static host (Nginx, Vercel, Netlify, S3 + CloudFront, etc.), and point `VITE_API_BASE_URL` at your deployed backend.

---

## 🔌 REST API Reference

All endpoints are prefixed with `/api` and return a consistent envelope:

```json
{
  "success": true,
  "message": "Request successful",
  "data": { },
  "timestamp": "2026-06-20T10:15:30"
}
```

### Colleges

| Method | Endpoint                          | Description                                  |
|--------|------------------------------------|-----------------------------------------------|
| GET    | `/colleges`                        | List colleges (search, status, pagination)    |
| GET    | `/colleges/{id}`                   | Get a single college                          |
| POST   | `/colleges`                        | Create a college                              |
| PUT    | `/colleges/{id}`                   | Update a college                              |
| DELETE | `/colleges/{id}`                   | Delete a college                              |
| GET    | `/colleges/{id}/dashboard`         | Full analytics dashboard for one college      |
| GET    | `/colleges/{id}/students`          | Students belonging to this college            |
| GET    | `/colleges/{id}/faculty`           | Faculty belonging to this college             |
| GET    | `/colleges/{id}/departments`       | Departments belonging to this college         |
| GET    | `/colleges/{id}/courses`           | Courses offered by this college               |

### Departments / Students / Faculty / Courses / Attendance / Results

Each resource exposes standard CRUD:

```
GET    /{resource}/{id}
POST   /{resource}
PUT    /{resource}/{id}
DELETE /{resource}/{id}
```

Plus list endpoints with pagination/filtering:

```
GET /students?search=&status=&page=0&size=10&sortBy=id&sortDir=asc
GET /faculty?search=&status=&page=0&size=10
GET /courses?collegeId=1&departmentId=&search=&page=0&size=10
GET /attendance?collegeId=1&studentId=&courseId=&status=&page=0&size=10
GET /results?collegeId=1&studentId=&courseId=&semester=&status=&page=0&size=10
```

### Global Dashboard

```
GET /dashboard
```

Returns system-wide totals, per-college breakdowns, and recent activity feed — powers the main landing dashboard.

---

## 🧪 Sample API Requests

**Create a College**

```bash
curl -X POST http://localhost:8080/api/colleges \
  -H "Content-Type: application/json" \
  -d '{
    "collegeCode": "NIT005",
    "name": "Northbridge Institute of Technology",
    "city": "Mumbai",
    "state": "Maharashtra",
    "country": "India",
    "email": "info@northbridge.edu",
    "phone": "+91-22-25551111",
    "principalName": "Dr. Asha Rao",
    "status": "ACTIVE",
    "accreditation": "NAAC A+"
  }'
```

**Create a Department**

```bash
curl -X POST http://localhost:8080/api/departments \
  -H "Content-Type: application/json" \
  -d '{
    "departmentCode": "CSE",
    "name": "Computer Science & Engineering",
    "hodName": "Dr. Neha Sharma",
    "establishedYear": 1999,
    "collegeId": 1
  }'
```

**Create a Student**

```bash
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{
    "rollNumber": "GIT-CSE-2024-099",
    "firstName": "Riya",
    "lastName": "Kapoor",
    "email": "riya.kapoor@student.greenfieldtech.edu",
    "gender": "FEMALE",
    "admissionDate": "2024-07-01",
    "currentSemester": 1,
    "currentYear": 1,
    "collegeId": 1,
    "departmentId": 1
  }'
```

**Mark Attendance**

```bash
curl -X POST http://localhost:8080/api/attendance \
  -H "Content-Type: application/json" \
  -d '{
    "studentId": 1,
    "courseId": 1,
    "attendanceDate": "2026-06-20",
    "status": "PRESENT"
  }'
```

**Get a College's Full Dashboard**

```bash
curl http://localhost:8080/api/colleges/1/dashboard
```

---

## 🎨 Frontend Feature Tour

- **Dashboard** — global KPIs (colleges, departments, students, faculty, courses, attendance %, pass %), students-per-college bar chart, faculty distribution doughnut chart, recent activity feed.
- **Colleges** — searchable/filterable/paginated table; modal create/edit form; delete with confirmation; link into College Details.
- **College Details** (`/colleges/:id`) — full profile header, KPI cards, students-by-department chart, gender distribution, attendance trend line chart, grade distribution, department table, recent activity.
- **Departments / Courses** — scoped by a college selector, full CRUD.
- **Students / Faculty** — global search across all colleges or scoped to one, with cascading College → Department selects in the forms.
- **Attendance / Results** — scoped by college, status filters, auto-computed grade/grade-point/pass-fail on the backend.
- **Dark / Light mode** — toggle in the header, persisted to `localStorage`, respects system preference on first load.

---

## 🔐 Production Notes & Extensibility

This codebase is intentionally structured to make the following additions straightforward:

- **Authentication / RBAC** — add Spring Security + JWT; the `ApiResponse` envelope and controller layer are already decoupled from auth concerns. Add an `Authorization` header interceptor in `apiClient.js`.
- **AI Chatbot integration** — add a new `/chatbot` controller + service; the frontend sidebar/layout already has room for a new nav item.
- **Notifications** — introduce a `notifications` table + WebSocket/SSE endpoint; the `RecentActivityResponse` DTO pattern can be reused as a base shape.
- **Report generation (PDF/Excel)** — add an export endpoint per resource using a library like Apache POI / iText; reuse the existing repository search methods.
- **Cloud deployment** — the backend reads all infra config from environment variables (`DB_HOST`, `DB_PORT`, etc.) so it is container/Kubernetes-ready as-is. Add a `Dockerfile` for the backend (multi-stage Maven build) and serve the `frontend/dist` build via Nginx or a CDN.

---

## 🛠 Troubleshooting

| Symptom                                   | Fix                                                                 |
|--------------------------------------------|----------------------------------------------------------------------|
| `403 Forbidden` calling the API from React | Check `app.cors.allowed-origins` / `CORS_ALLOWED_ORIGINS` includes your frontend origin |
| `relation "colleges" does not exist`       | Run `01_schema.sql`, or set `DDL_AUTO=update` for Hibernate to create tables |
| Swagger UI blank / 404                     | Confirm context path: `http://localhost:8080/api/swagger-ui/index.html` |
| Frontend shows network errors              | Confirm `VITE_API_BASE_URL` in `frontend/.env` matches your backend URL |
| `mvn spring-boot:run` fails on DB connect  | Verify PostgreSQL is running and `DB_*` env vars are correct          |

---

## 📄 License

This project is provided as a reference implementation for educational and commercial use. Adapt freely.
