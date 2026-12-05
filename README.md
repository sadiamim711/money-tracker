# Money Tracker

A mobile-first **Expense & Tuition Tracker for college and university students in Bangladesh**, built with Java 17, Spring Boot 3, Thymeleaf, Tailwind CSS, Chart.js and Alpine.js.

All money is shown in **BDT (৳)** and the weekly budget uses Bangladesh's **Saturday–Friday** week.

---

## What it does

- **Student accounts** — register with institution, department and semester; secure BCrypt login.
- **Today + weekly dashboard** — today's expenses, weekly goal progress, and the persistent **Red Signal** warning when spending exceeds the weekly goal.
- **Color-coded weekly progress**:
  - `< 70%` → green / safe
  - `70% – 99%` → amber / caution
  - `>= 100%` → red / Red Signal mode
- **Expense management** — quick-add modal everywhere, edit/delete, filterable history by month, category, or custom date range.
- **Tuition tracker** — add/edit/delete tuition batches, expected/received/pending income, one-click paid status, `+1 Class` and class counter reset.
- **Monthly analytics** — budget vs. actual variance, doughnut category chart, week-by-week bar chart, and filterable expense table.
- **Profile & goals** — edit student details, weekly spending goal and monthly budget.
- **Security** — Spring Security with protected `/dashboard/**`, `/expenses/**`, `/tuition/**`, `/analytics/**`, `/profile/**`; CSRF protection, BCrypt passwords, remember-me, secure session cookies, CSP.
- **Responsive UX** — desktop sidebar, mobile bottom navigation, bottom-sheet modals, accessible forms, empty states and toasts.

---

## Requirements

- Java 17+
- Maven 3.9+ or the included Maven Wrapper

No MySQL, XAMPP, PostgreSQL, or other database server is required. Money Tracker uses an embedded **H2 file database** by default.

---

## Quick start (embedded H2)

1. Run the app:

   ```bash
   # macOS / Linux
   ./mvnw spring-boot:run

   # Windows
   mvnw.cmd spring-boot:run
   ```

2. Open <http://localhost:8080>, create an account, then set a weekly goal and monthly budget in **Profile & goals**.

The database is created automatically at `./studentspend_db.mv.db` in the project root on first run, and your data persists between restarts. Delete that file if you want a completely fresh database.

Hibernate creates/updates the tables automatically (`DDL_AUTO=update` by default), which keeps first-run setup simple. For a mature production deployment, set `DDL_AUTO=validate` and manage schema changes with Flyway or Liquibase.

### Configuration

All settings can be overridden with environment variables:

| Variable | Default | Purpose |
|---|---|---|
| `PORT` | `8080` | HTTP port |
| `DB_URL` | `jdbc:h2:file:./studentspend_db;DB_CLOSE_ON_EXIT=FALSE` | JDBC URL |
| `DB_USERNAME` | `sa` | Database user |
| `DB_PASSWORD` | empty | Database password |
| `DB_DRIVER` | `org.h2.Driver` | JDBC driver |
| `DDL_AUTO` | `update` | Hibernate schema mode |
| `COOKIE_SECURE` | `false` | Set `true` behind HTTPS |
| `REMEMBER_ME_KEY` | dev key | **Change to a long random value in production** |
| `THYMELEAF_CACHE` | `false` | Set `true` in production |
| `SHOW_SQL` | `false` | Log SQL statements |

To store the database somewhere else, set `DB_URL`, for example:

```bash
DB_URL="jdbc:h2:file:D:/data/studentspend_db;DB_CLOSE_ON_EXIT=FALSE"
```

---

## Docker Compose

The included `docker-compose.yml` runs Money Tracker with its H2 database persisted in a named Docker volume:

```bash
docker compose up --build
```

Then open <http://localhost:8080>. Data survives container restarts in the `studentspend_data` volume.

For production, set a strong `REMEMBER_ME_KEY` and terminate TLS at a reverse proxy. Set `COOKIE_SECURE=true` when the app is served over HTTPS.

---

## Main routes

| Route | Purpose |
|---|---|
| `/` | Public landing page |
| `/register`, `/login` | Authentication |
| `/dashboard` | Today + weekly goal + Red Signal |
| `/expenses` | Filterable expense history |
| `/expenses/new`, `/expenses/{id}/edit` | Expense fallback/edit forms |
| `/tuition` | Tuition income dashboard |
| `/tuition/new`, `/tuition/{id}/edit` | Tuition forms |
| `/analytics` | Monthly budget and charts |
| `/profile` | Student profile and budget goals |
| `/actuator/health` | Health check (public) |

---

## Business rules

- The current week is calculated as **Saturday 00:00 through Friday** using the application clock fixed to `Asia/Dhaka`.
- `weeklyRemaining = weeklyGoal - weeklySpent`
- `percentage = weeklySpent / weeklyGoal * 100`
- If the goal is `0`, the app prompts the student to set one instead of dividing by zero.
- Spending `> weeklyGoal` shows the persistent red banner and an auto-opening Red Signal modal on dashboard load.
- Monthly variance uses the selected month (current month by default), compared against the student's monthly budget.
- Analytics weeks follow the same Saturday–Friday calendar and are clipped to the selected month's boundaries.

---

## Tests

```bash
./mvnw test
```

The test suite uses an isolated in-memory H2 database, boots the full Spring context, registers a student, and renders every major page to catch template/binding regressions. Unit tests also cover the Saturday–Friday week calculations.

Tests never touch your local `studentspend_db.mv.db`, so you can run them safely while keeping your real data.

---

## Project structure

```
src/main/java/com/studentspend
├── config/        Security, clock, exception handling, global model advice
├── controller/    Auth, dashboard, expense, tuition, analytics, profile
├── dto/           Form objects, weekly summary, filters, chart view data
├── entity/        User, Expense, Tuition, ExpenseCategory
├── repository/    Spring Data JPA repositories + projections
├── security/      UserDetailsService
├── service/       Business logic + analytics
└── util/          Week calculations, currency/date formatting

src/main/resources
├── templates/     Thymeleaf views (Tailwind, Alpine, Chart.js)
├── static/        CSS, favicon
└── application.properties
```

---

## Production notes

- Change `REMEMBER_ME_KEY`; use a secrets manager.
- Set `COOKIE_SECURE=true` and serve behind HTTPS.
- Set `THYMELEAF_CACHE=true`.
- Consider Flyway migrations + `DDL_AUTO=validate`.
- H2 file storage is ideal for a single app instance. If you later run multiple instances behind a load balancer, move to a shared server database and add that driver to `pom.xml`.
- Back up `studentspend_db.mv.db` regularly.
- The frontend uses the Tailwind Play CDN as requested for simple setup. For a high-traffic production deployment, compile Tailwind into a static stylesheet and pin asset versions.
- The app intentionally uses `Double` for money fields to match the requested data model. For strict accounting, migrate monetary fields to `BigDecimal`.
