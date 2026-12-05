# Campus Event & Workshop Portal
CS3809 Software Implementation Systems — Umm Al-Qura University

Java 17 · Spring Boot 3 · Spring Security · Spring Data JPA · MySQL · HTML/CSS/JS + Tailwind CSS

## 1. Requirements
- JDK 17+
- MySQL 8 (running on `localhost:3306`, e.g. via XAMPP)
- VS Code or IntelliJ IDEA (with Maven installed)
- Google Chrome (for the Selenium system test)

## 2. Run the project
1. Clone the repo:
   `git clone https://github.com/vniix/campus-event-portal.git`
2. Open the folder in VS Code or IntelliJ IDEA → Maven loads dependencies automatically.
3. Set your MySQL username/password: either edit `src/main/resources/application.properties` locally (do **not** commit your password) or set environment variables `DB_USER` and `DB_PASSWORD`. The database `event_portal` and all tables are created automatically.
4. Run `EventPortalApplication`.
5. Open `http://localhost:8080` (starts at `/index.html` or `/login.html`).

### Demo accounts (created automatically on first run)

| Role | Email | Password |
|---|---|---|
| Coordinator | coordinator@uqu.edu.sa | Password123 |
| Student | student@uqu.edu.sa | Password123 |

## 3. Run the tests
Run `mvn test` in the terminal (or run test classes directly from your IDE). Tests use an in-memory H2 database, so no MySQL instance is required.

## 4. REST API

### Authentication & Profile (Owner: Lana Asim)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Student self-registration (`fullName`, `email`, `password`) |
| POST | `/api/auth/login` | Public | Form login (`email`, `password`) creating a session cookie |
| POST | `/api/auth/logout` | Logged in | Ends current user session |
| GET | `/api/auth/me` | Logged in | Returns current authenticated user profile (`id`, `fullName`, `email`, `role`) |

### Workshops, Bookings, Check-In & Reports
| Method | Endpoint | Role | Owner |
|---|---|---|---|
| GET | `/api/workshops?search=&department=&date=` | Public | Durar |
| GET | `/api/workshops/{id}` | Public | Durar |
| GET | `/api/workshops/mine` | Coordinator | Lana Qassem |
| POST | `/api/workshops` | Coordinator | Lana Qassem |
| PUT | `/api/workshops/{id}` | Coordinator | Lana Qassem |
| PATCH | `/api/workshops/{id}/publish` | Coordinator | Lana Qassem |
| POST | `/api/bookings` | Student | Layal |
| GET | `/api/bookings/{id}` · `/api/bookings/{id}/qr` | Student | Layal |
| DELETE | `/api/bookings/{id}` | Student | Layal (+ waitlist: Lana Qassem) |
| GET | `/api/bookings/me` | Student | Layal (page: Durar) |
| POST | `/api/check-in/verify` | Coordinator | Mashael |
| GET | `/api/reports/{id}` · `/api/reports/{id}/csv` | Coordinator | Mashael |

## 5. Project structure
- `src/main/java/com/uqu/eventportal/config/` — SecurityConfig, login handlers, demo data initializer
- `src/main/java/com/uqu/eventportal/entity/` — User, Role, Workshop, Booking, AttendanceLog
- `src/main/java/com/uqu/eventportal/repository/` — Spring Data JPA repositories
- `src/main/java/com/uqu/eventportal/dto/` — Request/response records with Jakarta validation
- `src/main/java/com/uqu/eventportal/service/` — Business logic (AuthService, CurrentUserService, WorkshopService, etc.)
- `src/main/java/com/uqu/eventportal/controller/` — REST endpoints
- `src/main/java/com/uqu/eventportal/exception/` — Global error handling (JSON errors)
- `src/main/resources/static/` — Front-end pages (`index.html`, `login.html`, `register.html`, `profile.html`, `catalog.html`, `workshop.html`, `my-bookings.html`, `ticket.html`, `coordinator-workshops.html`, `scanner.html`, `report.html`, `js/api.js`)
- `src/test/java/com/uqu/eventportal/` — Unit, integration, validation and system tests (e.g. `AuthServiceTest`)

## 6. Git workflow
- `main` = always working. Never push directly to `main`.
- Branch per feature: `feature/auth`, `feature/workshops`, `feature/catalog`, `feature/booking`, `feature/checkin`, `docs/readme`.
- Open a Pull Request → **another member reviews and comments** → merge.
- Small commits with clear messages, e.g. `F-04: block booking when workshop is full`.

## 7. Team contribution
| Member | ID | Features | Other responsibilities |
|---|---|---|---|
| Lana Asim | 446000168 | F-01 Authentication & roles, user profile, error handling | Project lead, README, report merge |
| Lana Qassem | 446009176 | Database & entities, F-02 Workshop management, F-07 Waitlist | ER diagram, schema.sql |
| Durar Al-Hasani | 446004899 | F-03 Catalog & search, F-06 Student dashboard | GitHub repo & project board, UI/UX, shared design |
| Layal Al-Hajjaji | 44610029 | F-04 Booking & QR ticket | Requirements, use cases |
| Mashael Al-Sulami | 44610567 | F-05 QR check-in, F-08 Reports & CSV | QA, Selenium system test |

## 8. External libraries & AI use
- Spring Boot, Spring Security, Spring Data JPA, Hibernate Validator, MySQL Connector/J
- ZXing (QR generation), html5-qrcode (QR scanning in browser), Tailwind CSS (`DM Sans` & `Material Symbols Outlined`)
- JUnit 5, Mockito, H2, Selenium
- AI tools (Claude and Gemini, plus Google Stitch and Google AI Studio for early mockups) were used for planning, code drafts for services, pages and tests, debugging, and documentation drafts. Every AI-generated contribution was reviewed, adapted, run and tested by the member responsible for that feature, and merged only after a teammate approved it in a Pull Request.
