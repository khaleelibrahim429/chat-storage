# Chat Storage Service
A Spring Boot + PostgreSQL backend for managing chat sessions and messages. Supports session lifecycle, message persistence, favorites, renaming, and deletion. Secured with API key authentication, rate limiting, and centralized error handling. Dockerized for easy local setup.

# Features
### Chat Sessions

* Create, rename, favorite/unfavorite, soft delete

### Chat Messages

* Save messages with sender, content, optional context/metadata

* Retrieve full message history per session

### Security

* API key authentication (X-API-Key header)

* Configurable rate limiting

### Infrastructure

* Centralized logging & global error handling

* Environment-specific configs via .env

* Dockerized Postgres for local development

# 🛠️ Tech Stack
Backend: Java 21, Spring Boot 3

Database: PostgreSQL 16

Build Tool: Maven

Containerization: Docker & Docker Compose

Client Tools: pgAdmin, Postman

# ⚙️ Setup Instructions
1. Clone the repo
   bash
   git clone https://github.com/<your-username>/chat-storage.git
   cd chat-storage
2. Configure environment
   Create a .env file in the project root:

env
APP_PORT=8080
DB_HOST=localhost
DB_PORT=5432
DB_NAME=chatdb
DB_USER=chatuser
DB_PASSWORD=chatpass
API_KEY=dev-secret
CORS_ALLOWED_ORIGINS=http://localhost:3000
RATE_LIMIT_REQUESTS_PER_MINUTE=100
3. Start Postgres with Docker
   bash
   docker compose up -d
4. Create schema manually (via pgAdmin or psql)
   Run this SQL inside chatdb:

sql
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE IF NOT EXISTS chat_sessions (
id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
user_id VARCHAR(255) NOT NULL,
title VARCHAR(255) NOT NULL,
favorite BOOLEAN NOT NULL DEFAULT FALSE,
deleted BOOLEAN NOT NULL DEFAULT FALSE,
created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS chat_messages (
id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
session_id UUID NOT NULL REFERENCES chat_sessions(id) ON DELETE CASCADE,
sender VARCHAR(50) NOT NULL,
content TEXT NOT NULL,
context_json JSONB,
metadata_json JSONB,
created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_chat_sessions_user_id ON chat_sessions(user_id);
CREATE INDEX IF NOT EXISTS idx_chat_messages_session_id ON chat_messages(session_id);
5. Run the app
   bash
   mvn spring-boot:run
   🔑 API Endpoints
   All requests require header:

Code
X-API-Key: dev-secret
Sessions
POST /api/v1/sessions → Create session

json
{ "userId": "user123", "title": "My First Chat" }
GET /api/v1/sessions?userId=user123 → List sessions

PATCH /api/v1/sessions/{id}/rename → Rename session

json
{ "title": "Renamed Chat" }
PATCH /api/v1/sessions/{id}/favorite → Mark/unmark favorite

json
{ "favorite": true }
DELETE /api/v1/sessions/{id} → Soft delete session + cascade messages

Messages
POST /api/v1/messages → Add message

json
{
"sessionId": "uuid-of-session",
"sender": "user",
"content": "Hello!",
"contextJson": { "topic": "greeting" },
"metadataJson": { "lang": "en" }
}
GET /api/v1/messages?sessionId=uuid-of-session → Get message history

DELETE /api/v1/messages/{id} → Delete message

*📦 Docker Notes
Postgres runs in container chat-storage-db-1

pgAdmin can be used to inspect DB

Data persists in Docker volume chat-storage_pgdata

🧪 Testing
Use Postman or curl with the given payloads

bash
curl -X POST http://localhost:8080/api/v1/sessions \
-H "Content-Type: application/json" \
-H "X-API-Key: dev-secret" \
-d '{"userId":"user123","title":"Test Chat"}'