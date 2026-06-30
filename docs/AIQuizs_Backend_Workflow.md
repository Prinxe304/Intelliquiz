# AIQuizs Backend — Easy-to-Read Architecture + Flow (with diagrams)

Repository root: `/Users/macbook/IdeaProjects/AIQuizs`

This document is written so you can **understand quickly**, and also know **exactly what to build next**.

---

## START HERE (your next steps, in order)

You are **here right now**:

- The project **does not compile** because `QuizGenerateService` is incomplete.
- So the first goal is: **make the project compile**, then **return a sample quiz response**, then **connect DB**, then **add JWT**.

### Step 1 — Make the project compile (first 10–20 minutes)

1. Open and fix this file: `src/main/java/com/aiquizs/backend/service/QuizGenerateService.java`
   - Remove the incomplete code and implement a clean class skeleton.
   - Add a method `QuizResponse generate(long userId, GenerateQuizRequest request)` (even if it returns a temporary hardcoded response at first).

2. Fix controller to return a response:
   - File: `src/main/java/com/aiquizs/backend/controller/QuizController.java`
   - Make `generate(...)` return `ResponseEntity.ok(quizResponse)`.

3. Verify compilation:
   - Run: `mvn -DskipTests package`

### Step 2 — Return a “static quiz” response (first working API)

Goal: When you call the endpoint, you get a readable quiz JSON back.

1. In `QuizGenerateService.generate(...)`, create:
   - 1 quiz session id (fake for now or real after DB)
   - N questions (start with 2–3)
   - 4 options per question
2. Return a `QuizResponse` DTO.

Test:

- `POST /api/quiz/generate?userId=1` with body:
  - `{ "topics":["Algebra"], "difficulty":"EASY", "questionCount":3 }`

### Step 3 — Connect MySQL (so quiz is saved)

1. Add DB properties in: `src/main/resources/application.properties`
   - `spring.datasource.url`
   - `spring.datasource.username`
   - `spring.datasource.password`
   - `spring.jpa.hibernate.ddl-auto=update` (dev only)
2. Update `QuizGenerateService` to:
   - Load user from DB (`UsersRepo`)
   - Save `QuizSession` + questions/options (`QuizSessionRepo` and cascades)

### Step 4 — Add JWT login (so userId comes from token)

Goal: Remove `userId` query param and use JWT authenticated user.

1. Add:
   - `AuthController` with `/api/auth/register` + `/api/auth/login`
   - `SecurityConfig` (`SecurityFilterChain`)
   - JWT service + JWT filter (`OncePerRequestFilter`)
2. Update quiz endpoint:
   - Get current user from `SecurityContext`
   - Call `QuizGenerateService.generate(currentUserId, request)`

### Step 5 — Add real quiz features

1. Submit answers + scoring
2. Solutions/explanations endpoint (after submit)
3. Quiz history endpoints

---

## A) Current status (important)

✅ Already in code:

- App bootstrap: `src/main/java/com/aiquizs/backend/AiQuizsApplication.java`
- Quiz endpoint skeleton: `src/main/java/com/aiquizs/backend/controller/QuizController.java`
- Entities + repos: `src/main/java/com/aiquizs/backend/entity/*`, `src/main/java/com/aiquizs/backend/repo/*`
- Free/Premium limit logic: `src/main/java/com/aiquizs/backend/service/QuizLimitService.java`

❌ Missing / incomplete:

- `QuizGenerateService` is incomplete and **project does not compile**.
- `QuizController.generate(...)` does not return a `ResponseEntity`.
- No security configuration yet (JWT filter chain, auth endpoints).
- No DB config yet (`application.properties` has only the app name).

---

## B) Big picture architecture (diagram)

### B1) Layer diagram (how everything connects)

```
                 +----------------------+
Client / UI ---> |  Security (JWT)      |
                 |  - validates token   |
                 |  - sets user context |
                 +----------+-----------+
                            |
                            v
                 +----------------------+
                 | Controller Layer     |
                 | (REST endpoints)     |
                 +----------+-----------+
                            |
                            v
                 +----------------------+
                 | Service Layer        |
                 | (business logic)     |
                 +----------+-----------+
                            |
                            v
                 +----------------------+
                 | Repository Layer     |
                 | (Spring Data JPA)    |
                 +----------+-----------+
                            |
                            v
                 +----------------------+
                 | MySQL Database       |
                 | (tables)             |
                 +----------------------+
```

### B2) “Who talks to who” rules (simple)

- Controller talks to Service
- Service talks to Repository
- Repository talks to DB
- DTOs go in/out of Controller (API boundary)
- Entities are stored in DB (persistence)
- Security runs before Controller (for protected endpoints)

---

## C) Data model (Entities) (diagram)

Entities are stored in MySQL via JPA.

### C1) Entity relationship diagram (simple ASCII)

```
Users (1)
  |
  | 1..* (a user can generate many quizzes)
  v
QuizSession (many)
  |
  | 1..* (a session has many questions)
  v
Question (many)
  |
  | 1..* (a question has many options)
  v
Option (many)

Users (1)
  |
  | 1..* (a free-user can consume many attempts)
  v
Attempt (many)
```

### C2) Why these entities exist

- `Users`: stores identity + premium status
- `Attempt`: stores “attempt used” (used for limiting free users)
- `QuizSession`: stores metadata for one generated quiz
- `Question` + `Option`: stores actual quiz content

Important “exam mode” note:

- `Question.correctIndex` and `Question.explanation` should usually NOT be returned during the quiz attempt.

---

## D) API contracts (DTOs) — what client sends/receives

DTOs are the public HTTP model.

### D1) Auth DTOs

- `RegisterRequest`: `{ username, password, email }`
- `LoginRequest`: `{ email, password }`
- `LoginResponse`: `{ token, username }`

### D2) Quiz DTOs

- `GenerateQuizRequest`: `{ topics[], difficulty, questionCount }`
- `QuizResponse`: `{ quizSessionId, QuestionCount, questions[] }`

---

## E) Current endpoints (Controller)

Controllers live in: `src/main/java/com/aiquizs/backend/controller`

### E1) QuizController (exists)

File: `src/main/java/com/aiquizs/backend/controller/QuizController.java`

Endpoint (current design):

- `POST /api/quiz/generate?userId=...`
  - Body: `GenerateQuizRequest`
  - Response: `QuizResponse`

Recommended future design:

- Remove `userId` from query param.
- Get user identity from JWT (SecurityContext).

---

## F) Business logic (Services) — how the work is done

Services live in: `src/main/java/com/aiquizs/backend/service`

### F1) QuizLimitService (already implemented)

File: `src/main/java/com/aiquizs/backend/service/QuizLimitService.java`

Purpose: Free vs premium rules.

Methods (what they mean):

- `getMaxQuestions(users)` → max allowed questions (premium 30, free 10)
- `normalizeQuestionCount(users, requested)` → clamps requested to safe range
- `consumeAttemptsIfFreeUser(users)` → if free user, save an `Attempt`; throw if exhausted
- `getRemainingAttempts(users)` → returns remaining count (free) or unlimited (premium)

### F2) QuizGenerateService (must be built)

File: `src/main/java/com/aiquizs/backend/service/QuizGenerateService.java`

Current problem:

- It is incomplete and currently causes compilation failure.

Target responsibility:

- Orchestrate quiz generation:
  - enforce limits
  - create session + questions + options
  - persist
  - map to `QuizResponse`

Target method you need:

```
QuizResponse generate(long userId, GenerateQuizRequest request)
```

---

## G) Step-by-step flow diagrams (most important)

### G1) Flow: Generate Quiz (current design with userId param)

```
1) Client calls POST /api/quiz/generate?userId=123
2) QuizController receives GenerateQuizRequest (topics, difficulty, count)
3) QuizGenerateService.generate(userId, request) starts
4) Service loads Users from DB (UsersRepo.findById)
5) Service enforces limits:
     - QuizLimitService.consumeAttemptsIfFreeUser(users)
     - count = QuizLimitService.normalizeQuestionCount(users, request.questionCount)
6) Service creates QuizSession (difficulty, count, topicsCsv, user)
7) Service generates questions (static now, AI later)
8) Service creates Question + Option entities and attaches to session
9) Service saves to DB (QuizSessionRepo / cascades)
10) Service maps entities -> QuizResponse DTO
11) Controller returns HTTP 200 with QuizResponse
```

### G2) Flow: Login + JWT usage (what you build next)

```
1) Client calls POST /api/auth/login with { email, password }
2) AuthService loads user by email
3) AuthService verifies password using BCrypt
4) AuthService generates JWT token
5) API returns { token, username }

After this:
6) Client calls protected APIs with header:
     Authorization: Bearer <token>
7) JWT filter validates token and sets current user in SecurityContext
```

---

## H) Security architecture (JWT) — diagram + what to build

Current:

- `src/main/java/com/aiquizs/backend/security/JwtTokenSecurity.java` exists but is empty.

### H1) Security request flow diagram

```
HTTP Request
  |
  | (Authorization: Bearer <token>)
  v
JwtAuthenticationFilter
  |
  | - parse token
  | - validate signature/expiry
  | - load user details
  v
SecurityContext (sets authenticated user)
  |
  v
Controller (now can trust "current user")
```

### H2) What to build next for Security (components)

Add these classes (recommended):

- `SecurityConfig` (defines `SecurityFilterChain`)
- `JwtService` (token generate/validate/extract)
- `JwtAuthenticationFilter` (OncePerRequestFilter)
- `UserDetailsService` backed by DB (load by email)
- BCrypt `PasswordEncoder` bean
- `AuthController` + `AuthService` (register/login endpoints)

Important rule:

- For protected endpoints, do NOT take `userId` in request; use JWT user.

---

## I) What to build next (roadmap, very clear)

### Step 1 — make project compile

- Complete `QuizGenerateService` (remove broken/incomplete code)
- Fix `QuizController.generate(...)` to return `ResponseEntity<QuizResponse>`

### Step 2 — make quiz generation work without AI (static questions)

- Use a simple static generator to create questions/options
- Save session + questions/options to DB
- Return `QuizResponse`

### Step 3 — add DB config

- Add MySQL datasource + JPA config to `src/main/resources/application.properties`

### Step 4 — add JWT authentication (proper)

- Implement register/login endpoints
- Add `SecurityFilterChain` + JWT filter
- Update quiz generation endpoint to use current user from JWT

### Step 5 — add product features

- Submit answers + scoring endpoint
- Solution/explanation endpoint (only after submit)
- Quiz history endpoints

### Step 6 — integrate AI generation

- Add an interface `QuestionGenerator`
- Start with a static implementation, then add AI implementation later

---

## J) Quick “file map” (so you know where to edit)

- App entry: `src/main/java/com/aiquizs/backend/AiQuizsApplication.java`
- Controller: `src/main/java/com/aiquizs/backend/controller/QuizController.java`
- Services: `src/main/java/com/aiquizs/backend/service/*`
- Security: `src/main/java/com/aiquizs/backend/security/*`
- DTOs: `src/main/java/com/aiquizs/backend/dto/*`
- Entities: `src/main/java/com/aiquizs/backend/entity/*`
- Repos: `src/main/java/com/aiquizs/backend/repo/*`
- Config: `src/main/resources/application.properties`
