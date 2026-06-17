# Law Case Management System (LCMS)

A modern, secure web application designed to help law practices manage clients, lawyers, legal cases, court hearings, and case documents efficiently. Built with **React + Vite** (frontend) and **Spring Boot** (backend).

---

## 🚀 Key Features

- **User Authentication**: Secure signup, login, and token-based session verification.
- **Strict Data Isolation**: Each user only sees, searches, and manages clients, lawyers, cases, and hearings they personally added.
- **Administrative Overview**: Users with `ADMIN` or `SUPERADMIN` roles automatically bypass filters and see aggregated stats for the entire firm.
- **Dynamic Dashboard**: Interactive widgets highlighting total client count, active/closed cases, upcoming scheduled hearings, and a live feed of recent cases.
- **Case Document Management**: Upload PDF and text documents linked directly to legal cases with secure authenticated download capabilities.
- **Hearing Scheduler**: Add and edit court hearing details, dates, and judge names filtered by legal cases.

---

## 🛠️ Technology Stack

### Backend
- **Core**: Java 17 / Spring Boot 3.3.5
- **Data Layer**: Spring Data JPA / Hibernate
- **Database**: PostgreSQL 13+
- **Security**: Custom stateless token authentication interceptor
- **Build Tool**: Maven

### Frontend
- **Framework**: React 19 (Vite)
- **State Management**: React Context API
- **HTTP Client**: Axios (with automated request/response interceptors)
- **Routing**: React Router DOM 7
- **Styling**: Vanilla CSS

---

## 📦 Project Structure

```text
Law_Case_Management/
├── demo/                   # Spring Boot Backend
│   ├── src/main/java/      # Java source (controllers, services, entities, repositories)
│   ├── src/main/resources/ # application.properties & SQL configs
│   └── pom.xml             # Maven dependencies
├── frontend/               # React Frontend
│   ├── public/             # Static assets
│   ├── src/                # React source (components, pages, context, API)
│   ├── .env.example        # Environment variable template
│   ├── vercel.json         # Vercel SPA routing config
│   ├── index.html          # App entry point
│   └── package.json        # NPM dependencies
├── vercel.json             # Root Vercel deployment config
└── .gitignore
```

---

## ⚙️ Local Development Setup

### Prerequisites
- **Java Development Kit (JDK)** 17+
- **Node.js** (LTS) & **NPM**
- **PostgreSQL** running locally (default port `5433`)

### 1. Database Configuration
Ensure PostgreSQL is running and update `demo/src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/law_case_management
spring.datasource.username=postgres
spring.datasource.password=postgres123
```

### 2. Run the Backend
```bash
cd demo
./mvnw spring-boot:run
```
Backend will start at `http://localhost:8080`. API base: `http://localhost:8080/api`.

### 3. Configure Frontend Environment
```bash
cd frontend
cp .env.example .env.local
```
The default `.env.local` already points to `http://localhost:8080/api` for local dev.

### 4. Run the Frontend
```bash
cd frontend
npm install
npm run dev
```
App opens at `http://localhost:5173/`.

---

## ☁️ Deployment Guide

### Frontend → Vercel (Static Site)

The React frontend is fully deployable to Vercel as a static site.

#### Step-by-Step

1. **Deploy the Backend first** (see below) and note its public URL.

2. **Import the repository to Vercel:**
   - Go to [vercel.com](https://vercel.com) → **New Project** → Import `alveera224/Law-Case`.
   - Vercel auto-detects the `vercel.json` at the root.

3. **Set the environment variable** in the Vercel dashboard:
   - Navigate to your project → **Settings** → **Environment Variables**
   - Add: `VITE_API_URL` = `https://your-backend.railway.app/api`  *(replace with your actual backend URL)*

4. **Deploy** — Vercel will run `cd frontend && npm install && npm run build` and serve `frontend/dist`.

5. **SPA Routing** is handled automatically by `vercel.json` (all paths serve `index.html`).

---

### Backend → Railway / Render (Recommended)

Spring Boot cannot run on Vercel (Java runtime not supported). Deploy the backend to:

#### Option A: [Railway](https://railway.app)
1. New Project → Deploy from GitHub repo → select `alveera224/Law-Case`
2. Set **Root Directory** to `demo`
3. Add environment variables:
   ```
   SPRING_DATASOURCE_URL=jdbc:postgresql://<host>:<port>/law_case_management
   SPRING_DATASOURCE_USERNAME=<user>
   SPRING_DATASOURCE_PASSWORD=<password>
   SERVER_PORT=8080
   ```
4. Railway will detect the `pom.xml` and build/run the Spring Boot app.
5. Copy the generated Railway URL (e.g. `https://law-case-production.up.railway.app`) and set it as `VITE_API_URL` in Vercel.

#### Option B: [Render](https://render.com)
1. New Web Service → Connect GitHub → select `alveera224/Law-Case`
2. Set **Root Directory** to `demo`
3. **Build Command**: `./mvnw clean package -DskipTests`
4. **Start Command**: `java -jar target/*.jar`
5. Add the same environment variables as above.

#### Option C: [Koyeb](https://koyeb.com)
1. New App → GitHub → select repo, set root to `demo`
2. Auto-detects Java/Maven. Set environment variables as above.

---

### CORS Configuration (Required for Production)

After deploying, update the backend CORS config to allow your Vercel frontend URL.

In `demo/src/main/java/com/example/demo/config/WebConfig.java` (or your CORS config), add your Vercel domain:

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
            .allowedOrigins(
                "http://localhost:5173",
                "https://your-app.vercel.app"   // ← add your Vercel URL
            )
            .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
            .allowedHeaders("*");
    }
}
```

---

## 🔒 Security & Architecture Notes

### Token Authentication
All protected routes require a `Bearer <token>` HTTP header. The token is mapped server-side to active `User` objects in `TokenService.java` and passed via `@RequestAttribute("currentUser")` to controllers.

### User Data Isolation
All models (`Client`, `LegalCase`, `Lawyer`, `Hearing`) maintain a `createdBy` column. Repository queries filter by `createdBy` unless `User.isAdminOrSuperAdmin()` returns `true`.

**Startup migration**: `DatabaseMigrationRunner.java` automatically assigns legacy records (where `created_by IS NULL`) to the first registered user.

---

## 📝 Environment Variables Reference

| Variable | Where | Description |
|---|---|---|
| `VITE_API_URL` | Frontend (Vercel) | Full URL to your backend API, e.g. `https://your-backend.railway.app/api` |
| `SPRING_DATASOURCE_URL` | Backend (Railway/Render) | PostgreSQL JDBC connection URL |
| `SPRING_DATASOURCE_USERNAME` | Backend | Database username |
| `SPRING_DATASOURCE_PASSWORD` | Backend | Database password |
| `SERVER_PORT` | Backend | Port to listen on (default `8080`) |
