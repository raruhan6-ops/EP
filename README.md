# Emotion Particles

A mood tracking and emotional wellness PWA built with Vue 3 and Spring Boot.

## Project Structure

```
EP/
├── frontend/          # Vue 3 + Vite + Pinia
├── backend/           # Spring Boot 3 + MyBatis-Plus
├── db/migrations/     # Database schema (Flyway format)
└── docs/              # Documentation
```

## Quick Start

### Prerequisites
- Node.js 18+
- Java 17+
- MySQL 8.0+
- Maven 3.8+

### Database Setup

```sql
CREATE DATABASE emotion_particles;
```

Run the migration script:
```bash
mysql -u root -p emotion_particles < db/migrations/V1__init_schema.sql
```

### Backend

```bash
cd backend

# Set environment variables
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=emotion_particles
export DB_USER=root
export DB_PASSWORD=yourpassword
export JWT_SECRET=your-base64-encoded-256-bit-secret-key

# Run
mvn spring-boot:run
```

Backend runs at http://localhost:8080

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend runs at http://localhost:5173

## Features

- 📝 **Emotion Diary** - Rich text entries with mood tagging
- 📊 **Dashboard** - Trend charts, heatmaps, emotion distribution
- 🌌 **Public Universe** - Anonymous emotion visualization
- 🤖 **AI Analysis** - Aliyun sentiment API integration
- 📈 **Reports** - Daily/weekly AI-generated insights

## API Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/auth/register` | POST | Create account |
| `/api/auth/login` | POST | Login |
| `/api/diary` | GET/POST | List/create diaries |
| `/api/diary/{id}` | GET/PUT/DELETE | Diary CRUD |
| `/api/public/emotion/stream` | GET | Public emotion data |
