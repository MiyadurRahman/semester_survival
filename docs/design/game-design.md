# Semester Survival — Game Design Document

Nov 23, 2026

## 1. The game in one page

**Semester Survival** is a turn-based life simulator where you play a Bangladeshi university student trying to finish one semester with a good CGPA, without going broke or burning out. Each turn you plan one week of your life; the game plays the week out, throws surprises at you, and at the end of 14 weeks your exams decide your result.

**The pitch in one line:** *Can you pass five courses, keep your tuition job, see your friends and still sleep?*

### What the player does

- Picks who they are: a hall resident, a day scholar travelling from home, or a student renting a mess room. Each has different costs, energy drain and events.
- Plans each week in a **weekly planner**: 7 days × 4 time slots. Classes are already in the routine; the player fills the free slots with study, tuition, sleep, friends, clubs and so on.
- Presses **Play Week**. The server simulates the week day by day. Random events pop up (hartal, load-shedding, surprise quiz) and the player chooses how to react.
- Watches the stats change: Energy, Stress, Health, Money, Social and Knowledge in each course.
- Sits the midterm in week 7 and finals in week 14. Marks come from knowledge, attendance, assignments, and how rested and calm the player is on exam day.

### How you win and lose

| Result | When it happens |
| --- | --- |
| **Win** | You finish week 14 with no F grade. Your CGPA and title (e.g. "Dean's List", "Survivor") are shown and saved to the leaderboard |
| **Scholarship ending** | You chose the scholarship trait and finish with CGPA ≥ 3.50 (special title) |
| **Burnout** | Stress hits 100 a second time: you go home for the rest of the semester (game over) |
| **Broke** | Money stays below zero for 7 days in a row: you can't pay your mess or hall dues (game over) |
| **Retake** | You finish but get an F in one or more courses: the result screen shows which ones to retake |

### Why it is a good OOP project

- Almost every noun in the game is a class with subclasses that behave differently: activities, events, courses, assessments, living situations, traits.
- The weekly simulation is a clean place to show polymorphism: the engine just calls `activity.apply(student)` and `event.trigger(student)` on whatever objects are in the plan.
- It is turn-based with no animation, so the team can spend its time on clean Java design instead of graphics.
- Every student and teacher instantly understands it, which makes the demo easy.

## 2. Core loop

```mermaid
flowchart TD
    A[Create your student<br/>living situation + 2 traits] --> B[Plan the week<br/>fill the free slots of 28]
    B --> C[Play the week<br/>slot by slot; exams too]
    C -- event --> E[Event card<br/>player picks a choice]
    E -- resume --> C
    C -- stress or money --> X[Game over<br/>burnout or broke]
    C --> D[Week summary<br/>stats, marks, deadlines]
    D --> Q{Week 14 done?}
    Q -- no: next week --> B
    Q -- yes --> R[Semester result<br/>marksheet, GPA, title]
```

The same three steps repeat 14 times; events pause the week for a decision, and the game ends early only through burnout or running out of money.

## 3. Character creation

The player makes three choices before the semester starts: a name, where they live, and two traits. These choices change costs, energy and which events can happen, so each run feels different.

### Where you live (pick one)

| Living situation | Starting money | Family money per week | Fixed weekly costs | Daily effect | Special events |
| --- | --- | --- | --- | --- | --- |
| **Hall resident** | Tk 5,000 | Tk 1,000 | Seat + mess meals: Tk 800 | No commute. Study in the hall reading room at night: +10% efficiency | Load-shedding in hall, noisy room-mate, senior's treat |
| **Day scholar** (lives with family) | Tk 3,000 | Tk 700 | Lunch + transport on class days: Tk 700 | Commute costs −15 Energy on class days. Home food: Health +1 per day; family support: Stress −2 per day | Traffic jam (late for morning class), family wedding, rain and waterlogging |
| **Mess resident** (rented room) | Tk 8,000 | Tk 2,000 | Rent + meals: Tk 2,050 | Commute −8 Energy on class days. No curfew: Night slots +5% efficiency | Mess manager duty, landlord raises rent, mess cook on leave |

With these numbers a hall resident saves about Tk 200 a week, a day scholar breaks even, and a mess resident loses about Tk 50 a week before any snacks or outings. That is why the tuition job matters.

### Traits (pick two)

| Trait | Good side | Bad side |
| --- | --- | --- |
| Early Bird | Morning slots +20% efficiency | Night slots −20% efficiency |
| Night Owl | Night slots +20% efficiency | Morning slots −20% efficiency |
| Bookworm | Self-study +15% | Social gains −20% |
| Social Butterfly | Social gains +30%, group study +20% | Self-study −10% |
| Calm Mind | Stress gains −20% | — |
| Tuition Pro | Starts with a tuition job (3 sessions a week, Tk 600 each) | Starts with Energy 70 instead of 80 |
| Scholarship Holder | +Tk 500 per week (fee waiver) | Must finish with CGPA ≥ 3.50 or the scholarship is lost |
| Procrastinator | +50% assignment speed in the last 2 days before a deadline | −20% assignment speed before that |

Early Bird and Night Owl cannot be picked together.

### Starting stats

| Stat | Start value |
| --- | --- |
| Energy | 80 |
| Stress | 20 |
| Health | 80 |
| Social | 30 |
| Knowledge in each course | 0 |
| Money | From the living situation table |

## 4. Player stats and how they affect each other

Six stats drive everything. The core tension: studying raises knowledge but drains energy and raises stress, and low energy or high stress makes studying less effective. The player has to find a balance, not just click "study" all day.

| Stat | Range | Goes up when | Goes down when |
| --- | --- | --- | --- |
| Energy | 0–100 | Sleeping, naps, eating, weekends | Almost every action, commuting |
| Stress | 0–100 | Studying, deadlines, exams, bad events | Adda with friends, exercise, sleep, festivals |
| Health | 0–100 | Exercise, home food, doctor visit | Skipping sleep, skipping meals, being sick |
| Social | 0–100 | Friends, group study, clubs, treats | Refusing friends, spending weeks alone |
| Money | Tk, can go below 0 | Family money, tuition job, gifts | Fixed costs, outings, doctor, repairs |
| Knowledge (one per course) | 0–100 | Classes, self-study, group study, labs | Forgetting: −2 per week for any course you didn't touch that week |

### Study efficiency

Every learning action is multiplied by an **efficiency** value, so the same "Self-study" slot can be worth a lot or very little:

```latex
\text{gain} = \text{base} \times \text{energyFactor} \times \text{stressFactor} \times \text{traitFactor} \times \text{slotFactor}
```

| Factor | Rule |
| --- | --- |
| energyFactor | 0.5 + Energy / 200 (so 0.5 when exhausted, 1.0 when fully rested) |
| stressFactor | Stress 0–20: 0.9 (too relaxed to focus) · 21–60: 1.0 · 61–80: 0.8 · 81–99: 0.6 |
| traitFactor | From the player's traits, e.g. Bookworm ×1.15 for self-study |
| slotFactor | From traits and living situation, e.g. Night Owl ×1.2 at night |

### Rules that connect the stats

1. **Exhausted:** if Energy reaches 0, the next slot is replaced by Sleep ("You fell asleep over your notes").
2. **Burnout:** if Stress reaches 100, the rest of the week becomes Rest, Stress resets to 50 and Health drops by 20. A second burnout ends the game.
3. **Getting sick:** while Health is below 30, there is a 25% chance each day of the "Fever" event, which costs one full day.
4. **Lonely:** while Social is below 15, all stress gains are 25% higher. Above 70, they are 15% lower.
5. **No money:** while Money is below 0, the student skips proper meals: Energy is capped at 60 and Health drops by 3 a day. Seven days in a row below 0 ends the game.
6. **Overnight recovery:** every night gives +25 Energy. If the Night slot itself was Sleep, it gives +45 instead.
7. **Daily wear:** every class day adds +2 Stress just from being on campus.
8. **Limits:** every stat is clamped to its range after each change, so nothing goes above 100 or below 0 (except Money).

## 5. Time system

One semester = **14 weeks**, one turn = **one week**. A full game takes about 20–30 minutes, short enough to replay and to demo.

### Days and slots

- Class days are **Sunday to Thursday**; **Friday and Saturday** are the weekend.
- Each day has **4 slots**: Morning (8–11 am), Noon (11 am–2 pm), Afternoon (2–5 pm), Night (7–11 pm).
- A week therefore has 28 slots. About 10 are fixed classes; the player fills the other 18.
- Planner shortcuts: **Copy last week** and **Fill empty slots with Sleep**, so planning takes under a minute.

### Fixed class routine (example)

| Day | Morning | Noon | Afternoon | Night |
| --- | --- | --- | --- | --- |
| Sunday | CSE 201 OOP | MAT 205 Discrete Math | free | free |
| Monday | CSE 203 Data Structures | CSE 202 OOP Lab | CSE 202 OOP Lab | free |
| Tuesday | ENG 101 English | CSE 201 OOP | free | free |
| Wednesday | MAT 205 Discrete Math | CSE 203 Data Structures | free | free |
| Thursday | ENG 101 English | free | free | free |
| Friday | free | free | free | free |
| Saturday | free | free | free | free |

### The semester calendar

| Week | What happens |
| --- | --- |
| 1–2 | Classes; easy start; club recruitment event |
| 3 | Class Test 1 in every theory course |
| 5 | Class Test 2 |
| 6 | Assignment 1 due (Thursday) |
| 7 | **Midterm week**: no classes; one exam each morning Sunday–Wednesday; lab viva on Thursday |
| 8–9 | Classes; family calls about midterm results |
| 10 | Class Test 3 |
| 11 | Campus festival week (optional volunteering) |
| 12 | Assignment 2 due (Thursday) |
| 13 | Last classes; seniors share old question papers |
| 14 | **Final exam week**: one exam each morning Sunday–Thursday (lab final included) |

### Playing a week

1. The player fills the weekly planner and presses **Play Week**.
2. The server runs the week slot by slot, applying each action and the daily rules from section 4.
3. Before each slot it rolls for random events (section 8). If an event needs a decision, the simulation **pauses** and the player sees a choice card.
4. After the choice, the simulation continues from where it stopped.
5. At the end of the week the player sees a summary: stat changes, money in and out, knowledge per course, marks received, and next week's deadlines.

## 6. Actions

Thirteen actions fill the planner. Each takes one slot unless stated, costs energy, and changes other stats. Knowledge gains are **before** the efficiency multiplier from section 4.

| Action | When allowed | Energy | Stress | Money | Other effects |
| --- | --- | --- | --- | --- | --- |
| Attend class | Its scheduled slot only | −10 | +2 | — | Knowledge in that course +3, attendance +1 |
| Attend lab | Monday Noon + Afternoon (2 slots) | −15 | +3 | — | Lab knowledge +6, a lab report is now due next Monday |
| Self-study (pick a course) | Any free slot | −12 | +4 | — | Knowledge +7 |
| Group study in library (pick a course) | Morning, Noon, Afternoon; needs Social ≥ 20 | −10 | +1 | — | Knowledge +6 in that course and +2 in a random other course, Social +4 |
| Work on assignment / lab report (pick one) | Any free slot | −12 | +5 | — | Progress +30% (scaled by efficiency); quality = average efficiency of the slots used |
| Tuition job | Its agreed slots (e.g. Sun, Tue, Thu Night) | −15 | +4 | +Tk 600 | Missing a session: guardian trust −1; 3 misses and you lose the job |
| Look for a tuition | Any free slot | −5 | +2 | — | 30% chance to get a job with 3 sessions a week |
| Sleep / nap | Any free slot | Nap +20, Night sleep (see rule 6) | −3 | — | — |
| Adda at the tea stall | Any free slot | −3 | −12 | −Tk 30 | Social +8 |
| Club activity | Afternoon or Night | −8 | −5 | — | Social +6, CV points +1 |
| Exercise / walk | Morning or Afternoon | −6 | −8 | — | Health +6 |
| Scroll phone | Any free slot | +2 | −4 | — | Nothing else. Three in a row shows "Where did the time go?" |
| Visit doctor | Any free slot | −5 | — | −Tk 400 | Health +25, ends the Fever event |

**Going home for the weekend** (hall and mess residents only, Friday): takes all of Friday and Saturday, Stress −20, Social +5, family gives an extra Tk 500.

**Skipping class** is simply putting something else in a class slot. It saves energy but loses attendance and the +3 knowledge.

### Example: one Tuesday

A hall resident with Energy 70 and Stress 40 attends the two fixed classes (ENG 101 in the Morning, CSE 201 at Noon), self-studies MAT 205 in the Afternoon and goes to tuition at Night.

| Slot | Action | Energy after | Stress after | Notes |
| --- | --- | --- | --- | --- |
| Start of day |  | 70 | 40 | +2 Stress for a class day → 42 |
| Morning | ENG 101 class | 60 | 44 | efficiency 0.85 × 1.0 → ENG knowledge +2.6 |
| Noon | CSE 201 class | 50 | 46 | efficiency 0.80 → OOP knowledge +2.4 |
| Afternoon | Self-study MAT 205 | 38 | 50 | efficiency 0.75 → Math knowledge +5.3 |
| Night | Tuition | 23 | 54 | +Tk 600 |
| Overnight |  | 48 | 54 | +25 Energy (Night slot was not sleep) |

The player can see that Wednesday will start tired, so the next Afternoon might be better spent on a nap.

## 7. Courses, assessments and grading

The student takes five courses worth 13.5 credits. Marks come from attendance, class tests, assignments, a midterm and a final, and are turned into letter grades with the UGC uniform grading scale used by many Bangladeshi universities.

### Courses

| Code | Course | Credits | Learning speed | Notes |
| --- | --- | --- | --- | --- |
| CSE 201 | Object Oriented Programming | 3.0 | ×1.0 | Normal |
| CSE 202 | OOP Lab | 1.5 | ×1.0 | Weekly lab reports instead of class tests |
| CSE 203 | Data Structures | 3.0 | ×0.9 | Harder |
| MAT 205 | Discrete Mathematics | 3.0 | ×0.85 | Hardest; forgets faster (−3 per untouched week) |
| ENG 101 | English Communication | 3.0 | ×1.1 | Easiest |

"Learning speed" multiplies every knowledge gain in that course.

### Mark distribution

| Theory course (100) | Marks |  | Lab course (100) | Marks |
| --- | --- | --- | --- | --- |
| Attendance | 10 |  | Attendance | 10 |
| Class tests (best 2 of 3) | 15 |  | Lab reports (12 × 2.5) | 30 |
| Assignments (2 × 5) | 10 |  | Lab viva (week 7) | 20 |
| Midterm | 25 |  | Lab final (week 14) | 40 |
| Final | 40 |  |  |  |

### How a test is marked

Every class test and exam has a **knowledge target**: the knowledge a well-prepared student would have by that point.

| Test | Week | Target knowledge |
| --- | --- | --- |
| Class Test 1 | 3 | 20 |
| Class Test 2 | 5 | 35 |
| Midterm / lab viva | 7 | 50 |
| Class Test 3 | 10 | 70 |
| Final / lab final | 14 | 90 |

```latex
\text{performance} = \min\left(1,\ \frac{\text{knowledge}}{\text{target}}\right) \times \text{examDayFactor} \times \text{luck}
```

- examDayFactor = 0.7 + 0.3 × Energy / 100, then ×0.85 if Stress is above 80 on that morning.
- luck = a random number between 0.9 and 1.1 (from the save's seed, so a reload gives the same result).
- performance is capped at 1.0; marks = maximum marks × performance.

**Assignments and lab reports:** marks = maximum × quality if progress reached 100% by the deadline; half marks if up to 2 days late; zero after that.

**Attendance:** marks = 10 × classes attended / classes held. Game rule: below 60% attendance the student is **barred** from that course's final and gets 0 in it.

### Letter grades

The game uses the UGC uniform grading scale (as published by [Metropolitan University, Sylhet](https://metrouni.edu.bd/sites/academic-information/examination)):

| Marks | Grade | Grade point |
| --- | --- | --- |
| 80 and above | A+ | 4.00 |
| 75 to less than 80 | A | 3.75 |
| 70 to less than 75 | A− | 3.50 |
| 65 to less than 70 | B+ | 3.25 |
| 60 to less than 65 | B | 3.00 |
| 55 to less than 60 | B− | 2.75 |
| 50 to less than 55 | C+ | 2.50 |
| 45 to less than 50 | C | 2.25 |
| 40 to less than 45 | D | 2.00 |
| Less than 40 | F | 0.00 |

```latex
\text{GPA} = \frac{\sum (\text{grade point} \times \text{credits})}{\sum \text{credits}}
```

The grading scale sits behind a `GradingPolicy` interface, so a university that uses a different scale only needs one new class.

### Example: OOP result

| Part | Score |
| --- | --- |
| Attendance (22 of 24 classes) | 9.2 / 10 |
| Class tests (11 and 13 of 15; best two averaged) | 12.0 / 15 |
| Assignments (4.0 + 4.5) | 8.5 / 10 |
| Midterm | 19.0 / 25 |
| Final | 30.0 / 40 |
| **Total** | **78.7 → A (3.75)** |

## 8. Random events

Events are what make each run a story. Before each slot the engine checks every event whose conditions match and rolls its chance; at most one event fires per slot and at most three per day. Events with choices pause the week until the player decides.

| # | Event | When it can happen (chance) | Choices and effects |
| --- | --- | --- | --- |
| 1 | **Surprise quiz** | Any attended class (10%) | No choice. Marked like a class test with target = current week × 6; adds up to +2 bonus marks to that course |
| 2 | **Load-shedding** | Night slot, hall or mess residents (20%) | Study by phone torch: action still happens at ×0.6 efficiency, Energy −5 more · Give up and sleep: the slot becomes Sleep |
| 3 | **Road blockade** | Class day morning (5%) | No choice. All classes that day are cancelled (no attendance lost); day scholars get the whole day free, others get an adda bonus (Stress −10) |
| 4 | **Teacher absent** | Any class (8%) | No choice. Slot becomes free; class does not count as held |
| 5 | **Traffic jam** | Day scholar, Morning class (15%) | No choice. Arrive late: attendance not counted, Stress +5 |
| 6 | **Group project freeloader** | Week 9, once | Do their part: Energy −20, assignment quality +10% · Tell the teacher: Social −10, 50% chance the teacher splits marks fairly · Ignore it: assignment 2 loses 1.5 marks |
| 7 | **Friend wants your notes** | Exam weeks (30% per day) | Share: Social +10 · Refuse: Social −8, Stress −2 |
| 8 | **Birthday treat** | Any evening (6%) | Go: −Tk 300, Stress −15, Social +12, Night slot used · Skip: Social −5 |
| 9 | **Fever** | Health below 30 (25% per day) | Visit doctor: −Tk 400, lose 1 day, Health +25 · Rest at home: lose 2 days, Health +15 |
| 10 | **Guardian asks for extra classes** | Tuition holders, week 6 or 12 (50%) | Accept: +Tk 1,200, two extra Night tuition sessions this week · Decline: guardian trust −1 |
| 11 | **Rain and waterlogging** | Weeks 2–5 (monsoon), class day (10%) | Day scholars and mess residents: commute Energy cost doubled, 50% chance to miss the Morning class |
| 12 | **Campus festival** | Week 11, once | Volunteer: 2 Afternoon slots used, Stress −15, Social +15, CV +2 · Just enjoy: Stress −10 · Skip: nothing |
| 13 | **Family calls about the midterm** | Week 8, once | No choice. Midterm average below 50%: Stress +10 · Above 70%: Stress −10 and +Tk 500 gift |
| 14 | **Senior's old question papers** | Week 13, Social ≥ 50 (100%) | Pick one course: +8 effective knowledge in that course's final |
| 15 | **Laptop breaks** | Any day (2%) | Pay Tk 3,000 to repair · Borrow a friend's: Social −5, assignment work ×0.7 for one week |
| 16 | **Noisy room-mate** | Hall or mess, any night (8%) | Buy earplugs: −Tk 100, never again · Put up with it: overnight Energy −15 for 2 nights |
| 17 | **Club recruitment** | Week 1 or 2, once | Join a club: Club activity unlocked, Social +5 · Not now: can join later through the club page |
| 18 | **Exam stress night** | Night before any exam, Stress ≥ 70 (50%) | Stay up revising: Knowledge +3 in that course, Energy −20 · Sleep early: Stress −10 |

All event definitions live in the database, so new events can be added from the admin page without changing code (as long as they use existing effect types).

## 9. Endings, achievements and game modes

Every game ends with a marksheet and a title, so even a bad semester gives the player something to laugh about and a reason to try again.

### Result titles

| GPA | Title |
| --- | --- |
| 3.75 – 4.00 | Dean's List |
| 3.50 – 3.74 | Topper Material |
| 3.00 – 3.49 | Solid Student |
| 2.50 – 2.99 | Survivor |
| 2.00 – 2.49 | Barely Made It |
| Any F grade | Retake Club Member |
| Game over by burnout | Went Home Early |
| Game over by money | Couldn't Pay the Mess Bill |

A Scholarship Holder who finishes below 3.50 gets the extra line "Scholarship lost".

### Achievements

| Achievement | How to earn it |
| --- | --- |
| Perfect Attendance | Attend every class held in the semester |
| Night Owl Scholar | Study in 30 Night slots |
| Tuition Tycoon | Earn Tk 20,000 from tuition in one semester |
| Social Star | Reach Social 100 |
| Zen Master | Never go above 50 Stress |
| Last-Minute Hero | Submit an assignment on its deadline day with quality ≥ 80% |
| Comeback Kid | Midterm average below 50%, final GPA ≥ 3.00 |
| Monsoon Survivor | Day scholar who never missed a class because of rain |
| Never Late to Tuition | Keep a tuition job all semester without missing a session |
| Club Legend | Collect 15 CV points |

### Game modes

| Mode | Description | Must-have or bonus |
| --- | --- | --- |
| Normal semester | Everything in this document | Must-have |
| Hard mode | Events twice as likely, family money −30%, targets +10 | Bonus |
| Daily challenge | Same seed, character and events for every player that day; separate leaderboard | Bonus |
| Full degree | Play 8 semesters in a row; CGPA carries over; failed courses must be retaken | Bonus |

## 10. Screens and UI

Ten screens plus an admin page, built with plain HTML, CSS and JavaScript (or Thymeleaf), served by Spring Boot. No canvas or animation is needed; the game is cards, bars, tables and one planner grid.

| Screen | What it shows | Key interactions |
| --- | --- | --- |
| Login / Register | Simple forms | Create account, log in |
| Main menu | Continue, New game, Leaderboard, Achievements | Resume a saved semester |
| Character creation | Living situation cards, trait cards, name field | Pick 1 living situation and 2 traits; shows starting money and stats |
| Dashboard (home of each week) | Stat bars, money, week number, deadlines this week, last week's summary | Go to planner, course page, play week |
| Weekly planner | 7 × 4 grid; class slots locked in grey; action palette on the side | Click a slot and pick an action (or drag); Copy last week; Fill with sleep; shows predicted energy at each slot |
| Week playback | Day-by-day log ("Tue Noon: CSE 201 class, +2.4 OOP") | Event choice cards pop up and pause the log |
| Course page | Knowledge bar per course, attendance %, marks so far, upcoming tests | Read only |
| Exam results | Marks for each test as it happens, with a short comment | Continue |
| Semester result | Marksheet (marks, letter grade, grade point per course), GPA, title, achievements earned | Save to leaderboard, New game |
| Leaderboard | Top GPAs; filter by living situation | Read only |
| Admin (bonus) | Events and courses tables | Add or edit events and courses |

### Weekly planner layout

```
        Morning        Noon            Afternoon        Night
Sun   [CSE201 class] [MAT205 class]  [ Self-study ▾ ] [ Tuition     ]
Mon   [CSE203 class] [ OOP Lab ===================] [ Lab report ▾]
Tue   [ENG101 class] [CSE201 class]  [ Group study ▾] [ Tuition     ]
Wed   [MAT205 class] [CSE203 class]  [ Nap          ] [ Self-study ▾]
Thu   [ENG101 class] [ Adda        ] [ Club         ] [ Tuition     ]
Fri   [ Sleep      ] [ Exercise    ] [ Assignment ▾ ] [ Sleep       ]
Sat   [ Self-study▾] [ Adda        ] [ Self-study ▾ ] [ Sleep       ]

Predicted Energy  Sun 80→58   Mon 58→41 ⚠   Tue ...     [Copy last week] [Play Week ▶]
```

The energy forecast is a big help for players: it is computed in JavaScript from the same numbers as section 6, but the server always does the real calculation.

## 11. OOP class design and design patterns

The engine has five class families (activities, living situations, traits, assessments, events) and one simulator that drives them through polymorphic calls. Keep all of it in a `game` package with no Spring annotations.

### Class families

| Family | Base type | Subclasses | What changes per subclass |
| --- | --- | --- | --- |
| Activities | `abstract class Activity` | `AttendClass`, `AttendLab`, `SelfStudy`, `GroupStudy`, `WorkOnAssignment`, `TuitionSession`, `LookForTuition`, `Sleep`, `Adda`, `ClubActivity`, `Exercise`, `ScrollPhone`, `VisitDoctor` | Costs, when allowed, the effect |
| Living situations | `abstract class LivingSituation` | `HallResident`, `DayScholar`, `MessResident` | Income, costs, daily effects, which events can happen |
| Traits | `interface Trait` | `EarlyBird`, `NightOwl`, `Bookworm`, `SocialButterfly`, `CalmMind`, `TuitionPro`, `ScholarshipHolder`, `Procrastinator` | Multipliers on gains and stress |
| Assessments | `abstract class Assessment`, `abstract class ExamAssessment` | `ClassTest`, `Midterm`, `FinalExam`, `Assignment`, `LabReport`, `AttendanceMark` | How marks are calculated |
| Events | `abstract class RandomEvent` | One class per event in section 8, e.g. `LoadSheddingEvent`, `FeverEvent` | When it can happen, its choices |
| Event effects | `interface Effect` | `StatEffect`, `MoneyEffect`, `KnowledgeEffect`, `SkipSlotsEffect` | What a choice does |
| Grading | `interface GradingPolicy` | `UgcGradingPolicy` | Marks to letter grade |
| Core |  | `Student`, `StudentBuilder`, `Course`, `CourseProgress`, `ClassRoutine`, `WeekPlan`, `SimContext`, `EventEngine`, `WeekSimulator`, `SemesterPhase` |  |

### Design patterns

| Pattern | Where | Why |
| --- | --- | --- |
| Template Method | `Activity.perform()` and `ExamAssessment.mark()` are `final`; subclasses fill in one step | Every action pays costs the same way; every exam uses the same formula with small changes |
| Strategy | `GradingPolicy`, `LivingSituation`, `Trait` | Swap the grading scale or the player's lifestyle without touching the engine |
| Observer | `StatListener`: `BurnoutWatcher`, `SicknessWatcher`, `AchievementTracker` | Stat changes trigger burnout, sickness and achievements without the activities knowing about them |
| State | `SemesterPhase` (class week, midterm week, final week, finished) | What the week allows (classes, exams) depends on the phase |
| Factory | `ActivityFactory`, `EventFactory` | Turn a planner cell or a database row into the right object |
| Builder | `StudentBuilder` | Character creation has many options and rules (two traits, no Early Bird + Night Owl) |
| Command | `Effect` objects inside an event choice | A choice is just a list of effects to run, so events can be stored as data |

### Student: encapsulation and observers

```java
public enum StatType { ENERGY, STRESS, HEALTH, SOCIAL }

public interface StatListener {
    void onChange(Student s, StatType type, int oldValue, int newValue);
}

public class Student {
    private final String name;
    private final LivingSituation living;
    private final List<Trait> traits;
    private final EnumMap<StatType, Integer> stats = new EnumMap<>(StatType.class);
    private final Map<String, CourseProgress> courses = new LinkedHashMap<>();
    private final List<StatListener> listeners = new ArrayList<>();
    private int money;
    private int burnouts;

    Student(StudentBuilder b) { /* copy fields from the builder; only the builder creates students */ }

    public int get(StatType t) { return stats.get(t); }

    /** The only way a stat changes: clamps to 0..100 and notifies listeners. */
    public void change(StatType t, int delta) {
        if (t == StatType.STRESS && delta > 0) delta = (int) Math.round(delta * stressGainMultiplier());
        int old = stats.get(t);
        int now = Math.max(0, Math.min(100, old + delta));
        stats.put(t, now);
        if (now != old) for (StatListener l : listeners) l.onChange(this, t, old, now);
    }

    public void earn(int taka)  { money += taka; }
    public void spend(int taka) { money -= taka; }      // may go below 0; the "broke" rule handles it

    public double efficiency(ActivityType type, TimeSlot slot) {
        double energyFactor = 0.5 + get(StatType.ENERGY) / 200.0;
        int s = get(StatType.STRESS);
        double stressFactor = s <= 20 ? 0.9 : s <= 60 ? 1.0 : s <= 80 ? 0.8 : 0.6;
        double traitFactor = 1.0;
        for (Trait t : traits) traitFactor *= t.gainMultiplier(type, slot);
        return energyFactor * stressFactor * traitFactor * living.slotMultiplier(slot);
    }

    private double stressGainMultiplier() {
        double m = 1.0;
        for (Trait t : traits) m *= t.stressGainMultiplier();
        int social = get(StatType.SOCIAL);
        if (social < 15) m *= 1.25; else if (social > 70) m *= 0.85;
        return m;
    }

    public CourseProgress course(String code) { return courses.get(code); }
    public void addListener(StatListener l) { listeners.add(l); }
    public void burnOut() { burnouts++; }
    public int getBurnouts() { return burnouts; }
}

public class BurnoutWatcher implements StatListener {
    @Override public void onChange(Student s, StatType t, int oldV, int newV) {
        if (t == StatType.STRESS && newV == 100) s.burnOut();   // simulator checks burnouts after each slot
    }
}
```

### Activities: Template Method

```java
public abstract class Activity {
    private final ActivityType type;
    private final int energyChange, stressChange;      // negative energyChange = cost

    protected Activity(ActivityType type, int energyChange, int stressChange) {
        this.type = type; this.energyChange = energyChange; this.stressChange = stressChange;
    }

    /** Same steps for every action; subclasses only decide canPerform() and applyEffect(). */
    public final String perform(Student s, SimContext ctx) {
        if (!canPerform(s, ctx)) return type + " not possible now";
        double eff = s.efficiency(type, ctx.slot());    // read before paying the cost
        s.change(StatType.ENERGY, energyChange);
        s.change(StatType.STRESS, stressChange);
        return applyEffect(s, ctx, eff);
    }

    protected boolean canPerform(Student s, SimContext ctx) { return true; }
    protected abstract String applyEffect(Student s, SimContext ctx, double efficiency);
}

public class SelfStudy extends Activity {
    private final String courseCode;
    public SelfStudy(String courseCode) { super(ActivityType.SELF_STUDY, -12, +4); this.courseCode = courseCode; }
    @Override protected String applyEffect(Student s, SimContext ctx, double eff) {
        double gained = s.course(courseCode).learn(7 * eff);   // learn() applies course speed, clamps to 100
        return String.format("Self-study %s: +%.1f", courseCode, gained);
    }
}

public class AttendClass extends Activity {
    private final String courseCode;
    public AttendClass(String courseCode) { super(ActivityType.ATTEND_CLASS, -10, +2); this.courseCode = courseCode; }
    @Override protected boolean canPerform(Student s, SimContext ctx) {
        return ctx.phase().allowsClasses() && ctx.routine().isClassSlot(courseCode, ctx.day(), ctx.slot());
    }
    @Override protected String applyEffect(Student s, SimContext ctx, double eff) {
        CourseProgress p = s.course(courseCode);
        p.attend();
        return String.format("Attended %s: +%.1f", courseCode, p.learn(3 * eff));
    }
}

public class TuitionSession extends Activity {
    public TuitionSession() { super(ActivityType.TUITION, -15, +4); }
    @Override protected boolean canPerform(Student s, SimContext ctx) {
        return s.getTuitionJob() != null && s.getTuitionJob().isSession(ctx.day(), ctx.slot());
    }
    @Override protected String applyEffect(Student s, SimContext ctx, double eff) {
        s.earn(600);
        return "Tuition: +Tk 600";
    }
}
```

### Living situations and traits: Strategy

```java
public abstract class LivingSituation {
    public abstract int weeklyIncome();
    public abstract int weeklyCost();
    public void onDayStart(Student s, boolean classDay) { }
    public double slotMultiplier(TimeSlot slot) { return 1.0; }
    public abstract Set<String> eventTags();          // e.g. "HALL", "COMMUTE"
}

public class DayScholar extends LivingSituation {
    public int weeklyIncome() { return 700; }
    public int weeklyCost()   { return 700; }
    @Override public void onDayStart(Student s, boolean classDay) {
        if (classDay) s.change(StatType.ENERGY, -15);  // commute
        s.change(StatType.STRESS, -2);                  // family support
        s.change(StatType.HEALTH, +1);                  // home food
    }
    public Set<String> eventTags() { return Set.of("COMMUTE", "FAMILY"); }
}

public interface Trait {
    default double gainMultiplier(ActivityType type, TimeSlot slot) { return 1.0; }
    default double stressGainMultiplier() { return 1.0; }
    default void onStart(Student s) { }
}

public class NightOwl implements Trait {
    @Override public double gainMultiplier(ActivityType type, TimeSlot slot) {
        return slot == TimeSlot.NIGHT ? 1.2 : slot == TimeSlot.MORNING ? 0.8 : 1.0;
    }
}
```

### Assessments and grading

```java
public abstract class ExamAssessment extends Assessment {
    private final double target;                       // knowledge target from section 7

    /** Template Method: one formula for every test; subclasses tweak two steps. */
    @Override public final double mark(Student s, CourseProgress p, Random rng) {
        if (isBarred(p)) return 0;
        double ready = Math.min(1.0, effectiveKnowledge(p) / target);
        double day = 0.7 + 0.3 * s.get(StatType.ENERGY) / 100.0;
        if (s.get(StatType.STRESS) > 80) day *= 0.85;
        double luck = 0.9 + rng.nextDouble() * 0.2;
        return maxMarks * Math.min(1.0, ready * day * luck);
    }
    protected boolean isBarred(CourseProgress p) { return false; }
    protected double effectiveKnowledge(CourseProgress p) { return p.getKnowledge(); }
}

public class FinalExam extends ExamAssessment {
    @Override protected boolean isBarred(CourseProgress p) { return p.attendanceRate() < 0.60; }
    @Override protected double effectiveKnowledge(CourseProgress p) {
        return p.getKnowledge() + p.getOldQuestionBonus();   // from the "senior's question papers" event
    }
}

public record Grade(String letter, double point) {}

public interface GradingPolicy { Grade gradeFor(double marks); }

public class UgcGradingPolicy implements GradingPolicy {
    private static final int[]    MIN    = {80, 75, 70, 65, 60, 55, 50, 45, 40};
    private static final String[] LETTER = {"A+", "A", "A-", "B+", "B", "B-", "C+", "C", "D"};
    private static final double[] POINT  = {4.00, 3.75, 3.50, 3.25, 3.00, 2.75, 2.50, 2.25, 2.00};

    @Override public Grade gradeFor(double marks) {
        long rounded = Math.round(marks);
        for (int i = 0; i < MIN.length; i++)
            if (rounded >= MIN[i]) return new Grade(LETTER[i], POINT[i]);
        return new Grade("F", 0.00);
    }
}
```

### Events: data-driven choices (Command)

```java
public interface Effect { void apply(Student s, SimContext ctx); }

public record StatEffect(StatType stat, int delta) implements Effect {
    public void apply(Student s, SimContext ctx) { s.change(stat, delta); }
}
public record MoneyEffect(int taka) implements Effect {
    public void apply(Student s, SimContext ctx) { if (taka >= 0) s.earn(taka); else s.spend(-taka); }
}
public record SkipSlotsEffect(int slots) implements Effect {
    public void apply(Student s, SimContext ctx) { ctx.skipNextSlots(slots); }
}

public record EventChoice(String label, List<Effect> effects) {
    public void choose(Student s, SimContext ctx) { effects.forEach(e -> e.apply(s, ctx)); }
}

public abstract class RandomEvent {
    public abstract String code();
    public abstract double chance();
    public abstract boolean canHappen(Student s, SimContext ctx);
    public abstract List<EventChoice> choices();     // empty = no decision needed
    public void applyAutomatic(Student s, SimContext ctx) { }
}

public class LoadSheddingEvent extends RandomEvent {
    public String code() { return "LOAD_SHEDDING"; }
    public double chance() { return 0.20; }
    public boolean canHappen(Student s, SimContext ctx) {
        return ctx.slot() == TimeSlot.NIGHT && s.getLiving().eventTags().contains("NIGHT_POWER");
    }
    public List<EventChoice> choices() {
        return List.of(
            new EventChoice("Study by phone torch", List.of(new StatEffect(StatType.ENERGY, -5))),
            new EventChoice("Give up and sleep",    List.of(new SkipSlotsEffect(1))));
    }
}
```

The torch choice also sets a 0.6 efficiency penalty on the current slot through `ctx`; that detail is left out above to keep it short.

### The week simulator: pause and resume

```java
public class WeekSimulator {
    private final EventEngine events;
    private final ActivityFactory factory;

    public WeekResult run(GameState g, WeekPlan plan, Random rng) {
        while (!g.cursor().isEndOfWeek()) {
            SimContext ctx = g.contextAtCursor();
            if (ctx.isFirstSlotOfDay()) startDay(g, ctx);           // living-situation effects, exams

            if (!g.isResumingAfterChoice()) {
                Optional<RandomEvent> ev = events.roll(g.student(), ctx, rng);
                if (ev.isPresent() && !ev.get().choices().isEmpty()) {
                    g.setPendingEvent(ev.get().code());
                    return WeekResult.paused(g.log(), ev.get());   // the player must choose
                }
                ev.ifPresent(e -> e.applyAutomatic(g.student(), ctx));
            }
            g.setResumingAfterChoice(false);

            if (!ctx.isSkipped()) {
                Activity a = factory.create(plan.at(ctx.day(), ctx.slot()));
                g.log(a.perform(g.student(), ctx));             // polymorphic call
            }
            if (ctx.slot() == TimeSlot.NIGHT) endDay(g, ctx);     // overnight recovery, broke check
            if (g.isGameOver()) return WeekResult.gameOver(g.log());
            g.cursor().advance();
        }
        endWeek(g);   // income, costs, forgetting, phase change
        return WeekResult.finished(g.log());
    }

    public WeekResult resume(GameState g, WeekPlan plan, int choiceIndex, Random rng) {
        RandomEvent ev = events.byCode(g.getPendingEvent());
        ev.choices().get(choiceIndex).choose(g.student(), g.contextAtCursor());
        g.setPendingEvent(null);
        g.setResumingAfterChoice(true);                         // don't roll again for this slot
        return run(g, plan, rng);
    }
}
```

### Phase: State

```java
public enum SemesterPhase {
    CLASS_WEEK(true, false), MIDTERM_WEEK(false, true), FINAL_WEEK(false, true), FINISHED(false, false);

    private final boolean classes, exams;
    SemesterPhase(boolean classes, boolean exams) { this.classes = classes; this.exams = exams; }
    public boolean allowsClasses() { return classes; }
    public boolean hasExams()      { return exams; }

    public static SemesterPhase forWeek(int week) {
        if (week > 14) return FINISHED;
        if (week == 7) return MIDTERM_WEEK;
        if (week == 14) return FINAL_WEEK;
        return CLASS_WEEK;
    }
}
```

### Character creation: Builder

```java
public class StudentBuilder {
    private String name;
    private LivingSituation living;
    private final List<Trait> traits = new ArrayList<>();

    public StudentBuilder name(String n) { this.name = n; return this; }
    public StudentBuilder livesIn(LivingSituation l) { this.living = l; return this; }
    public StudentBuilder trait(Trait t) {
        if (traits.size() == 2) throw new IllegalStateException("Only two traits allowed");
        traits.add(t);
        return this;
    }
    public Student build() {
        boolean early = traits.stream().anyMatch(t -> t instanceof EarlyBird);
        boolean night = traits.stream().anyMatch(t -> t instanceof NightOwl);
        if (early && night) throw new IllegalStateException("Early Bird and Night Owl can't be combined");
        if (name == null || living == null) throw new IllegalStateException("Name and living situation are required");
        Student s = new Student(this);
        traits.forEach(t -> t.onStart(s));
        return s;
    }
}
```

### Where the four OOP pillars show

- **Encapsulation:** stats change only through `Student.change()`, which clamps values and applies stress modifiers.
- **Inheritance:** 13 activities extend `Activity`; 3 living situations extend `LivingSituation`; exams extend `ExamAssessment`.
- **Polymorphism:** the simulator calls `activity.perform()` and `event.choices()` without knowing the subclass.
- **Abstraction:** `Activity`, `LivingSituation`, `Assessment` and `RandomEvent` are abstract; `Trait`, `Effect`, `GradingPolicy` and `StatListener` are interfaces.

## 12. Spring Boot back end

The usual layers: controllers → services → repositories, with the `game` engine used by the service. The database holds content (courses, events), the player's saved semester, and results.

### Database tables

| Table | Main columns | Notes |
| --- | --- | --- |
| `users` | id, username, email, password\_hash, role | BCrypt passwords; USER or ADMIN |
| `courses` | code, name, credits, learning\_speed, forget\_rate, is\_lab | Seeded at start-up |
| `class_routine` | course\_code, day, slot | The fixed timetable in section 5 |
| `event_definitions` | code, title, description, chance, min\_week, max\_week, required\_tag, condition\_type | One row per event |
| `event_choices` | id, event\_code, label, sort\_order |  |
| `choice_effects` | id, choice\_id, effect\_type (STAT / MONEY / KNOWLEDGE / SKIP), target, amount | Turned into `Effect` objects by `EventFactory` |
| `game_saves` | id, user\_id, name, living, trait1, trait2, week, day, slot, energy, stress, health, social, money, burnouts, days\_broke, seed, pending\_event, status, created\_at | One row per semester played |
| `course_progress` | save\_id, course\_code, knowledge, attended, held, assignment1\_progress, assignment2\_progress, old\_question\_bonus | One row per course per save |
| `assessment_results` | save\_id, course\_code, assessment, week, marks, max\_marks | Every test and assignment mark |
| `week_plans` | save\_id, week, plan\_json | 28 slot actions as JSON |
| `event_log` | save\_id, week, day, slot, event\_code, choice\_index | For the week playback screen |
| `results` | save\_id, user\_id, gpa, title, living, finished\_at | Leaderboard |
| `user_achievements` | user\_id, achievement\_code, earned\_at |  |

### REST API

| Method | URL | What it does |
| --- | --- | --- |
| POST | `/api/auth/register`, `/api/auth/login`, `/api/auth/logout` | Accounts (Spring Security, session cookie) |
| GET | `/api/options` | Living situations, traits and courses for the creation screen |
| POST | `/api/saves` | Create a new semester: `{ "name", "living", "traits": [..] }` |
| GET | `/api/saves` | My saved semesters |
| GET | `/api/saves/{id}` | Dashboard data: stats, money, week, deadlines, course progress |
| GET | `/api/saves/{id}/routine` | Fixed class slots for the planner |
| PUT | `/api/saves/{id}/weeks/{week}/plan` | Save the week's plan (validated: classes in class slots, tuition in tuition slots) |
| POST | `/api/saves/{id}/weeks/{week}/play` | Run the week; returns the log, and either FINISHED, PAUSED (with the event) or GAME\_OVER |
| POST | `/api/saves/{id}/events/choice` | `{ "choiceIndex": 1 }`: apply the choice and continue the week |
| GET | `/api/saves/{id}/result` | Marksheet, GPA, title, achievements (after week 14) |
| GET | `/api/leaderboard?living=HALL` | Top 10 GPAs |
| GET | `/api/achievements` | My achievements |
| CRUD | `/api/admin/events`, `/api/admin/courses` | Admin content editing (bonus) |

### Example: playing a week that pauses on an event

```json
POST /api/saves/12/weeks/4/play

{ "status": "PAUSED",
  "log": [
    "Sun Morning: Attended CSE 201: +2.6",
    "Sun Noon: Attended MAT 205: +2.1",
    "Sun Afternoon: Self-study CSE 203: +5.4" ],
  "event": { "code": "LOAD_SHEDDING",
             "title": "Load-shedding!",
             "text": "The lights go out in your hall room. It's 8 pm.",
             "choices": [ "Study by phone torch", "Give up and sleep" ] },
  "stats": { "energy": 41, "stress": 47, "health": 78, "social": 36, "money": 5240 } }
```

The browser shows the choice card. When the player picks one, it calls `/events/choice` and receives the rest of the week in the same format.

### Rules the server always checks

- The save belongs to the logged-in user (`findByIdAndUserId`), otherwise 404.
- A week can only be played when it is the save's current week and no event is pending.
- The plan is valid: every class slot holds the class or a deliberate skip; tuition only in tuition slots; Club only after joining a club.
- All random numbers come from `new Random(seed + week * 1000 + day * 10 + slot)`, so replaying from the same save gives the same result and nobody can reroll by refreshing.

## 13. Scope and build plan

The must-have list is a full, playable single semester. Everything else waits until that works end to end.

### Must-have vs bonus

| Area | Must-have | Bonus |
| --- | --- | --- |
| Character | 3 living situations, 8 traits | Avatar picker |
| Actions | All 13 in section 6 | Freelancing, part-time café job |
| Courses | 5 courses, all assessments, UGC grading | Choose your own courses at registration |
| Events | At least 12 of the 18 in section 8 | All 18; admin event editor |
| Endings | Result titles, game-over endings | Achievements |
| Modes | Normal semester | Hard mode, daily challenge, full degree |
| Accounts | Register, login, saves, leaderboard | Profile page |
| UI | All screens in section 10 | Drag-and-drop planner, energy forecast |

### 12-week build plan

**Week 1 — Design**

- [ ] Agree on all numbers in sections 3–8 (they can change later; they live in data files)
- [ ] Create the Spring Boot project and GitHub repo
- [ ] Draw the UML class diagram and ER diagram

**Weeks 2–3 — Core engine**

- [ ] `Student`, stats, `StudentBuilder`, living situations, traits
- [ ] `Activity` and all 13 subclasses, `ActivityFactory`
- [ ] `Course`, `CourseProgress`, forgetting rule
- [ ] JUnit tests for efficiency, stat limits, every activity

**Week 4 — Simulation**

- [ ] `WeekPlan`, `ClassRoutine`, `SimContext`, `WeekSimulator` (no events yet)
- [ ] Daily rules: overnight recovery, broke, burnout, sickness (observers)
- [ ] Tests: a full week with a fixed plan gives the expected numbers

**Week 5 — Assessments and grading**

- [ ] Class tests, midterm, final, assignments, lab reports, attendance
- [ ] `UgcGradingPolicy`, GPA calculation, result titles
- [ ] Milestone: **a whole semester runs in a unit test with a fixed plan and prints a marksheet**

**Week 6 — Spring Boot layer**

- [ ] Entities, repositories, seed data for courses, routine and events
- [ ] Security: register, login, ownership checks
- [ ] Save/load a game; play week endpoint

**Week 7 — Events**

- [ ] `RandomEvent`, `Effect` types, `EventFactory` from the database
- [ ] Pause and resume flow with the choice endpoint
- [ ] At least 12 events working

**Weeks 8–9 — Front end**

- [ ] Login, main menu, character creation, dashboard
- [ ] Weekly planner and week playback with event cards
- [ ] Course page, exam results, semester result, leaderboard
- [ ] Milestone: **the full game is playable in the browser**

**Week 10 — Balancing and play testing**

- [ ] Play 10+ full semesters with different builds; adjust numbers so a careful player gets 3.0–3.75 and a careless one fails a course
- [ ] Fix bugs

**Week 11 — Bonus and clean-up**

- [ ] Achievements, remaining events, hard mode (only if everything above works)
- [ ] Code clean-up, Javadoc, final test run, update diagrams

**Week 12 — Report and demo**

- [ ] Report and slides
- [ ] Prepare a save at week 13 so the demo can show finals and the marksheet in 2 minutes
- [ ] Rehearse the demo and the viva questions
