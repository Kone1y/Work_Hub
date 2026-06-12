# WorkHub

A modern full-stack personal workspace for bookmarks, smart notes, pomodoro timing, and web scraping — built with a Galaxy dark theme.

![Tech Stack](https://img.shields.io/badge/Java_21-Spring_Boot-6DB33F?style=flat-square)
![Frontend](https://img.shields.io/badge/Vue_3-Element_Plus-4FC08D?style=flat-square)
![Python](https://img.shields.io/badge/Python_3.12-FastAPI-009688?style=flat-square)
![Database](https://img.shields.io/badge/MySQL_8-Redis_7-4479A1?style=flat-square)

## Features

- **Bookmarks** — Save, tag, search, and star your web links
- **Smart Notes** — Markdown editor with folder organization and AI-powered summaries
- **Pomodoro Timer** — Focus sessions (25/5/15 min) with todo tracking and daily stats
- **Web Scraper** — Extract content via CSS selectors, fulltext, or table mode
- **Dashboard** — Aggregated overview of all modules
- **Plugin System** — Dynamic module loading
- **Galaxy Dark Theme** — Glassmorphism UI with purple-pink gradients and UIverse components

## Architecture

```
workhub/
├── workhub-server/        # Java Spring Boot backend (port 8080)
│   └── src/.../           # bookmark, note, pomodoro, scraper, ai, dashboard, plugin
├── workhub-web/           # Vue 3 + Element Plus frontend (port 5173)
│   └── src/
│       ├── components/    # Custom UIverse buttons (Arrow, Jelly, Sparkle)
│       ├── layouts/       # AppLayout, Sidebar, Header
│       ├── views/         # Dashboard, Bookmarks, Notes, Pomodoro, Scraper
│       └── style.css      # Galaxy dark theme tokens + Element Plus overrides
├── scraper-service/       # Python FastAPI scraper (port 8001)
│   └── scraper/           # CSS, fulltext, table extraction engines
├── docker/                # MySQL init scripts
├── docker-compose.yml     # MySQL 8 + Redis 7
└── .env.example           # Environment template
```

## Quick Start

### Prerequisites

- Docker (MySQL + Redis)
- Java 21 + Maven 3.9+
- Node.js 20.18+ + npm
- Python 3.12+ (scraper service)

### 1. Configure environment

```bash
cp .env.example .env
# Edit .env with your settings (AI_API_KEY is optional)
```

### 2. Start infrastructure

```bash
docker-compose up -d mysql redis
```

### 3. Start backend services

```bash
# Java backend (port 8080)
cd workhub-server && mvn spring-boot:run

# Python scraper (port 8001)
cd scraper-service && pip install -r requirements.txt && uvicorn main:app --port 8001
```

### 4. Start frontend

```bash
cd workhub-web && npm install --legacy-peer-deps && npm run dev
```

Open [http://localhost:5173](http://localhost:5173) in your browser.

## Docker Deployment (Full Stack)

```bash
docker-compose up -d
```

This starts all services: MySQL, Redis, backend, scraper, and frontend (port 80).

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 21, Spring Boot 3, MyBatis-Plus, Redis |
| Frontend | Vue 3, TypeScript, Element Plus, Vite 5, md-editor-v3 |
| Scraper | Python 3.12, FastAPI, httpx, BeautifulSoup4, lxml |
| Database | MySQL 8, Redis 7 |
| Theme | Galaxy dark theme, Glassmorphism, UIverse components |

## Project Structure

| Module | Description |
|--------|-------------|
| `workhub-server/bookmark` | Bookmark CRUD, tagging, starring |
| `workhub-server/note` | Note CRUD, folders, AI summary |
| `workhub-server/pomodoro` | Timer sessions, todos, statistics |
| `workhub-server/scraper` | Task management, delegates to Python service |
| `workhub-server/ai` | Configurable AI service (OpenAI-compatible) |
| `workhub-server/dashboard` | Aggregated statistics API |
| `workhub-server/plugin` | Dynamic module loading system |

## License

MIT
