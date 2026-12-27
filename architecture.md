# 🏗️ Krikbuzz Live – System Architecture

## 1. Introduction

Krikbuzz Live is a real-time cricket application designed to deliver live match updates, ball-by-ball commentary, match statistics, predictions, fan interaction and AI-powered insights.

The application follows a layered architecture using Java Spring Boot, MySQL, WebSocket and JavaScript.

The architecture separates the frontend, backend services, real-time communication, AI integration and database operations to improve maintainability, scalability and reliability.

---

## 2. Technology Stack

| Layer | Technology |
|---|---|
| Frontend | HTML5, CSS3, JavaScript, Bootstrap |
| Backend | Java 17, Spring Boot |
| API | RESTful APIs |
| Authentication | Spring Security, JWT |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Real-Time Communication | WebSocket |
| AI Integration | Google Gemini API |
| Build Tool | Maven |
| Version Control | Git, GitHub |

---

## 3. High-Level System Architecture

```mermaid
flowchart TB

    USER["Users - Fans / Admin"]

    subgraph FRONTEND["Presentation Layer"]
        UI["Responsive Web Client"]
        HOME["Home & Match Listing"]
        SCORE["Live Scoreboard"]
        COMMENTARY["Ball-by-Ball Commentary"]
        PRED["Predictions & Leaderboard"]
        CHAT["Fan Chat"]
        ASK["Ask the Match"]
    end

    subgraph BACKEND["Backend - Spring Boot"]
        API["REST API Controllers"]
        AUTH["Authentication & Authorization"]
        MATCH["Match Service"]
        SIM["Ball Simulator"]
        PRED_SERVICE["Prediction Service"]
        CHAT_SERVICE["Chat Service"]
        AI_SERVICE["AI Integration Service"]
        WS["WebSocket Handler"]
    end

    subgraph DATABASE["Persistence Layer"]
        REPO["Spring Data JPA Repositories"]
        DB[("MySQL Database")]
    end

    LLM["Google Gemini API"]

    USER --> UI
    UI --> HOME
    UI --> SCORE
    UI --> COMMENTARY
    UI --> PRED
    UI --> CHAT
    UI --> ASK

    UI <--> API
    API --> AUTH
    API --> MATCH
    API --> PRED_SERVICE
    API --> CHAT_SERVICE
    API --> AI_SERVICE

    SIM --> MATCH
    MATCH --> WS
    WS --> UI

    AUTH --> REPO
    MATCH --> REPO
    PRED_SERVICE --> REPO
    CHAT_SERVICE --> REPO

    REPO --> DB

    AI_SERVICE <--> LLM
```

---

## 4. Application Layers

### 4.1 Presentation Layer

The presentation layer provides a responsive, mobile-first interface for cricket fans.

Main components:

- Home page and match listings.
- Live cricket scoreboard.
- Ball-by-ball commentary.
- Match scorecard.
- Predictions and leaderboard.
- Fan chat.
- Ask the Match AI assistant.
- User registration and login.

### 4.2 Controller Layer

The controller layer handles incoming HTTP requests and sends appropriate responses.

Responsibilities:

- Accept client requests.
- Validate request data.
- Invoke business services.
- Return JSON responses.
- Handle authentication and authorization requirements.

### 4.3 Service Layer

The service layer contains the application's business logic.

Main services:

| Service | Responsibility |
|---|---|
| MatchService | Match management and score calculations |
| PredictionService | Prediction submission and scoring |
| ChatService | Chat processing and moderation |
| AIService | AI commentary and match questions |
| BallSimulator | Automatic demo match deliveries |

### 4.4 Security Layer

Spring Security and JWT provide application security.

Responsibilities:

- User registration.
- User authentication.
- Password encryption.
- JWT generation and validation.
- Role-based access control.
- Protected API endpoints.

Two primary roles:

- FAN
- ADMIN

### 4.5 Persistence Layer

Spring Data JPA and Hibernate handle database communication.

Responsibilities:

- Store and retrieve user information.
- Persist match information.
- Store ball-by-ball records.
- Save predictions.
- Maintain chat history.

### 4.6 Real-Time Communication Layer

Spring WebSocket provides real-time communication between the backend and connected clients.

Responsibilities:

- Broadcast ball updates.
- Deliver live match events.
- Notify connected users.
- Support sequence-based reconnection and missed-ball recovery.

---

## 5. Database Architecture

The application uses MySQL for persistent storage.

### Entity Relationship Diagram

```mermaid
erDiagram

    USERS ||--o{ PREDICTIONS : submits
    USERS ||--o{ CHAT_MESSAGES : sends
    MATCHES ||--o{ BALLS : contains
    MATCHES ||--o{ PREDICTIONS : receives
    MATCHES ||--o{ CHAT_MESSAGES : contains

    USERS {
        bigint id PK
        string name
        string email UK
        string password
        string role
    }

    MATCHES {
        string id PK
        string team1
        string team2
        int runs
        int wickets
        int legalBalls
        string status
    }

    BALLS {
        bigint id PK
        string matchId FK
        bigint seq
        int runs
        boolean wicket
        string commentary
    }

    PREDICTIONS {
        bigint id PK
        string matchId FK
        bigint userId FK
        int overNumber
        int predictedBucket
        int points
    }

    CHAT_MESSAGES {
        bigint id PK
        string matchId FK
        bigint userId FK
        string text
        datetime createdAt
    }
```

### Database Responsibilities

**Users**
- Stores registration details.
- Maintains encrypted passwords.
- Stores user roles.

**Matches**
- Stores match information.
- Maintains scoreboard statistics.
- Tracks match status.

**Balls**
- Stores every delivery.
- Maintains an increasing sequence number.
- Supports ball history and recovery.

**Predictions**
- Stores user predictions.
- Tracks prediction points.
- Maintains over-wise prediction records.

**Chat Messages**
- Stores match-based messages.
- Maintains user and timestamp information.

---

## 6. Live Match Data Flow

The demo match simulator continuously generates cricket deliveries.

The match ID is:

`demo`

### Ball Processing Flow

```mermaid
sequenceDiagram

    participant SIM as Ball Simulator
    participant MS as Match Service
    participant DB as MySQL
    participant WS as WebSocket Hub
    participant CLIENT as Connected Fans
    participant AI as AI Service

    SIM->>MS: Generate new delivery

    MS->>MS: Calculate match statistics

    MS->>DB: Save ball with sequence number

    DB-->>MS: Confirm saved delivery

    MS->>WS: Publish ball event

    WS-->>CLIENT: Broadcast live update

    MS->>AI: Generate commentary asynchronously

    AI-->>MS: Return AI commentary

    MS->>DB: Store commentary

    MS->>WS: Publish commentary event

    WS-->>CLIENT: Update commentary
```

### Live Update Process

1. The simulator generates a delivery.
2. MatchService processes the delivery.
3. Scoreboard statistics are updated.
4. The delivery is stored in MySQL.
5. A unique sequence number is assigned.
6. WebSocket broadcasts the event.
7. Connected users receive the update.
8. AI commentary is generated asynchronously.

AI processing must not block the live score update.

---

## 7. WebSocket Architecture

WebSocket provides persistent, bidirectional communication between the client and backend.

### Connection Endpoint

```text
/ws?matchId=demo&since=0
```

### Ball Event Structure

```json
{
  "type": "ball",
  "matchId": "demo",
  "seq": 25,
  "runs": 4,
  "wicket": false,
  "over": 4,
  "ball": 1
}
```

### Reconnection Mechanism

The application uses sequence numbers to recover missed deliveries.

Example:

- The client last received sequence number `25`.
- The connection gets disconnected.
- The client reconnects with `since=25`.
- The backend retrieves all deliveries with sequence numbers greater than `25`.
- Missed deliveries are sent in ascending order.
- The client then continues receiving live updates.

This mechanism helps prevent missing ball updates during temporary network interruptions.

---

## 8. Authentication Architecture

The application uses JWT-based authentication.

### Authentication Flow

```mermaid
sequenceDiagram

    participant USER as User
    participant UI as Web Client
    participant AUTH as Auth Controller
    participant SECURITY as Spring Security
    participant DB as MySQL

    USER->>UI: Enter registration details

    UI->>AUTH: POST /api/auth/signup

    AUTH->>SECURITY: Encrypt password

    SECURITY-->>AUTH: Encoded password

    AUTH->>DB: Save user

    DB-->>AUTH: User created

    AUTH-->>UI: JWT token and user details

    USER->>UI: Login

    UI->>AUTH: POST /api/auth/login

    AUTH->>DB: Verify user credentials

    DB-->>AUTH: User details

    AUTH-->>UI: JWT token

    UI->>SECURITY: Access protected API with Bearer token

    SECURITY-->>UI: Authorized response
```

### Security Features

- BCrypt password encryption.
- JWT-based authentication.
- Token validation.
- Role-based authorization.
- Protected administrative operations.

---

## 9. Prediction Architecture

Users can predict the number of runs scored in the next over.

### Prediction Categories

| Bucket | Expected Runs |
|---|---|
| 0 | 0–5 |
| 1 | 6–10 |
| 2 | 11+ |

### Prediction Workflow

1. User logs into the application.
2. User selects a prediction category.
3. The backend validates the prediction.
4. The prediction is saved in MySQL.
5. Predictions are locked when the over begins.
6. After the over finishes, the actual runs are calculated.
7. Prediction points are awarded.
8. The leaderboard is updated.

### Scoring System

| Prediction Result | Points |
|---|---:|
| Exact bucket | 10 |
| Adjacent bucket | 3 |
| Incorrect bucket | 0 |

---

## 10. AI Integration Architecture

The application integrates an external Large Language Model through an AI service layer.

### AI Responsibilities

**AI Commentary**
- Generates short commentary for every delivery.
- Uses ball information as context.
- Runs asynchronously without delaying score broadcasting.

**Ask the Match**
- Answers match-related questions.
- Uses stored match information.
- Avoids inventing unsupported statistics.

**Chat Moderation**
- Reviews user messages.
- Identifies abusive or inappropriate content.
- Rejects messages that violate moderation rules.

### AI Processing Flow

```mermaid
flowchart TD

    EVENT["Match Event / User Request"]

    SERVICE["AI Integration Service"]

    PROMPT["Prepare Context and Prompt"]

    LLM["External LLM - Gemini"]

    VALIDATE["Validate AI Response"]

    RESULT["Commentary / Answer / Moderation Result"]

    EVENT --> SERVICE
    SERVICE --> PROMPT
    PROMPT --> LLM
    LLM --> VALIDATE
    VALIDATE --> RESULT
```

AI responses are treated as supplementary information. Match statistics must always come from stored application data.

---

## 11. REST API Architecture

| Method | Endpoint | Responsibility |
|---|---|---|
| POST | `/api/auth/signup` | User registration |
| POST | `/api/auth/login` | User login |
| GET | `/api/auth/me` | Authenticated user information |
| GET | `/api/matches` | Retrieve available matches |
| GET | `/api/matches/demo` | Retrieve demo match |
| GET | `/api/matches/demo/balls?since=0` | Retrieve ball history |
| POST | `/api/matches/demo/predictions` | Submit prediction |
| GET | `/api/matches/demo/leaderboard` | Retrieve leaderboard |
| POST | `/api/matches/demo/chat` | Send chat message |
| POST | `/api/matches/demo/ask` | Ask the Match AI |
| POST | `/api/matches/demo/simulate` | Admin-only simulation |

---

## 12. Scalability and Performance

The architecture can be extended to support a large number of concurrent users.

Potential improvements include:

- Redis Pub/Sub for multi-instance WebSocket broadcasting.
- Database indexing for faster ball-history queries.
- Connection pooling for database efficiency.
- Asynchronous AI processing.
- Pagination for historical match data.
- Caching frequently requested match information.
- Load balancing across backend instances.

The live delivery pipeline should prioritize reliable database persistence and fast WebSocket broadcasting.

---

## 13. Future Enhancements

- Real-world cricket data provider integration.
- Push notifications for wickets and match milestones.
- Progressive Web App support.
- Advanced player statistics.
- Match win probability graphs.
- Tournament points tables.
- Redis-based horizontal scaling.
- Dedicated mobile application.
- Advanced cricket analytics.

---

## 14. Conclusion

Krikbuzz Live combines Java-based backend development, real-time communication, database management and AI integration to create an interactive cricket platform.

Its modular architecture separates application responsibilities and provides a foundation for future enhancements, scalability and improved user experience.

The project demonstrates practical implementation concepts involving Spring Boot, REST APIs, JWT authentication, MySQL, WebSocket communication and AI-powered services.

---

**Developed by:** Nagaraju Vadde

**Project:** Krikbuzz Live – Real-Time Cricket Application

**Technology:** Java | Spring Boot | MySQL | WebSocket | JavaScript | AI
