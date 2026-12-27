# 🏏 Krikbuzz Live – Real-Time Cricket Application

### Live Scores | Ball-by-Ball Commentary | Match Predictions | Fan Community | AI Insights

Krikbuzz Live is a real-time cricket application inspired by popular cricket platforms like Cricbuzz and Cricket Guru. It aims to deliver a complete cricket experience with live score updates, ball-by-ball commentary, match statistics, fan predictions, interactive chat, and AI-powered match insights.

Built using **Java, Spring Boot, MySQL, WebSocket, and JavaScript**, the application focuses on real-time communication, reliable score calculations, and an engaging user experience.

---

## 🚀 Project Overview

Cricket fans want instant access to match updates without refreshing the page.

Krikbuzz Live addresses this through WebSocket-based communication, a continuously running demo match simulator, persistent database storage, and an interactive mobile-first web interface.

The application includes an always-live demo match with the match ID `demo`, generating deliveries automatically.

---

## ✨ Key Features

### 🏏 Live Cricket Scoreboard
- Real-time match score updates.
- Runs, wickets, and overs.
- Current run rate.
- Ball-by-ball match information.
- Automatic demo match simulation.

### ⚡ Live Ball-by-Ball Commentary
- Delivery-by-delivery updates.
- Runs, boundaries, wickets, and extras.
- Real-time WebSocket communication.
- Reconnection support with missed-ball recovery.

### 📊 Match Centre
- Detailed scorecard.
- Batting and bowling statistics.
- Partnership information.
- Match progress and statistics.

### 🎯 Match Predictions
- Predict runs for the upcoming over.
- Three prediction categories:
  - 0–5 runs
  - 6–10 runs
  - 11+ runs
- Prediction locking when an over starts.
- Automatic prediction scoring.

### 🏆 Leaderboard
- Player prediction rankings.
- Points-based scoring.
- Live leaderboard updates.

### 💬 Fan Community
- Match-based live chat.
- Real-time message broadcasting.
- Message rate limiting.
- AI-powered message moderation.

### 🤖 AI-Powered Features
- Automatic ball-by-ball commentary.
- Ask the Match AI assistant.
- Match-related question answering.
- AI-based chat moderation.

### 🔐 Authentication and Security
- User registration and login.
- JWT-based authentication.
- Password encryption.
- Fan and Admin roles.
- Protected API endpoints.

---

## 🛠️ Technology Stack

| Category | Technologies |
|---|---|
| Programming Language | Java 17 |
| Backend | Spring Boot |
| Frontend | HTML5, CSS3, JavaScript, Bootstrap |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Security | Spring Security, JWT |
| Real-Time Communication | WebSocket |
| AI Integration | Google Gemini API |
| Build Tool | Maven |
| IDE | Eclipse IDE |
| Version Control | Git and GitHub |

---

## 🏗️ Application Architecture

```text
                 KRİKBUZZ LIVE
                       |
             ┌─────────┴─────────┐
             |                   |
        Web Client           Spring Boot API
             |                   |
      ┌──────┼──────┐       ┌────┼──────────┐
      |      |      |       |    |          |
    Score  Chat  Predict   Auth Match    AI Services
      |      |      |       |    |          |
      └──────┴──────┘       └────┴──────────┘
             |                   |
             |              MySQL Database
             |                   |
             └──── WebSocket ────┘
                       |
                Live Match Simulator
                       |
                Automatic Deliveries
```

---

## 📂 Project Structure

```text
krikbuzz-live/
│
├── src/
│   ├── main/
│   │   ├── java/com/krikbuzz/
│   │   │   ├── controller/
│   │   │   ├── model/
│   │   │   ├── repo/
│   │   │   ├── security/
│   │   │   ├── service/
│   │   │   └── KrikbuzzApplication.java
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       └── application.properties
│   │
│   └── test/
│
├── pom.xml
└── README.md
```

---

## ⚙️ Installation and Setup

### 1. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/krikbuzz-live.git
```

### 2. Open the Project

- Open Eclipse IDE.
- Select File → Import.
- Choose Existing Maven Projects.
- Select the extracted project folder.
- Click Finish.

### 3. Create MySQL Database

Open MySQL Workbench and execute:

```sql
CREATE DATABASE krikbuzz_live;
```

### 4. Configure Database

Update your `application.properties`:

```properties
server.port=8080

spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/krikbuzz_live?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC}

spring.datasource.username=${DB_USER:root}

spring.datasource.password=${DB_PASS:your_password}

spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update

spring.jpa.show-sql=false
```

Replace the database credentials with your local MySQL credentials.

### 5. Configure AI API Key

Set your Gemini API key as an environment variable:

```text
GEMINI_API_KEY=your_gemini_api_key
```

Never upload private API keys, database passwords, or JWT secrets to GitHub.

### 6. Run the Application

Run the main class:

```text
KrikbuzzApplication.java
```

Or use Maven:

```bash
mvn spring-boot:run
```

### 7. Access the Application

```text
http://localhost:8080
```

Health endpoint:

```text
http://localhost:8080/api/health
```

---

## 🔗 API Overview

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/signup` | Register a new user |
| POST | `/api/auth/login` | Authenticate a user |
| GET | `/api/auth/me` | Get authenticated user |
| GET | `/api/matches` | Get available matches |
| GET | `/api/matches/demo` | Get demo match |
| GET | `/api/matches/demo/balls?since=0` | Retrieve ball history |
| POST | `/api/matches/demo/predictions` | Submit prediction |
| GET | `/api/matches/demo/leaderboard` | Get leaderboard |
| POST | `/api/matches/demo/chat` | Send a chat message |
| POST | `/api/matches/demo/ask` | Ask the Match AI |
| POST | `/api/matches/demo/simulate` | Admin match simulation |

### WebSocket

```text
/ws?matchId=demo&since=0
```

The WebSocket connection is designed to deliver live ball updates and support recovery of missed deliveries using sequence numbers.

---

## 🔄 Live Match Simulation

Krikbuzz Live includes a continuously running demo match simulator.

The simulator is designed to:

- Generate cricket deliveries automatically.
- Update the match scoreboard.
- Store deliveries in MySQL.
- Generate increasing ball sequence numbers.
- Broadcast updates through WebSocket.
- Support missed-ball recovery after reconnection.

The demo match uses the ID:

```text
demo
```

---

## 🎯 Project Goals

The primary goals of Krikbuzz Live are:

1. Deliver fast and reliable live cricket updates.
2. Implement real-time communication using WebSocket.
3. Maintain accurate cricket scoring and match statistics.
4. Provide interactive predictions and leaderboards.
5. Integrate AI for commentary, moderation, and match insights.
6. Build a responsive and user-friendly cricket platform.

---

## 🔮 Future Enhancements

- Real-world cricket data API integration.
- Push notifications for wickets and match milestones.
- Progressive Web App (PWA) support.
- Advanced player performance analytics.
- Match win probability graphs.
- Tournament points tables.
- Redis Pub/Sub for horizontal scaling.
- Improved mobile experience.

---

## 👨‍💻 Developer

**Nagaraju Vadde**

Java Full Stack Developer

**Technical Interests:**
- Java Development
- Spring Boot
- Backend Development
- REST API Development
- MySQL
- Real-Time Web Applications

GitHub: [Nagaraju4322](https://github.com/Nagaraju4322)

---

## 📄 License

This project is developed for educational and portfolio purposes.

---

⭐ If you find this project interesting, consider giving the repository a star!
