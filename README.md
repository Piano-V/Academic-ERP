# Academic ERP — Placement Portal (Use Case Slice 8.5)

Implementation of **Use Case 8.5 (Placement Student Application)** for the CSE513B Enterprise Software Development mini project using **Spring Boot**, **React**, **MySQL**, and **Google OAuth2 (RBAC)**.

## Project Structure

- `placement-portal/` — Spring Boot 4.2.0 (Java 17) REST API, Google OIDC + RBAC security, JPA entities, and unit/integration tests
- `frontend/` — React 19 + Vite 6 single-page application
- `database/` — SQL schema, foreign-key alterations, and sample seed data (`create_tables.sql`, `alter_tables.sql`, `insert_data.sql`)
- `docs/` — Database Design PDF (`Database_Design_Slice_8_5.pdf`)

## Setup & Run Instructions

### 1. Database Setup (MySQL 8)

Ensure MySQL is running on `localhost:3306`, then run the scripts in order:

```powershell
mysql -u root -p < database/create_tables.sql
mysql -u root -p < database/alter_tables.sql
mysql -u root -p < database/insert_data.sql
```

Update the placeholder emails in `app_users` (`student.user@gmail.com`, `admin.user@gmail.com`) and `Students` (`student.user@gmail.com`) with the Google accounts used for Student and Admin login.

### 2. Local Backend Configuration

Copy the example config to `application-local.properties` (gitignored so secrets stay out of Git):

```powershell
copy placement-portal\src\main\resources\application-local.properties.example placement-portal\src\main\resources\application-local.properties
```

Fill in your MySQL credentials and Google OAuth2 client credentials (`spring.security.oauth2.client.registration.google.client-id` and `client-secret`).  
In Google Cloud Console, configure the authorized redirect URI as:

`http://localhost:8080/login/oauth2/code/google`

### 3. Start the Backend (Port 8080)

```powershell
cd placement-portal
.\mvnw.cmd spring-boot:run
```

### 4. Start the Frontend (Port 5173)

In a separate terminal:

```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```

### 5. Access URLs

- **Application:** http://localhost:5173
- **Swagger UI:** http://localhost:8080/swagger-ui.html

## Running Tests

With MySQL running on `localhost:3306`:

```powershell
cd placement-portal
.\mvnw.cmd test
```
