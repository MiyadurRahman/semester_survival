# Semester Survival — Build Guide (Spring Boot + React)

Dec 15, 2026

## 1. Start here

You will build Semester Survival in **8 weeks of class days (40 working days, Sunday to Thursday)**, with something new on GitHub every single day. The game design itself is in the [Semester Survival game design document](https://claude.ai/artifact/2CNxpyzCzmwa7QzbgtsPHa); this guide is about *how to build it*. If your project show is sooner or later, squeeze or stretch the plan in section 8; the order stays the same.

### The four rules that make this work

1. **Small steps, every day.** Each day ends with one finished, visible thing: a passing test, a new endpoint, a new screen. Never "half of everything".
2. **Everything goes through GitHub.** Every task is a GitHub issue; every change is a pull request; every day ends with a merge. Your teacher can open the repo and see exactly who did what and when.
3. **Game logic first, pretty screens later.** The Java engine is where your OOP marks are. It gets built and tested in weeks 2–3, before any screen exists.
4. **Always demo-ready.** The `main` branch must always run. If something breaks, fix it before starting anything new.

### The 8 weeks at a glance

| Week | Goal | Visible result at the end of the week |
| --- | --- | --- |
| 1 | Setup and skeleton | Back end and front end running and talking to each other; GitHub board full of issues; UML diagram |
| 2 | Game engine: student, stats, actions | 40+ JUnit tests passing |
| 3 | Game engine: weeks, events, exams, grades | A whole semester simulated in a test prints a marksheet |
| 4 | Database, security, REST API | Swagger page where the teacher can play a week through the API |
| 5 | Front end: menus, character creation, planner | Create a student and plan a week in the browser |
| 6 | Front end: play week, events, results | **The full single-player game is playable** |
| 7 | Multiplayer: Batch Challenge and Study Group rooms | Two laptops in the same room playing together |
| 8 | Group project, polish, sound, tests, report | Show-ready game, report, slides |

### What to do today

- [ ] Everyone reads this guide and the game design document (30 minutes)
- [ ] Everyone installs the software in section 4
- [ ] One person creates the GitHub repository and the project board (section 5)
- [ ] Agree on the team roles (section 11)
- [ ] Tomorrow is Day 1 of the plan in section 8

## 2. Tech stack

**Back end: Spring Boot 4 on Java 21. Front end: React, created with Vite.** They are two separate projects in one GitHub repository and talk to each other through a REST API (plus WebSocket for multiplayer).

### Why React with Vite?

| Option | Verdict |
| --- | --- |
| **React + Vite** | **Chosen.** The most widely used front-end library, so tutorials and answers are everywhere. Vite starts in about a second and reloads instantly when you save |
| Create React App | Don't use it. The React team [deprecated it in February 2025](https://react.dev/blog/2025/02/14/sunsetting-create-react-app) and points new projects to tools like Vite |
| Angular | Powerful but heavy for an 8-week student project; more concepts to learn before you see anything |
| Vue | A good choice too, but fewer teammates usually know it. Pick it only if your team already does |
| Plain HTML + JS | Works, but a game with many screens and live updates gets messy quickly without components |

Use **JavaScript**, not TypeScript, unless someone in the team already knows TypeScript. One less thing to learn.

### Back end (Java)

| Part | What it does in your game |
| --- | --- |
| Java 21 (LTS) | Language. Spring Boot 4.2 needs Java 17 or newer ([system requirements](https://docs.spring.io/spring-boot/4.2/system-requirements.html)) |
| Spring Boot 4.x (latest stable from start.spring.io) | The server framework |
| Spring Web | REST controllers (`/api/...`) |
| Spring Data JPA + MySQL (H2 while developing) | Saving players, games, results |
| Spring Security + OAuth2 Resource Server | Login with JWT tokens, which work well with a React app and with WebSocket |
| Validation | Checks request data (`@Valid`, `@NotBlank`) |
| WebSocket (STOMP) | Live multiplayer rooms (week 7) |
| springdoc-openapi | A **Swagger UI** page listing every endpoint; great for showing the teacher the API |
| Lombok | Less boilerplate (getters, constructors) on entities and DTOs only; keep the game engine classes plain |
| JUnit 5, AssertJ, MockMvc, JaCoCo | Tests and a coverage report |

### Front end (JavaScript)

| Library | What it does in your game |
| --- | --- |
| React | Screens built from components (`<StatBar>`, `<PlannerGrid>`, `<EventCard>`) |
| Vite | Development server and build tool |
| React Router | Pages: `/login`, `/menu`, `/create`, `/game/:id/plan` … |
| Tailwind CSS | Styling with class names; fast to make things look good |
| Zustand | Small, simple global state (the logged-in user, the current game) |
| Axios | Calling the REST API, adding the JWT token automatically |
| @stomp/stompjs | Connecting to Spring's WebSocket for multiplayer |
| @dnd-kit/core | Drag and drop in the weekly planner |
| Motion (formerly Framer Motion) | Smooth animations: cards flipping, bars filling |
| Howler.js | Sound effects and music |
| Recharts | Charts on the result screen (stress and energy over the semester) |

Don't install everything on day 1. Each library is added on the day the plan in section 8 needs it.

## 3. Architecture

```mermaid
flowchart TD
    P[Player's browser<br/>React + Vite app] <-- REST + STOMP, with JWT --> S
    F[Friend's browser, same room] <-- STOMP, with JWT --> S
    subgraph Boot[Spring Boot server, Java 21]
      S[Spring Security: checks the JWT] --> R[REST controllers<br/>/api/auth, /api/saves, /api/rooms]
      S --> W[WebSocket STOMP<br/>/ws, /topic/room/CODE]
      R --> SV[Services<br/>SaveService, GameService, RoomService, LeaderboardService]
      W --> SV
      SV -- simulate a week --> G[Game engine, pure Java<br/>Student, Activity, WeekSimulator, events, exams]
      SV -- load and save --> RP[Repositories, Spring Data JPA]
    end
    RP -- SQL --> DB[(MySQL, H2 while developing)]
```

The browser only draws and sends the player's choices; every rule, number and random roll lives in the highlighted Java engine, so nobody can cheat and all the OOP is in code the teacher grades. In development, React runs on port 5173 and Spring Boot on 8080 (Vite forwards `/api` and `/ws`); for the show, both are served from one JAR on port 8080.

## 4. Day 0: install the software

Every team member installs the same tools before Day 1, so "it works on my laptop" never happens. All of these are free.

| Tool | Why | Check it works |
| --- | --- | --- |
| **JDK 21** (Eclipse Temurin) | Runs and compiles Java | `java -version` shows 21 |
| **IntelliJ IDEA** (Ultimate is free with a student email through JetBrains' education program; Community also works) | Java and Spring Boot editor | Opens a project |
| **Node.js LTS** | Runs Vite and installs React libraries (npm comes with it) | `node -v` and `npm -v` |
| **VS Code** | Editing the React project (IntelliJ Ultimate can do this too) | — |
| **Git** | Version control | `git --version` |
| **GitHub account** (apply for the GitHub Student Developer Pack with your university email) | Hosting the code, issues, project board | You can log in |
| **GitHub Desktop** (optional) | A visual Git tool for teammates new to the command line | — |
| **MySQL 8 + MySQL Workbench** | The real database for the demo | Workbench connects to localhost |
| **Postman** | Testing the API by hand | Sends a GET request |
| **draw.io** (diagrams.net) | UML class diagram, ER diagram | — |

### VS Code extensions

- ES7+ React snippets
- Tailwind CSS IntelliSense
- Prettier (format on save)
- ESLint

### IntelliJ settings

- Install the **Lombok** plugin (usually already included) and enable annotation processing when IntelliJ asks.
- Turn on *Settings → Tools → Actions on Save → Reformat code* and *Optimize imports*, so everyone's code looks the same.

### Git identity (each person, once)

```bash
git config --global user.name "Your Name"
git config --global user.email "the-email-you-use-on-github@example.com"
```

Use the same email as your GitHub account, otherwise your commits won't count on your profile and the teacher can't see who did what.

## 5. GitHub setup

One repository holds everything: back end, front end and documents. Your teacher sees progress through four things: the **commit history**, the **project board**, **closed issues** and **merged pull requests**. Set all four up on the first day.

### 5.1 Create the repository

1. One person creates a repo named `semester-survival` (with a README and a MIT licence).
2. *Settings → Collaborators*: add every teammate (Write access) and your teacher (Read access), or make the repo public.
3. Everyone clones it: `git clone https://github.com/<owner>/semester-survival.git`

### 5.2 Folder layout

```
semester-survival/
├── backend/                 Spring Boot project (Maven)
├── frontend/                React + Vite project
├── docs/
│   ├── design/              game design document (PDF export), UML, ER diagram
│   ├── progress/            one file per day: 2026-12-16.md …
│   └── screenshots/         images and GIFs for the README and report
├── .github/
│   ├── workflows/ci.yml     automatic build and tests
│   ├── ISSUE_TEMPLATE/      feature.md, bug.md
│   └── pull_request_template.md
├── .gitignore
└── README.md
```

### 5.3 Branches: GitHub Flow

- `main` always runs. Nobody pushes to it directly.
- Every task gets a short-lived branch named after its issue: `feat/12-student-stats`, `fix/31-negative-money`, `docs/40-er-diagram`.
- When the task is done, open a **pull request** into `main`, a teammate reviews it, and it is merged the same day.
- Protect `main`: *Settings → Branches → Add rule* → require a pull request, 1 approval and passing CI checks. Branch protection works on public repos for free; for a private repo, the repo owner needs GitHub Pro, which comes with the GitHub Student Developer Pack.

### 5.4 Issues, labels and milestones

- **Labels:** `engine`, `backend`, `frontend`, `multiplayer`, `test`, `docs`, `polish`, `bug`.
- **Milestones:** `Week 1 — Setup` … `Week 8 — Show`. Each issue belongs to one week, so the milestone page shows a progress bar per week.
- **One issue per task in section 8**, written as a small user story with a checklist:

```markdown
### Add SelfStudy activity
As a player I can spend a slot on self-study so my knowledge in a course goes up.

- [ ] SelfStudy extends Activity (energy -12, stress +4)
- [ ] Knowledge +7 × efficiency in the chosen course
- [ ] Unit test: rested student gains more than a tired one
```

### 5.5 Project board

Create a **GitHub Project** (Board view) linked to the repo with five columns: **Backlog → Today → In progress → In review → Done**. Every morning each person drags their issues into *Today*. A screenshot of this board is a quick way to show the teacher what the team is doing that day.

### 5.6 Commit messages

Use a short type prefix so the history reads like a changelog:

| Prefix | When | Example |
| --- | --- | --- |
| `feat` | New feature | `feat(engine): add SelfStudy activity` |
| `test` | Tests only | `test(engine): efficiency drops when exhausted` |
| `fix` | Bug fix | `fix(api): money can go negative without game over` |
| `refactor` | Cleaner code, same behaviour | `refactor(engine): move clamp logic into Student` |
| `docs` | Documents | `docs: add day 7 progress note` |
| `style` | Look and feel | `style(ui): planner grid colours` |

Commit several times a day, in small pieces. Write `Closes #12` in the pull request description so the issue closes automatically when it merges.

### 5.7 Pull request template

Save as `.github/pull_request_template.md`:

```markdown
## What does this do?

## Screenshot / GIF (for UI changes)

## How to test

## Checklist
- [ ] Builds and all tests pass
- [ ] Added or updated tests
- [ ] Closes #
```

### 5.8 Automatic checks (GitHub Actions)

This workflow builds and tests both projects on every pull request. A green tick on every PR looks professional and catches broken code before it reaches `main`. Save as `.github/workflows/ci.yml`:

```yaml
name: CI
on:
  push:
    branches: [main]
  pull_request:

jobs:
  backend:
    runs-on: ubuntu-latest
    defaults:
      run:
        working-directory: backend
    steps:
      - uses: actions/checkout@v5
      - uses: actions/setup-java@v5
        with:
          distribution: temurin
          java-version: '21'
          cache: maven
      - run: ./mvnw -B verify

  frontend:
    runs-on: ubuntu-latest
    defaults:
      run:
        working-directory: frontend
    steps:
      - uses: actions/checkout@v5
      - uses: actions/setup-node@v5
        with:
          node-version: lts/*
          cache: npm
          cache-dependency-path: frontend/package-lock.json
      - run: npm ci
      - run: npm run lint
      - run: npm run build
```

Add the CI badge to the top of the README (*Actions → CI → … → Create status badge*).

### 5.9 README (update it every week)

1. Game name, one-line pitch and a GIF of the game
2. CI badge
3. Features (ticked as they are finished)
4. Tech stack
5. How to run: back end, then front end (copy the commands from sections 6 and 7)
6. Team and roles
7. Link to `docs/progress/` and the design document

### 5.10 `.gitignore`

```gitignore
# Java / Maven
backend/target/
*.class
# IDEs
.idea/
*.iml
.vscode/
# Node
frontend/node_modules/
frontend/dist/
# Secrets and local config
.env
backend/src/main/resources/application-local.properties
# OS
.DS_Store
Thumbs.db
```

Never commit passwords or the JWT secret. Keep them in `application-local.properties` (ignored) or environment variables.

## 6. Create the back end, step by step

By the end of these steps you have a Spring Boot server that answers `GET /api/health`, committed on GitHub. This is Day 1's back-end work.

### Step 1: generate the project

Go to [start.spring.io](https://start.spring.io) and choose:

| Field | Value |
| --- | --- |
| Project | Maven |
| Language | Java |
| Spring Boot | Latest stable 4.x (no SNAPSHOT, no M or RC) |
| Group | `com.semestersurvival` |
| Artifact / Name | `backend` |
| Package name | `com.semestersurvival` |
| Packaging | Jar |
| Java | 21 |
| Dependencies (now) | Spring Web, Spring Data JPA, H2 Database, MySQL Driver, Validation, Lombok, Spring Boot DevTools |
| Dependencies (added later) | Spring Security and OAuth2 Resource Server (week 4), WebSocket (week 7) |

Click **Generate**, unzip, and put the contents into the `backend/` folder of your cloned repo. Open `backend/` in IntelliJ.

### Step 2: create the package structure

```
backend/src/main/java/com/semestersurvival/
├── BackendApplication.java
├── game/                 ← the pure Java engine: NO Spring annotations here
│   ├── student/          Student, StudentBuilder, StatType, traits, living situations
│   ├── activity/         Activity and its 13 subclasses, ActivityFactory
│   ├── course/           Course, CourseProgress, ClassRoutine
│   ├── assessment/       Assessment, ExamAssessment, GradingPolicy, UgcGradingPolicy
│   ├── event/            RandomEvent, Effect, EventChoice, EventEngine
│   ├── sim/              WeekPlan, SimContext, WeekSimulator, SemesterPhase
│   └── multiplayer/      Interaction, TurnBarrier (week 7)
├── api/                  @RestController classes and DTOs (records)
├── service/              @Service classes: connect the API, the engine and the database
├── persistence/          @Entity classes and repositories
├── security/             JWT, SecurityConfig (week 4)
└── config/               seed data, WebSocket config
```

The `game` package is your OOP showcase. Keeping Spring out of it means its tests run in milliseconds and the teacher can read the design without framework noise.

### Step 3: configuration

`src/main/resources/application.properties`

```properties
spring.application.name=semester-survival
spring.profiles.active=dev
server.port=8080
```

`src/main/resources/application-dev.properties` (H2 file database, so data survives a restart)

```properties
spring.datasource.url=jdbc:h2:file:./data/semester
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

`src/main/resources/application-prod.properties` (MySQL, for the demo)

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/semester_survival
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
```

Add `backend/data/` to `.gitignore`.

### Step 4: the first endpoint

`src/main/java/com/semestersurvival/api/HealthController.java`

```java
package com.semestersurvival.api;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok", "game", "Semester Survival");
    }
}
```

### Step 5: run it

```bash
cd backend
./mvnw spring-boot:run        # on Windows: mvnw.cmd spring-boot:run
```

Open http://localhost:8080/api/health and you should see `{"status":"ok","game":"Semester Survival"}`. Run `./mvnw test` to check the default test passes.

### Step 6: Swagger UI (Day 2)

Add the **springdoc-openapi** web MVC UI starter to `pom.xml`, using the version that springdoc.org lists for Spring Boot 4. Then http://localhost:8080/swagger-ui.html lists every endpoint with a "Try it out" button. From week 4 this page becomes your best demo of the API.

### Step 7: commit

```bash
git checkout -b feat/1-backend-skeleton
git add backend .gitignore
git commit -m "feat(backend): Spring Boot skeleton with /api/health"
git push -u origin feat/1-backend-skeleton
```

Open a pull request on GitHub, ask a teammate to approve it, and merge.

## 7. Create the front end, step by step

By the end of these steps you have a React page that calls the Spring Boot server and shows "Server: ok". This is Day 1's front-end work.

### React in five minutes (for teammates new to it)

| Idea | Meaning | In your game |
| --- | --- | --- |
| Component | A function that returns what to show (JSX, which looks like HTML) | `<StatBar>`, `<EventCard>`, `<PlannerGrid>` |
| Props | Inputs passed into a component | `<StatBar label="Energy" value={62} />` |
| State | Data that changes; when it changes React redraws | The week plan the player is editing |
| Effect | Code that runs after drawing, e.g. calling the API | Load the dashboard when the page opens |
| Router | Maps URLs to pages | `/game/12/plan` shows the planner |
| Store (Zustand) | State shared by many pages | The logged-in user, the current game |

```jsx
// A component with props: a coloured stat bar
export default function StatBar({ label, value }) {
  const colour = value < 25 ? "bg-red-500" : value < 60 ? "bg-amber-400" : "bg-emerald-500";
  return (
    <div className="w-64">
      <div className="flex justify-between text-sm"><span>{label}</span><span>{value}</span></div>
      <div className="h-3 rounded bg-slate-700">
        <div className={`h-3 rounded ${colour}`} style={{ width: `${value}%` }} />
      </div>
    </div>
  );
}
```

### Step 1: create the project

From the repo root:

```bash
npm create vite@latest frontend -- --template react
cd frontend
npm install
npm run dev            # opens http://localhost:5173
```

### Step 2: add Tailwind CSS

```bash
npm install tailwindcss @tailwindcss/vite
```

Replace everything in `src/index.css` with `@import "tailwindcss";` and add the plugin in `vite.config.js` (next step).

### Step 3: connect to Spring Boot through a proxy

In development the React app runs on port 5173 and Spring Boot on 8080. The proxy forwards `/api` and `/ws` calls to Spring Boot, so the browser thinks it is one website and you don't need any CORS setup.

```js
// vite.config.js
import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";
import tailwindcss from "@tailwindcss/vite";

export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    proxy: {
      "/api": "http://localhost:8080",
      "/ws": { target: "http://localhost:8080", ws: true },
    },
  },
});
```

### Step 4: first call to the server

```bash
npm install axios
```

```jsx
// src/App.jsx
import { useEffect, useState } from "react";
import axios from "axios";

export default function App() {
  const [health, setHealth] = useState(null);

  useEffect(() => {
    axios.get("/api/health").then((res) => setHealth(res.data));
  }, []);

  return (
    <main className="min-h-screen grid place-items-center bg-slate-900 text-white">
      <div className="text-center">
        <h1 className="text-4xl font-bold">Semester Survival</h1>
        <p className="mt-4 text-slate-300">
          {health ? `Server: ${health.status}` : "Connecting to server..."}
        </p>
      </div>
    </main>
  );
}
```

Run Spring Boot and `npm run dev` together, open http://localhost:5173, and you should see **Server: ok**. Take a screenshot; it's your Day 1 proof.

### Step 5: folder structure (create the empty folders now)

```
frontend/src/
├── main.jsx
├── App.jsx               routes
├── api/                  client.js (axios + token), auth.js, games.js, rooms.js
├── store/                useAuthStore.js, useGameStore.js
├── pages/                Login, Register, Menu, CreateCharacter, Dashboard, Planner,
│                         Playback, Courses, Result, Leaderboard, RoomLobby
├── components/           StatBar, MoneyBadge, PlannerGrid, ActionPalette, EventCard,
│                         CourseCard, Marksheet, Modal, Button
├── hooks/                useRoomSocket.js (week 7)
├── assets/               images, icons, sounds, fonts
└── index.css
```

### How the two halves talk

1. The player logs in; Spring Boot returns a **JWT token**.
2. `api/client.js` keeps the token in the Zustand store (and `localStorage`, so a refresh keeps you logged in) and adds `Authorization: Bearer <token>` to every request.
3. Pages call functions like `playWeek(gameId, week)`, which call `POST /api/saves/{id}/weeks/{week}/play`.
4. If any call returns 401, the client logs out and sends the player to `/login`.
5. In week 7, multiplayer pages also open a STOMP WebSocket to `/ws`, sending the same token when connecting.

### Step 6: commit

```bash
git checkout -b feat/2-frontend-skeleton
git add frontend
git commit -m "feat(frontend): React + Vite skeleton calling /api/health"
git push -u origin feat/2-frontend-skeleton
```

## 8. Day-by-day plan

Forty working days, each ending with something you can show. Letters mark who leads each task (roles in section 11): **E** = engine, **B** = back end, **F** = front end, **Q** = quality and docs. Every Thursday (days 5, 10, 15 …) ends with a merge to `main`, a **GitHub Release** (`v0.1`, `v0.2` …) and a short demo.

### Week 1: Setup and skeleton

| Day | Work | Show the teacher |
| --- | --- | --- |
| 1 | **All** repo, board, labels, milestones, issues for weeks 1–2 · **B** Spring Boot skeleton with `/api/health` (section 6) · **F** React skeleton calling it (section 7) | The page saying "Server: ok"; the project board |
| 2 | **E** UML class diagram v1 of the engine · **B** Swagger UI, dev/prod profiles, CI workflow · **F** React Router with empty pages, Tailwind colours and fonts · **Q** README v1, issue and PR templates, ER diagram v1 | Green CI tick on a PR; UML diagram |
| 3 | **E** `StatType`, `Student` (stats, `change()` with clamping), `StudentBuilder` + tests · **B** `Course`, `CourseProgress` (`learn()`, forgetting) + tests · **F** wireframes of every screen · **Q** acceptance criteria for week 2 issues | First unit tests passing in IntelliJ |
| 4 | **E** `LivingSituation` + 3 subclasses, `Trait` + 8 traits + tests · **B** `ClassRoutine`, course seed data as JSON · **F** UI kit: `Button`, `Card`, `Modal`, `StatBar`, `MoneyBadge` on a `/dev` gallery page · **Q** test plan document | Component gallery page |
| 5 | **E** efficiency formula + tests · **All** finish open PRs, merge, release `v0.1` · **Q** weekly summary | Release v0.1 with notes |

### Week 2: Engine — student and actions

| Day | Work | Show the teacher |
| --- | --- | --- |
| 6 | **E** `Activity` (Template Method) + `SelfStudy`, `AttendClass`, `Sleep` + tests · **B** `ActivityType`, `ActivityFactory` · **F** character creation page (static data) · **Q** edge-case tests for `Student` | Template Method code + tests |
| 7 | **E** the other 10 activities + tests · **B** `TuitionJob` + tests · **F** dashboard page (static) · **Q** JaCoCo coverage report in the build | Coverage report |
| 8 | **E** observers: `BurnoutWatcher`, `SicknessWatcher`, `BrokeWatcher` · **B** `WeekPlan` (7 × 4) with validation, `SimContext` · **F** planner grid (click a cell, pick an action) · **Q** observer tests | Planner grid in the browser |
| 9 | **E** `WeekSimulator` v1 (no events): daily rules, overnight recovery, income and costs, forgetting · **B** `SemesterPhase` · **F** action palette + energy forecast · **Q** test that replays the "one Tuesday" example from the design doc | The Tuesday example test passing |
| 10 | **All** merge, release `v0.2` · **Q** weekly summary | 40+ tests passing; planner UI |

### Week 3: Engine — exams, grades and events

| Day | Work | Show the teacher |
| --- | --- | --- |
| 11 | **E** `Assessment`, `ExamAssessment` (Template Method), `ClassTest`, `Midterm`, `FinalExam` · **B** `Assignment`, `LabReport`, `AttendanceMark` · **F** course page (static) · **Q** assessment tests | Exam marking tests |
| 12 | **E** `GradingPolicy`, `UgcGradingPolicy`, GPA, result titles · **B** exams and class tests scheduled inside `WeekSimulator` · **F** exam result popup and marksheet page (static) · **Q** grade boundary tests (79.5, 80, 39.4) | Marksheet design |
| 13 | **E** `RandomEvent`, `Effect` types (Command), `EventChoice`, seeded `EventEngine` · **B** first 6 events · **F** `EventCard` with a flip animation · **Q** event tests | Event card animation |
| 14 | **E** pause and resume in `WeekSimulator` · **B** events up to 12 · **F** week playback page (static) · **Q** `SemesterRunnerTest`: 14 weeks with a fixed plan, prints a marksheet | **Milestone: a whole semester runs in a test** |
| 15 | **All** merge, release `v0.3` · **Q** weekly summary | Run the semester test live; show the printed marksheet |

### Week 4: Database, security and API

| Day | Work | Show the teacher |
| --- | --- | --- |
| 16 | **B** entities and repositories (`User`, `GameSave`, `CourseProgressEntity`, `AssessmentResult`, `WeekPlanEntity`, `EventLog`, `Result`) · **E** mapper: entities ↔ engine objects · **F** login and register pages · **Q** ER diagram v2 | Tables in MySQL Workbench |
| 17 | **B** Spring Security + JWT: register, login, BCrypt · **E** `DataSeeder` for courses, routine, events · **F** auth store, axios client with token, protected routes · **Q** Postman collection for auth | Log in from the React page |
| 18 | **B** saves API: create, list, get, options · **E** builder errors become clean 400 responses · **F** menu and character creation connected to the API · **Q** MockMvc tests for auth and saves | Create a student in the browser; it appears in the database |
| 19 | **B** plan, play, event choice and result endpoints; `GlobalExceptionHandler` · **E** ownership and phase rules · **F** dashboard connected · **Q** Swagger demo script | Play a week through Swagger |
| 20 | **All** merge, release `v0.4`, test the MySQL profile · **Q** weekly summary | Whole API working in Swagger |

### Week 5: Front end — playing in the browser

| Day | Work | Show the teacher |
| --- | --- | --- |
| 21 | **F** planner connected: loads the routine, saves the plan · **E** clear plan-validation messages · **B** course page and deadlines endpoints · **Q** UI test checklist | Save a real plan from the browser |
| 22 | **F** drag and drop in the planner (`@dnd-kit/core`), Copy last week, Fill with sleep · **E** balancing tool: simulate 1,000 semesters with random plans and print the GPA spread · **B** leaderboard endpoint · **Q** run the balancing tool, propose number changes | Drag-and-drop planner; the GPA spread chart |
| 23 | **F** playback page connected: the log plays day by day; event cards pause it and send the choice · **E** apply balancing changes · **B** event log endpoint · **Q** bug bash | Play a week with an event in the browser |
| 24 | **F** course page and exam popups connected · **E** game-over endings · **B** weekly stat snapshots for charts · **Q** tests for new endpoints | Midterm results appearing in the game |
| 25 | **All** merge, release `v0.5` · **Q** weekly summary | Create a student and play three weeks |

### Week 6: The full game

| Day | Work | Show the teacher |
| --- | --- | --- |
| 26 | **F** semester result page: marksheet, GPA, title, stress and energy charts (Recharts) · **E** achievements · **B** result and history endpoints · **Q** tests | Final marksheet with charts |
| 27 | **F** leaderboard page; Continue / New game in the menu · **B** leaderboard filters · **E** bug fixes · **Q** full play-through #1 | Leaderboard |
| 28 | **F** polish pass 1: pixel font, colour theme, icons, empty and loading states · **All** fix bugs from play-through · **Q** three classmates play it; collect feedback | Before and after screenshots |
| 29 | **All** fix the top feedback items · **Q** record a 1-minute gameplay video | Gameplay video |
| 30 | **All** merge, release `v1.0`, GIF in the README · **Q** weekly summary | **Milestone: the complete single-player game** |

### Week 7: Multiplayer

| Day | Work | Show the teacher |
| --- | --- | --- |
| 31 | **B** Batch Challenge: shared seed, weekly challenge endpoint, challenge leaderboard · **F** challenge page · **E** shared-seed rules (same events for everyone) · **Q** tests | Two accounts with identical events, different choices |
| 32 | **B** WebSocket + STOMP config, token check on connect, create/join room endpoints · **E** `Room`, `RoomPlayer`, `TurnBarrier` + tests · **F** room lobby: code, players, Ready button · **Q** two-browser test | Two browsers in one lobby |
| 33 | **B** planning timer per room; simulate everyone's week together · **E** `Interaction` + `ShareNotes`, `LendMoney`, `TeachFriend`, `AddaInvite` · **F** room planner: see friends' plans, Ready · **Q** tests | Friends' plans side by side |
| 34 | **E** `SharedEvent`, group study bonus · **B** broadcast results; 30-second event choice with a default · **F** room playback with a choice timer · **Q** tests | A shared load-shedding event hitting both players |
| 35 | **All** merge, release `v1.1` · **Q** weekly summary | Two laptops playing a week together |

### Week 8: Group project, polish and the show

| Day | Work | Show the teacher |
| --- | --- | --- |
| 36 | **E** `GroupProject`, `ContributionTracker`, peer review · **B** endpoints and messages · **F** peer-review screen · **Q** tests | Peer review between two players |
| 37 | **F** sound (Howler.js), animations (Motion), small touches (section 10) · **B** single-JAR build that serves the React app · **E** final balancing · **Q** final README and screenshots | The game running from one `java -jar` |
| 38 | **All** bug bash · **Q** coverage report, final UML and ER diagrams · **B** set up MySQL on the demo laptop · **F** loading states, small screens | Coverage report |
| 39 | **All** report and slides; prepare demo saves (a week-13 save for finals, a ready room) · rehearse the demo | Slides draft |
| 40 | **All** release `v2.0`, submit, rehearse twice more | **Show-ready game** |

If the team falls behind, cut in this order: achievements → group project → Study Group rooms → Batch Challenge. Never cut tests or the single-player game.

## 9. Daily routine and showing progress

The same simple routine every day keeps GitHub full of evidence. The teacher can check progress any time without the team preparing anything special.

### A normal day

| When | What | Time |
| --- | --- | --- |
| Start | **Stand-up** (in person or a group call): what I finished yesterday, what I'll do today, what is blocking me. Move cards to *Today* on the board | 10 min |
| Before coding | `git checkout main && git pull`, then create today's branch from the issue | 2 min |
| While coding | Commit every time something small works (3–6 commits a day per person) | — |
| Afternoon | Push, open the pull request with a screenshot or GIF, ask for review | 5 min |
| Review | Each person reviews at least one teammate's PR: read it, run it, approve or comment | 15 min |
| End | Merge approved PRs; the **Q** lead writes the day's progress note | 10 min |

### Daily progress note

One file per day in `docs/progress/`, named by date (e.g. `2026-12-16.md`):

```markdown
# Day 6 — 16 Dec 2026

## Done today
- Activity base class with Template Method + SelfStudy, AttendClass, Sleep (#14, PR #22)
- Character creation page, static version (#17, PR #23)

## Screenshots
![Character creation](../screenshots/day06-create.png)

## Tests
52 passing, coverage 71% (game package)

## Tomorrow
- Remaining 10 activities (#15)
- Dashboard page (#18)

## Problems
- None / Lombok wasn't working in IntelliJ: enabled annotation processing
```

### Where the teacher looks on GitHub

| Page | What it proves |
| --- | --- |
| **Projects** board | What each person is doing today |
| **Milestones** | Progress bar for each week |
| **Pull requests → Closed** | Every finished piece of work, with screenshots and reviews |
| **Insights → Contributors** | Who committed what and when |
| **Actions** | Every build and test run, all green |
| **Releases** | Weekly versions with release notes |
| `docs/progress/` | A diary of the whole project |

Send your teacher this list once with the repo link, so they know where to look.

### The Thursday mini-demo

Every Thursday, finish with a 5-minute demo (to the teacher if possible, otherwise record it):

1. Show the release notes for the week.
2. Run the newest feature live.
3. Show the test count and coverage.
4. Show next week's milestone.

Free recording tools: ScreenToGif (Windows) or the built-in screen recorder on macOS for GIFs and short clips.

## 10. Making it look great for the project show

At a project show people judge in the first ten seconds, so the game needs a clear look, a little motion and sound, and a booth that runs without internet. Most of this happens in weeks 6 and 8, but pick the visual style in week 1.

### Pick one visual style (week 1)

| Style | Look | Effort |
| --- | --- | --- |
| **Cozy flat UI** (recommended) | Rounded cards, soft colours, big friendly icons, like a mobile life-sim game | Low; Tailwind does most of it |
| Pixel art | Pixel font, pixel icons, retro colours | Medium; needs a matching icon set |

Whichever you pick, write it down in the README: 5 colours (background, card, primary, warning, danger), 2 fonts (a fun one for titles, a readable one for text), one icon set.

### Local flavour that people remember

- Activity icons that feel Bangladeshi: a tea cup for adda, a rickshaw for commuting, a candle for load-shedding.
- Event cards written like real campus life ("Mama, one more cha!"), short and funny.
- An optional Bangla language toggle for the event texts.

### Motion and feedback ("juice")

| Moment | Effect |
| --- | --- |
| Stats change | Bars slide to the new value; the number counts up or down |
| Event appears | Card flips in; the week log pauses with a soft sound |
| Stress above 80 | The stress bar pulses red |
| Burnout | Short screen shake and a dark overlay |
| A+ grade | Small confetti burst on the marksheet |
| Money below 0 | Money badge turns red and shakes |

All of these are a few lines with Motion and Tailwind. Add them in week 8, never before the feature works.

### Sound

Use free CC0 sound packs (for example Kenney's audio packs): a click for buttons, a bell for exam days, rain for the monsoon event, a cheerful jingle for the result screen. Add a mute button.

### First-time player experience

- A 30-second tutorial on the first week: highlight the planner, the action palette and the Play Week button.
- Tooltips on every stat explaining what it does.
- A "Quick game" mode for the show: a 4-week mini-semester so visitors can finish in 3 minutes.

### Show-the-engineering extras

Teachers and judges also want to see that it's well built. Have these ready on a second screen or in the slides:

- The architecture diagram (section 3) and the UML class diagram
- Swagger UI with the API
- The CI badge and the test coverage report
- The GitHub contributors graph

### The booth on the day

1. **Don't depend on the internet.** Build the single JAR (day 37) and run it on one laptop with MySQL installed.
2. For multiplayer, connect two or three laptops to the same Wi-Fi or phone hotspot and open `http://<host-laptop-IP>:8080`.
3. Prepare saves: a week-13 save to show finals and the marksheet, and a ready-made room for multiplayer.
4. Keep the 1-minute gameplay video and slides on a USB stick as backup.
5. A printed A3 poster with the game name, a screenshot, the architecture diagram and a QR code to the GitHub repo.

## 11. Team roles and rules

Each role leads one area, but everyone writes Java in the game engine at least once a week, because in the viva every person must be able to explain the class design.

### Roles

| Role | Leads | Also does |
| --- | --- | --- |
| **E — Engine lead** | The `game` package: student, activities, events, exams, simulator, multiplayer rules | Engine unit tests; UML diagram |
| **B — Back-end lead** | Spring Boot: entities, services, security, REST, WebSocket, build | API tests; Swagger; MySQL setup |
| **F — Front-end lead** | React: pages, components, planner, playback, styling, sound | Screenshots and GIFs for PRs |
| **Q — Quality and docs lead** | Testing, balancing, progress notes, README, releases, report and slides | Reviews the most PRs; runs play tests |

**Team of 3:** Q's work is shared; each person writes their own progress notes. **Team of 2:** one person takes E + Q, the other B + F.

### Team rules

1. **Nobody pushes to `main`.** Every change is a pull request with at least one approval.
2. **Review the same day.** A PR waiting overnight blocks someone.
3. **Definition of done:** the code is merged, the tests pass, the issue is closed, and there's a screenshot for anything visible.
4. **Stuck for 30 minutes? Ask.** Post in the team chat with what you tried.
5. **No magic numbers in the engine.** Keep the game's numbers (energy costs, prices, targets) in one `GameRules` class or a JSON file, so balancing never means hunting through code.
6. **Java style:** classes in `PascalCase`, methods and variables in `camelCase`, constants in `UPPER_CASE`; DTOs are `record`s; one public class per file.
7. **React style:** one component per file, named like the file (`StatBar.jsx`); from week 2, API calls live only in `src/api/` and components use them through hooks or the store (the Day 1 `App.jsx` test call is the only exception).
8. **Commit under your own name.** Pair programming? Add the partner with a `Co-authored-by:` line so both get credit.
9. **Thursday is demo day.** Whatever isn't merged by Thursday evening goes into next week's release.

### Your very first hour together

- [ ] Decide who is E, B, F and Q
- [ ] Create the repo and add everyone (section 5.1)
- [ ] Create the labels, the 8 milestones and the project board (sections 5.4 and 5.5)
- [ ] Create the issues for Week 1 from the table in section 8
- [ ] Everyone installs the tools from section 4 tonight
- [ ] Day 1 starts tomorrow morning with the stand-up
