# Semester Survival

> Pass five courses, keep your tuition job, see your friends and still sleep.

A turn-based student life simulator set on a Bangladeshi university campus, built with **Java (Spring Boot)** and **React**. Course project for Advanced Object Oriented Programming.

<!-- Add the CI badge here: Actions -> CI -> "..." -> Create status badge -->

## Features

- [ ] Character creation (living situation + traits)
- [ ] Weekly planner (7 days x 4 slots)
- [ ] Week simulation with random campus events
- [ ] Class tests, midterm, final and UGC grading
- [ ] Semester result with GPA and title
- [ ] Leaderboard
- [ ] Multiplayer: Batch Challenge
- [ ] Multiplayer: Study Group rooms with group projects

## Tech stack

| Part | Technology |
| --- | --- |
| Back end | Java 21, Spring Boot 4, Spring Data JPA, H2 / MySQL |
| Front end | React, Vite, Tailwind CSS, Axios |
| Tests | JUnit 5, AssertJ |
| CI | GitHub Actions |

## How to run

You need JDK 21 and Node.js (LTS).

**1. Back end** (port 8080)

Open the `backend` folder in IntelliJ IDEA, wait for Maven to finish downloading, then run `BackendApplication`.
Check: http://localhost:8080/api/health

**2. Front end** (port 5173)

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. The page should say **Server: ok**.

## Project structure

```
backend/    Spring Boot server (the game engine lives in com.semestersurvival.game)
frontend/   React + Vite app
docs/       design documents, diagrams, daily progress notes, screenshots
```

## Team

| Name | Role |
| --- | --- |
|  | Engine lead |
|  | Back-end lead |
|  | Front-end lead |
|  | Quality and docs lead |

## Progress

Daily notes: [docs/progress](docs/progress)
