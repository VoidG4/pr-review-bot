# 🤖 Private PR Code Review Bot

A self-hosted GitHub Pull Request review bot powered by local LLMs via Ollama.
**Zero code leaves the server** — designed for enterprise environments with strict data privacy requirements.

## Why local?

When working with proprietary codebases, sending code to external APIs (OpenAI, GitHub Copilot) risks:
- NDA violations
- Intellectual property exposure
- GDPR non-compliance

This bot runs entirely on your infrastructure.

## Features

- 🔍 **Automated PR reviews** — triggered by GitHub webhooks on every PR open/update
- 🧩 **Chunked summarization** — reviews each file independently, then performs cross-file analysis
- 💬 **Inline GitHub comments** — posts comments directly on PR lines, just like Copilot
- 🤖 **Adaptive model selection** — automatically picks the best model based on available RAM
- 🔐 **HMAC-SHA256 webhook verification** — ensures requests come from GitHub
- 📊 **Audit logging** — tracks every review with timing, model used, and status
- ⚡ **Rate limiting** — 10 reviews/hour per repo via Bucket4j
- 🔔 **Notifications** — Teams, Slack, or email when review completes

## Model recommendations

| Available RAM | Selected Model | Quality |
|---------------|---------------|---------|
| 32GB+ | qwen2.5-coder:14b | ⭐⭐⭐⭐ |
| 16GB+ | qwen2.5-coder:3b | ⭐⭐⭐ |
| 8GB+ | codellama:7b | ⭐⭐ |
| <8GB | llama3:1b | ⭐ |

## Setup (3 steps)

### 1. Clone
```bash
git clone https://github.com/VoidG4/pr-review-bot
cd pr-review-bot
```

### 2. Configure
```bash
cp .env.example .env
```
Fill in `.env` with your values:
- `GITHUB_TOKEN` — fine-grained token with Pull Requests (read/write) and Contents (read) permissions
- `GITHUB_WEBHOOK_SECRET` — any secret string you choose
- `ADMIN_API_KEY` — any secret string for admin endpoints

### 3. Run
```bash
docker-compose up
```
First run will pull the Ollama model (~9GB for 14b). Subsequent starts are instant.

## GitHub Webhook Setup

1. Go to your repo (or GitHub Organization) → **Settings** → **Webhooks** → **Add webhook**
2. Set Payload URL: `https://your-server/api/webhook/github`
3. Content type: `application/json`
4. Secret: same value as `GITHUB_WEBHOOK_SECRET` in your `.env`
5. Events: select **Pull requests** only

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/review` | Manual code review |
| GET | `/api/review/history` | Review history |
| POST | `/api/webhook/github` | GitHub webhook receiver |
| GET | `/api/admin/audit` | Audit logs (requires X-API-Key) |

Full API documentation available at `http://localhost:8080/swagger-ui.html`

## Tech Stack

- **Java 21** + **Spring Boot 3.x**
- **Ollama** — local LLM runtime
- **PostgreSQL** + **Flyway** — persistence and migrations
- **Bucket4j** — rate limiting
- **Docker Compose** — one-command setup
- **GitHub REST API** — webhook receiver and PR comments

## Architecture

```
┌─────────────────────────────────────────┐
│            Spring Boot App              │
│  ┌──────────┐  ┌──────────┐            │
│  │  webhook │  │  review  │            │
│  └──────────┘  └──────────┘            │
│  ┌──────────┐  ┌──────────┐            │
│  │   admin  │  │ notif.   │            │
│  └──────────┘  └──────────┘            │
└──────┬──────────────┬──────────────────┘
       │              │
  ┌────▼────┐   ┌─────▼──────┐
  │ Ollama  │   │ PostgreSQL │
  │ (local) │   │            │
  └─────────┘   └────────────┘
       │
  GitHub API ←→ GitHub Webhooks
```