# Law Case Management System (LCMS)

A modern, secure web application designed to help law practices manage clients, lawyers, legal cases, court hearings, and case documents efficiently.

---

## 🚀 Key Features

- **User Authentication**: Secure signup, login, and token-based session verification.
- **Strict Data Isolation**: Standard users only see, search, and manage clients, lawyers, cases, and hearings they personally added.
- **Administrative Overview**: Users with `ADMIN` or `SUPERADMIN` roles (or usernames) automatically bypass filters and see aggregated stats for the entire firm.
- **Dynamic Dashboard**: Interactive widgets highlighting total client count, active/closed cases, upcoming scheduled hearings, and a live feed of recent cases.
- **Case Document Management**: Upload PDF and text documents linked directly to legal cases with secure authenticated download capabilities.
- **Hearing Scheduler**: Add and edit court hearing details, dates, and judge names filtered by legal cases.

---

## 🛠️ Technology Stack

### Backend
- **Core**: Java 17 / Spring Boot 3.3.5
- **Data Layer**: Spring Data JPA / Hibernate (with automated schema generation/updates)
- **Database**: PostgreSQL 13+
- **Security**: Custom stateless token authentication interceptor ([AuthInterceptor.java](file:///C:/Users/Alveera%20Fatima/OneDrive/Desktop/Law_Case_Management/demo/src/main/java/com/example/demo/config/AuthInterceptor.java))
- **Build Tool**: Maven

### Frontend
- **Framework**: React 19 (Vite)
- **State Management**: React Context API ([AuthContext.jsx](file:///C:/Users/Alveera%20Fatima/OneDrive/Desktop/Law_Case_Management/frontend/src/api/AuthContext.jsx))
- **HTTP Client**: Axios (configured with automated request/response interceptors)
- **Routing**: React Router DOM 7
- **Styling**: Vanilla CSS (sleek dark panels, card-based stats layouts)

---

## 📦 Project Structure

```text
Law_Case_Management/
├── demo/                   # Spring Boot Backend Code
│   ├── src/main/java/      # Java Source Files (controllers, services, entities, repositories)
│   ├── src/main/resources/ # Application settings & SQL configurations
│   └── pom.xml             # Maven dependencies configuration
├── frontend/               # React Frontend Code
│   ├── public/             # Static public assets
│   ├── src/                # React source files (components, pages, context, API utilities)
│   ├── index.html          # Web application entrance
│   └── package.json        # NPM dependencies configuration
└── .gitignore              # Project-wide Git ignore rules
```

---

## ⚙️ Local Setup Guide

### Prerequisites
- **Java Development Kit (JDK)** version 17 or higher
- **Node.js** (LTS) & **NPM**
- **PostgreSQL** running locally

### 1. Database Configuration
Ensure PostgreSQL is running and configure the target database schema in the backend application configurations:
- File location: [application.properties](file:///C:/Users/Alveera%20Fatima/OneDrive/Desktop/Law_Case_Management/demo/src/main/resources/application.properties)
- Database URL template: `jdbc:postgresql://localhost:5433/law_case_management`
- Default Credentials: User `postgres` / Password `postgres123`

### 2. Run the Backend Server
Navigate to the `demo` directory and launch using the Maven wrapper:
```bash
cd demo
./mvnw spring-boot:run
```
The server will start listening on port `8080` (API endpoint Base URL: `http://localhost:8080/api`).

### 3. Run the Frontend Client
Navigate to the `frontend` directory, install dependencies, and launch Vite development server:
```bash
cd frontend
npm install
npm run dev
```
The client client will open at `http://localhost:5173/`.

---

## 🔒 Security & Developer Details

### Token Authentication
All protected routes require a `Bearer <token>` HTTP header. The token is mapped server-side to active `User` objects in [TokenService.java](file:///C:/Users/Alveera%20Fatima/OneDrive/Desktop/Law_Case_Management/demo/src/main/java/com/example/demo/service/TokenService.java) and passed via `@RequestAttribute("currentUser")` to controller mappings.

### User Isolation Logic
All database models (`Client`, `LegalCase`, `Lawyer`, `Hearing`) maintain a `createdBy` column. Derived repository query counts and finder methods filter entries by creator unless `User.isAdminOrSuperAdmin()` returns `true`.
- Startup migration: [DatabaseMigrationRunner.java](file:///C:/Users/Alveera%20Fatima/OneDrive/Desktop/Law_Case_Management/demo/src/main/java/com/example/demo/config/DatabaseMigrationRunner.java) automatically updates legacy/pre-existing entries (where `created_by IS NULL`) to belong to the first registered user (`user_a`).
