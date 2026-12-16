# Semester Survival — Multiplayer design

Multiplayer is built in **week 7** of the plan, after the single-player game is complete (milestone v1.0). Single-player always comes first.

## Mode 1: Batch Challenge (easiest, not live)

Everyone plays the **same semester**: same seed, same random events, same exam luck. Players play at their own pace and compare results.

- Weekly ranking board (GPA forecast, money, stress after each week)
- Final batch result sheet: who topped, who burned out
- "Weekly Challenge": a new seed every Monday

**Technical:** plain REST, no WebSocket. Add `challenge_id` and a shared `seed` to `game_saves`, plus a leaderboard query.

## Mode 2: Study Group Room (live co-op, 2–4 players)

Friends join a room by code. Each week:

1. **Planning phase (2 minutes):** everyone fills their own planner at the same time and can see each other's plans.
2. Everyone presses **Ready** (or the timer runs out).
3. The server simulates **everyone's week together** and broadcasts the results.

### Interactions between players

| Interaction | Rule |
| --- | --- |
| Group study for real | Two players put "Group study <course>" in the same slot: both get +30% |
| Share notes | Friend gets +4 knowledge in that course; sharer gets Social +5 |
| Teach a friend | One slot: friend learns; teacher also gets +2 knowledge |
| Lend money | e.g. Tk 500; repayment reminder; Social drops if not repaid |
| Adda invite | Everyone who joins the same slot gets an extra −5 Stress |
| Shared room events | Load-shedding, noisy room-mate etc. hit everyone in the room |

### Group project (the highlight)

- In a room with 2+ players, the project course pairs real players.
- Both partners must schedule "Work on project" slots; contribution % is tracked.
- At the end, a **peer review**: each partner rates the other, which changes their marks.

### Events in multiplayer

Single-player pauses the week for an event choice. In multiplayer:

- each player gets a **30-second choice card**; on timeout the safe default choice is applied, or
- players set **standing choices** while planning (e.g. "if load-shedding: sleep").

## Mode 3: Rivals (optional, needs balancing)

Same room system, competitive: class-test bonus for the top scorer, only 2 tuition jobs on the notice board (first come first served), light "sabotage" such as borrowing the only library copy (rival's self-study −20% that week).

## Technical plan

| Part | What to use |
| --- | --- |
| Live connection | Spring WebSocket + STOMP; subscribe to `/topic/room/{code}` |
| Lobby | `POST /api/rooms` (create), `POST /api/rooms/{code}/join`; Ready over STOMP |
| Planning timer | A scheduled task per room: when 2 minutes end, start the week |
| Safety | One lock or single-thread executor per room |
| Database | New tables: `rooms`, `room_players`, `group_projects`, `peer_reviews`, `interactions` |

### New OOP classes

- `Room`, `RoomPlayer`, `TurnBarrier` (waits until all ready or timer ends)
- `abstract class Interaction` → `ShareNotes`, `LendMoney`, `TeachFriend`, `AddaInvite` (**Command** pattern; each runs at the right slot)
- `SharedEvent extends RandomEvent` — hits every player in the room
- `GroupProject` + `ContributionTracker` (**Observer** of "Work on project" actions)
- `RoomBroadcaster` (**Observer**) pushes week results over WebSocket
- `ScoringMode` (**Strategy**): `CoopScoring` vs `RivalScoring`

## Build order (week 7–8)

1. Day 31: Batch Challenge
2. Day 32: WebSocket + STOMP config, rooms REST, lobby page, `Room`/`TurnBarrier`
3. Day 33: planning timer, simulate everyone together, interactions
4. Day 34: shared events, group study bonus, 30-second event choices
5. Day 36: group project + peer review
