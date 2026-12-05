# Pocket Bot API

## Purpose
This is the first cloud AI backend slice for Pocket Bot. It provides authenticated provider discovery, managed/BYOK credential selection, streaming chat, and conversation persistence.

## Local setup

Use Python 3.11 or newer.

\`\`\`bash
cd backend
python -m venv .venv
# Windows:
.venv\\Scripts\\activate
# Linux/macOS:
source .venv/bin/activate
pip install -r requirements.txt
cp .env.example .env
\`\`\`

Set a long random \`POCKET_BOT_ACCESS_TOKEN\` in \`.env\`. Add one or more managed provider API keys if you want managed mode. Never commit \`.env\`.

Start the API:

\`\`\`bash
uvicorn app.main:app --reload
\`\`\`

Health: \`http://127.0.0.1:8000/health\`

Interactive API docs: \`http://127.0.0.1:8000/docs\`

Run tests:

\`\`\`bash
pip install -r requirements.txt
pytest -q
\`\`\`

## Credential modes

- \`managed\`: the backend selects the provider key from its environment.
- \`byok\`: the request supplies \`api_key\`; the API uses it for that request only and never writes it to the database.

The Android app must authenticate with a user-provided access token. Do not embed the deployment access token or managed provider keys in the APK.

## Streaming chat

POST \`/v1/chat/stream\` with a Bearer access token. The response is Server-Sent Events:
- \`start\`: includes the conversation ID.
- \`delta\`: contains a text fragment.
- \`done\`: indicates successful completion.
- \`error\`: contains a sanitised failure message.

Disconnecting the HTTP stream cancels the provider request. User and completed assistant messages are stored in the configured database.

## Deployment

Set \`POCKET_BOT_ACCESS_TOKEN\`, \`DATABASE_URL\`, and provider keys in the hosting platform's secret/environment settings. Use PostgreSQL for a persistent cloud deployment. The SQLite default is for local development only.

## Current limitations

This is a personal-use foundation, not a public multi-tenant service. Before inviting other users, add per-user accounts, isolated conversation ownership, per-user BYOK credential vaulting, rate limits, quotas, abuse controls and database migrations. HTTPS is mandatory outside local development.
