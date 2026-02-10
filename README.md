<p align="center">
  <img src="https://img.shields.io/badge/Vue-3.5-42b883?style=for-the-badge&logo=vue.js&logoColor=white" alt="Vue 3"/>
  <img src="https://img.shields.io/badge/Spring%20Boot-3.2-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/Java-17+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java"/>
  <img src="https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL"/>
  <img src="https://img.shields.io/badge/License-MIT-blue?style=for-the-badge" alt="License"/>
</p>

# 🎭 Emotion Particles (情绪粒子)

> **Light Logging • Deep Insights • Broad Resonance**

A modern mood tracking and emotional wellness Progressive Web Application (PWA) designed to help users capture, analyze, and understand their emotional patterns through intelligent visualization and AI-powered insights.

---

## ✨ Features

### 🖥️ Desktop Emotion Sprite
- **Interactive Canvas Sprite** — A customizable companion that reflects your current mood
- **One-Click Mood Logging** — Quick emotion capture with instant visual feedback
- **Drag & Drop Positioning** — Place your sprite anywhere on the screen
- **Real-time Sync** — Sprite expression updates based on your latest mood entry

### 📝 Emotion Diary
- **Rich Text Editor** — Write detailed diary entries with images and formatting
- **Manual Emotion Tagging** — Select from predefined emotion categories (Happy, Sad, Angry, Anxious, Calm, Neutral)
- **Auto-save Drafts** — Never lose your thoughts with automatic draft preservation
- **History Timeline** — Browse and search through your emotional journey

### 📊 Personal Analytics Dashboard
- **Emotion Trend Charts** — Line graphs showing mood patterns over time
- **Calendar Heatmap** — Visualize your emotional intensity across days
- **Distribution Pie Charts** — Understand your emotion frequency breakdown
- **Custom Date Ranges** — Analyze specific time periods

### 🌌 Public Emotion Universe
- **Particle Flow Visualization** — Watch anonymous emotions float in a cosmic canvas
- **Community Treehole** — Share thoughts anonymously with content moderation
- **Social Interactions** — Like and engage with community posts
- **Hot Posts Discovery** — Explore trending emotional expressions

### 🤖 AI-Powered Analysis
- **Sentiment Analysis** — Automatic emotion detection using Aliyun NLP
- **Personalized Suggestions** — AI-generated comfort messages and recommendations
- **Daily/Weekly Reports** — Intelligent summaries of your emotional patterns
- **Keyword Extraction** — Identify recurring themes in your entries

### ⚡ Offline & PWA (New in v1.0)
- **Offline Mode** — Continue using the app without internet; syncs automatically when online
- **Local Drafts** — Diary entries are saved locally while typing
- **Installable** — Add to Home Screen on mobile or desktop for a native app experience
- **Sprite Persistence** — Sprite position and state preserved offline

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        Client Layer                              │
│  ┌─────────────────────────────────────────────────────────┐    │
│  │            Vue 3 + Vite + Pinia (PWA)                   │    │
│  │  ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐    │    │
│  │  │ Sprite  │  │  Diary  │  │Dashboard│  │Universe │    │    │
│  │  │ Canvas  │  │  Views  │  │ Charts  │  │ Treehole│    │    │
│  │  └─────────┘  └─────────┘  └─────────┘  └─────────┘    │    │
│  │    [Offline Storage: IndexedDB / LocalStorage]             │    │
│  └─────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────┘
                              │ HTTP/REST
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                       Backend Layer                              │
│  ┌─────────────────────────────────────────────────────────┐    │
│  │         Spring Boot 3.2 + MyBatis-Plus 3.5              │    │
│  │  ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐    │    │
│  │  │  Auth   │  │  Diary  │  │Analytics│  │Treehole │    │    │
│  │  │   JWT   │  │ Service │  │ Service │  │ Service │    │    │
│  │  └─────────┘  └─────────┘  └─────────┘  └─────────┘    │    │
│  └─────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────┘
                              │
          ┌───────────────────┼───────────────────┐
          ▼                   ▼                   ▼
   ┌─────────────┐    ┌─────────────┐    ┌─────────────┐
   │   MySQL 8   │    │  Aliyun AI  │    │  Aliyun OSS │
   │  Database   │    │  NLP APIs   │    │   Storage   │
   └─────────────┘    └─────────────┘    └─────────────┘
```

---

## 📁 Project Structure

```
EP/
├── 📂 frontend/                 # Vue 3 Frontend Application
│   ├── 📂 public/               # Static assets & PWA manifest
│   ├── 📂 src/
│   │   ├── 📂 api/              # API client modules
│   │   ├── 📂 components/       # Reusable Vue components
│   │   │   └── 📂 sprite/       # Desktop sprite component
│   │   ├── 📂 locales/          # i18n translations (en/zh)
│   │   ├── 📂 router/           # Vue Router configuration
│   │   ├── 📂 stores/           # Pinia state management
│   │   ├── 📂 utils/            # HTTP client & utilities
│   │   └── 📂 views/            # Page components
│   ├── 📄 index.html
│   ├── 📄 package.json
│   └── 📄 vite.config.js
│
├── 📂 backend/                  # Spring Boot Backend Application
│   ├── 📂 src/main/java/com/ep/
│   │   ├── 📂 config/           # Spring configurations
│   │   ├── 📂 controller/       # REST API controllers
│   │   ├── 📂 dto/              # Data Transfer Objects
│   │   ├── 📂 entity/           # Database entities
│   │   ├── 📂 repository/       # MyBatis-Plus mappers
│   │   ├── 📂 security/         # JWT & security filters
│   │   ├── 📂 service/          # Business logic services
│   │   └── 📄 EmotionParticlesApplication.java
│   ├── 📂 src/main/resources/
│   │   └── 📄 application.yml   # Application configuration
│   └── 📄 pom.xml
│
├── 📂 db/
│   └── 📂 migrations/           # SQL migration scripts
│       └── 📄 V1__init_schema.sql
│
└── 📄 EMOTION_PARTICLES_MASTER_SPEC_v4.txt  # Full specification
```

---

## 🚀 Getting Started

### Prerequisites

Ensure you have the following installed:

| Software | Version | Download |
|----------|---------|----------|
| **Node.js** | 18.x or higher | [nodejs.org](https://nodejs.org/) |
| **Java JDK** | 17 or higher | [adoptium.net](https://adoptium.net/) |
| **Maven** | 3.8.x or higher | [maven.apache.org](https://maven.apache.org/) |
| **MySQL** | 8.0 or higher | [mysql.com](https://www.mysql.com/) |

### 1️⃣ Clone the Repository

```bash
git clone https://github.com/raruhan6-ops/EP.git
cd EP
```

### 2️⃣ Database Setup

Create the database and run migrations:

```bash
# Login to MySQL
mysql -u root -p

# Create database
CREATE DATABASE emotion_particles CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# Exit MySQL
exit;

# Run migration script
mysql -u root -p emotion_particles < db/migrations/V1__init_schema.sql
```

### 3️⃣ Backend Setup

#### Configure Environment Variables

Create environment variables or set them in your shell:

**Windows (PowerShell):**
```powershell
$env:DB_HOST = "localhost"
$env:DB_PORT = "3306"
$env:DB_NAME = "emotion_particles"
$env:DB_USER = "root"
$env:DB_PASSWORD = "your_password"
$env:JWT_SECRET = "your-super-secret-256-bit-key-at-least-32-characters-long"

# Optional: Aliyun AI Integration
$env:ALIYUN_ACCESS_KEY_ID = "your_access_key"
$env:ALIYUN_ACCESS_KEY_SECRET = "your_secret_key"
```

**macOS/Linux (Bash):**
```bash
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=emotion_particles
export DB_USER=root
export DB_PASSWORD=your_password
export JWT_SECRET=your-super-secret-256-bit-key-at-least-32-characters-long

# Optional: Aliyun AI Integration
export ALIYUN_ACCESS_KEY_ID=your_access_key
export ALIYUN_ACCESS_KEY_SECRET=your_secret_key
```

#### Run the Backend

```bash
cd backend
mvn spring-boot:run
```

✅ Backend will start at **http://localhost:8080**

### 4️⃣ Frontend Setup

```bash
cd frontend
npm install
npm run dev
```

> **Note:** To test PWA offline capabilities fully, build the app and preview it:
> ```bash
> npm run build
> npm run preview
> ```

✅ Frontend will start at **http://localhost:5173**

### 5️⃣ Access the Application

Open your browser and navigate to: **http://localhost:5173**

---

## 🔧 Configuration

### Application Configuration (`backend/src/main/resources/application.yml`)

| Property | Environment Variable | Default | Description |
|----------|---------------------|---------|-------------|
| `spring.datasource.url` | `DB_HOST`, `DB_PORT`, `DB_NAME` | `localhost:3306/emotion_particles` | Database connection |
| `spring.datasource.username` | `DB_USER` | `root` | Database username |
| `spring.datasource.password` | `DB_PASSWORD` | — | Database password |
| `jwt.secret` | `JWT_SECRET` | — | JWT signing key (min 32 chars) |
| `jwt.access-expiry` | `JWT_ACCESS_EXPIRY` | `900000` (15 min) | Access token expiry |
| `jwt.refresh-expiry` | `JWT_REFRESH_EXPIRY` | `604800000` (7 days) | Refresh token expiry |
| `cors.allowed-origins` | — | `localhost:5173,3000` | CORS origins |

---

## 📡 API Reference

### Authentication

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| `POST` | `/api/auth/register` | Register new user | ❌ |
| `POST` | `/api/auth/login` | Login and get tokens | ❌ |
| `POST` | `/api/auth/refresh` | Refresh access token | 🔑 |
| `GET` | `/api/auth/me` | Get current user | 🔐 |

### Diary

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| `GET` | `/api/diary` | List user's diaries | 🔐 |
| `POST` | `/api/diary` | Create new diary entry | 🔐 |
| `GET` | `/api/diary/{id}` | Get diary by ID | 🔐 |
| `PUT` | `/api/diary/{id}` | Update diary entry | 🔐 |
| `DELETE` | `/api/diary/{id}` | Delete diary entry | 🔐 |

### Analytics

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| `GET` | `/api/analytics/trend` | Get emotion trends | 🔐 |
| `GET` | `/api/analytics/distribution` | Get emotion distribution | 🔐 |
| `GET` | `/api/analytics/heatmap` | Get calendar heatmap data | 🔐 |

### Public Universe & Treehole

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| `GET` | `/api/public/emotion/stream` | Get public emotion data | ❌ |
| `GET` | `/api/treehole` | List treehole posts | ❌ |
| `POST` | `/api/treehole` | Create treehole post | 🔐 |
| `POST` | `/api/treehole/{id}/like` | Like a post | 🔐 |

> **Legend:** ❌ No auth required | 🔑 Refresh token | 🔐 Access token required

---

## 🧪 Development

### Running Tests

```bash
# Backend tests
cd backend
mvn test

# Frontend tests (if configured)
cd frontend
npm run test
```

### Building for Production

```bash
# Build frontend
cd frontend
npm run build

# Build backend JAR
cd backend
mvn clean package -DskipTests

# Run production JAR
java -jar target/emotion-particles-1.0.0.jar
```

### Code Style

- **Backend:** Follow standard Java/Spring conventions
- **Frontend:** ESLint + Vue 3 style guide
- **Commits:** Use conventional commits (`feat:`, `fix:`, `docs:`, etc.)

---

## 🌐 Tech Stack

### Frontend
| Technology | Version | Purpose |
|------------|---------|---------|
| Vue.js | 3.5.x | Reactive UI framework |
| Vite | 7.x | Build tool & dev server |
| Pinia | 3.x | State management |
| Vue Router | 4.x | Client-side routing |
| Vite PWA | 0.x | PWA & Service Worker |
| ECharts | 6.x | Data visualization |
| Axios | 1.x | HTTP client |
| Vue I18n | 9.x | Internationalization |

### Backend
| Technology | Version | Purpose |
|------------|---------|---------|
| Spring Boot | 3.2.x | Application framework |
| Spring Security | 6.x | Authentication & authorization |
| MyBatis-Plus | 3.5.x | ORM framework |
| JJWT | 0.12.x | JWT token handling |
| MySQL | 8.0 | Relational database |
| Lombok | — | Code generation |

### AI & Cloud
| Service | Provider | Purpose |
|---------|----------|---------|
| NLP Sentiment | Aliyun | Emotion analysis |
| OSS | Aliyun | Image storage |

---

## 📄 License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.

---

## 👥 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'feat: Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📬 Contact

**Project Repository:** [https://github.com/raruhan6-ops/EP](https://github.com/raruhan6-ops/EP)

---

<p align="center">
  Made with ❤️ for emotional wellness
</p>
