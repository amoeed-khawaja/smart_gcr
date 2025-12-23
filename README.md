SmartGRC Workspace Overview
===========================

This workspace contains both the SmartGRC backend (Spring Boot) and frontend (React + Vite). The backend is already exposing REST endpoints under `/api`, and the frontend is pre-wired to call them; only minimal endpoints are currently used by the UI.

Repository layout
-----------------
- `code/SmartGRC-Backend-App/` – Spring Boot API (Java 17+, Maven). REST endpoints live under `/api/*`.
- `SmartGRC-Frontend/` – React 18 app (Vite). API client in `src/services/api.js`.
- `documents'/` – Product documents and scope/analysis references (Docx/Txt/Png).

Backend quick start (no changes made)
-------------------------------------
1) Requirements: Java 17+, Maven, MySQL running locally.
2) Database: configure MySQL credentials in `code/SmartGRC-Backend-App/src/main/resources/application.properties` (defaults to `smartgrc_db`, user `root`, password `12345678`).
3) Run API:
```
cd code/SmartGRC-Backend-App
./mvnw spring-boot:run
```
The API listens on `http://localhost:8080` with endpoints prefixed by `/api`.

Frontend quick start
--------------------
1) Requirements: Node 18+.
2) Install & run:
```
cd SmartGRC-Frontend
npm install
npm run dev
```
The app serves on `http://localhost:3000`. It points to the backend via `VITE_API_URL` (defaults to `http://localhost:8080/api`). Create a `.env` file in `SmartGRC-Frontend/` if you need a different URL:
```
VITE_API_URL=http://localhost:8080/api
```

Frontend ↔ Backend connectivity check
-------------------------------------
- Base URL: `src/services/api.js` sets `API_BASE_URL = VITE_API_URL || 'http://localhost:8080/api'`.
- Auth: `authAPI.login` → `POST /api/auth/login`, `authAPI.getCurrentUser` → `GET /api/auth/me`. Both endpoints exist in backend `AuthController`.
- Dashboard: `dashboardAPI.*` calls `/api/dashboard/*` endpoints present in `DashboardController`. Current backend implementation returns empty lists for risk/heatmap/trend (placeholders), so UI renders but may show empty charts.
- Other modules (risks, policies, audits, incidents, programs, controls): endpoints `/api/risks`, `/api/policies`, `/api/audits`, `/api/incidents`, `/api/programs`, `/api/controls` exist server-side. The current UI pages are placeholders and do not yet fetch or render data from these endpoints.
- CORS: Controllers include `@CrossOrigin`, allowing calls from the frontend default origin; no backend changes were made.

What’s working now
------------------
- Login flow uses the backend for JWT issuance and current-user lookup.
- Dashboard heatmap calls the backend; responses are currently empty due to placeholder service logic, not connectivity.
- Auth guard (`PrivateRoute`) protects routes based on login status.

Gaps / next steps
-----------------
- Flesh out frontend pages to consume the existing REST endpoints (risks, policies, audits, incidents, programs, controls).
- Enhance dashboard service implementations to return real data.
- Add environment-specific configs (e.g., `.env` for frontend, externalized secrets for backend).
- Consider adding centralized CORS config that reads `app.cors.allowed-origins` if stricter origins are needed.

Testing connectivity
--------------------
1) Start backend (Step above) and ensure database is reachable.
2) Start frontend with `VITE_API_URL` pointing to the backend.
3) Login via `/login` using backend credentials (e.g., admin account).
4) Observe dashboard heatmap network call to `/api/dashboard/heatmap` returning 200; expect empty data until backend service is implemented.

Notes on documentation
----------------------
Product and design documents live under `documents'/` (e.g., Smart-GRC Overview, High-Level Scope, Analysis & Design). No changes were made to these files.


