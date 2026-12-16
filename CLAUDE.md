# CLAUDE.md — Semester Survival

Context for Claude Code (and for new teammates). Read this first, then the design docs in `docs/design/`.

## What this project is

**Semester Survival** is a university course project (Advanced Object Oriented Programming, Java) by a student team in Bangladesh. It is a **turn-based student life simulator**: the player is a Bangladeshi university student who plans each week (7 days x 4 time slots), the server simulates the week with random campus events (load-shedding, road blockade, surprise quiz...), and after 14 weeks the exams produce a marksheet and GPA on the **UGC uniform grading scale**. Later: multiplayer (Batch Challenge, Study Group rooms with group projects).

The teacher grades **OOP design** (inheritance, polymorphism, encapsulation, abstraction, design patterns), **Spring Boot usage**, and **daily progress on GitHub**. There is also a public **project show**, so the game must look good.

## Key documents (source of truth)

| File | What it holds |
| --- | --- |
| `docs/design/game-design.md` | Full game design: stats, actions, courses, grading formulas, 18 events, endings, screens, OOP class design with code, DB tables, REST API, scope |
| `docs/design/build-guide.md` | How we build it: tech stack, GitHub workflow, setup steps, **40-day plan** (what to build and show each day), daily routine, show polish, team roles |
| `docs/design/multiplayer.md` | Multiplayer modes, interactions, WebSocket plan, new classes |
| `docs/progress/YYYY-MM-DD.md` | Daily progress notes (one per working day) |

When the design docs and the code disagree, ask the user before changing either. Game numbers (costs, targets, probabilities) are starting values and may be tuned.

## Tech stack

- **Back end:** Java 21, Spring Boot 4.2 (Maven), Spring Web MVC (`spring-boot-starter-webmvc`), Spring Data JPA, H2 (dev) / MySQL (demo), Validation, Lombok, DevTools. Later: Spring Security + OAuth2 Resource Server (JWT, week 4), WebSocket/STOMP (week 7), springdoc-openapi 3.x (Swagger UI).
- **Front end:** React 19 + Vite 7 (JavaScript, not TypeScript), Tailwind CSS 4 (`@tailwindcss/vite`), Axios. Later: React Router, Zustand, @dnd-kit/core, Motion, Howler.js, Recharts, @stomp/stompjs.
- **Tests:** JUnit 5 + AssertJ; MockMvc for API tests; JaCoCo later.
- **CI:** GitHub Actions `.github/workflows/ci.yml` — backend `./mvnw -B verify`, frontend `npm ci`, `npm run lint`, `npm run build`. If you add an npm package, commit the updated `package-lock.json` too.

Spring Boot 4 note: starters are modular. Use `spring-boot-starter-webmvc` (not `-web`) and the matching test starters (`spring-boot-starter-webmvc-test`, `spring-boot-starter-data-jpa-test`, ...).

## Repository layout

```
backend/                     Spring Boot (Maven), package com.semestersurvival
  src/main/java/com/semestersurvival/
    BackendApplication.java
    api/                     @RestController + DTOs (records)
    service/                 @Service: connects API, engine and database
    persistence/             @Entity + Spring Data repositories
    security/                JWT, SecurityConfig (week 4)
    config/                  seed data, WebSocket config
    game/                    THE GAME ENGINE — plain Java only (see rule below)
      student/ activity/ course/ assessment/ event/ sim/ multiplayer/
frontend/                    React + Vite
  src/api/ store/ pages/ components/ hooks/ assets/
docs/design/                 design docs
docs/progress/               daily notes
docs/screenshots/            images for README and PRs
.github/                     CI, issue templates, PR template
```

## Hard rules

1. **`game/` package is plain Java.** No Spring, JPA or Lombok annotations there. It must be unit-testable with plain JUnit. Services convert between entities and engine objects.
2. **All game rules run on the server.** The browser only draws and sends choices. Never trust numbers from the client.
3. **No magic numbers in the engine.** Keep tunable values (energy costs, prices, knowledge targets, event chances) in one place (`GameRules` class or JSON).
4. **Randomness is seeded** (`Random` from the save's seed + week/day/slot) so results are reproducible and testable.
5. **Every engine class gets tests.** Write the test with the feature.
6. **Small steps.** Each task = one GitHub issue = one branch (`feat/<issue>-<name>`, `fix/...`, `docs/...`) = one pull request into `main`, reviewed and merged the same day. Nobody pushes directly to `main`.
7. **Commit messages:** `feat(engine): ...`, `test(engine): ...`, `fix(api): ...`, `refactor: ...`, `docs: ...`, `style(ui): ...`, `chore: ...`, `ci: ...`. PR description ends with `Closes #<issue>`.
8. **Never commit secrets** (DB passwords, JWT secret). Use env vars or `application-local.properties` (git-ignored).
9. Java style: PascalCase classes, camelCase members, UPPER_CASE constants, DTOs as `record`s. React style: one component per file named like the file; API calls only in `src/api/`, used through hooks or the store.

## OOP design summary (details in game-design.md §11)

- `Activity` (abstract, **Template Method** `perform()`) → 13 subclasses: `AttendClass`, `AttendLab`, `SelfStudy`, `GroupStudy`, `WorkOnAssignment`, `TuitionSession`, `LookForTuition`, `Sleep`, `Adda`, `ClubActivity`, `Exercise`, `ScrollPhone`, `VisitDoctor`.
- `LivingSituation` (abstract, **Strategy**) → `HallResident`, `DayScholar`, `MessResident`.
- `Trait` (interface) → `EarlyBird`, `NightOwl`, `Bookworm`, `SocialButterfly`, `CalmMind`, `TuitionPro`, `ScholarshipHolder`, `Procrastinator`.
- `Assessment` → `ExamAssessment` (Template Method `mark()`) → `ClassTest`, `Midterm`, `FinalExam`; plus `Assignment`, `LabReport`, `AttendanceMark`.
- `GradingPolicy` (Strategy) → `UgcGradingPolicy` (80+ A+ 4.00 ... <40 F).
- `RandomEvent` (abstract) + `Effect` (interface, **Command**: `StatEffect`, `MoneyEffect`, `KnowledgeEffect`, `SkipSlotsEffect`) + `EventChoice`.
- `StatListener` (**Observer**): `BurnoutWatcher`, `SicknessWatcher`, `BrokeWatcher`, `AchievementTracker`.
- `SemesterPhase` (**State**): CLASS_WEEK, MIDTERM_WEEK (7), FINAL_WEEK (14), FINISHED.
- `StudentBuilder` (**Builder**), `ActivityFactory` / `EventFactory` (**Factory**).
- `WeekSimulator`: runs a `WeekPlan` slot by slot; **pauses** when an event needs a choice and **resumes** after `POST /api/saves/{id}/events/choice`.

## Current status

- **Day 0 (16 Dec 2026) — done:** repo created at `github.com/MiyadurRahman/semester_survival`; back-end skeleton with `GET /api/health`; React page that calls it and shows "Server: ok"; CI green; README, licence, issue/PR templates, `.gitignore`, `.gitattributes`.
- Maven wrapper (`backend/mvnw`, `mvnw.cmd`, script-only, wrapper 3.3.4) and `frontend/package-lock.json` are committed. CI uses `./mvnw` and `npm ci`.
- **Not yet done:** GitHub labels, milestones (Week 1–8), project board, Week 1 issues; teammates added as collaborators.
- **Next:** Day 1–5 of the plan in `docs/design/build-guide.md` §8 (Week 1: setup and skeleton). Then Week 2: `Student`, stats, traits, living situations, `Activity` classes with tests.

## How to run

- Back end: open `backend/` in IntelliJ, run `BackendApplication` (port 8080). Check http://localhost:8080/api/health. Tests: `mvnw.cmd test` on Windows, `./mvnw test` on macOS/Linux (or Run All Tests in IntelliJ). No Maven install needed; the wrapper downloads it.
- Front end: `cd frontend && npm install && npm run dev` (port 5173). Vite proxies `/api` and `/ws` to :8080, so no CORS config is needed in dev.

## How to help this team

- The team is learning. Explain *why* briefly when you introduce a pattern or Spring feature; keep code readable over clever.
- Follow the day-by-day plan; at the end of each working day, write `docs/progress/<date>.md` (Done today, Screenshots, Tests, Tomorrow, Problems).
- Prefer adding tests and small PRs over large changes. Keep `main` always runnable.
