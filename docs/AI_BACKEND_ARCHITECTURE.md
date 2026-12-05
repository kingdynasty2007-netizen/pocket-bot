# Pocket Bot AI Backend — First Integration Slice

## Confirmed deployment choices
- Cloud-hosted Python FastAPI service.
- Personal-use deployment initially, with a clear path to multi-user accounts.
- Hybrid conversation storage: Android local storage remains the offline source; backend persistence supports synchronisation.
- Both managed server credentials and user-supplied BYOK credentials.
- Kotlin remains the Android platform; Compose migration is a separate UI task.

## First five backend capabilities
1. Access-token protection for private API routes.
2. Managed and BYOK credential resolution.
3. Common provider routing for OpenAI, Google Gemini and Anthropic.
4. Server-Sent Events streaming with disconnect cancellation.
5. Conversation and message persistence.

## Request flow
Android client -> HTTPS + Pocket Bot bearer token -> FastAPI -> credential resolver -> provider adapter -> SSE stream -> local Android store and cloud conversation record.

Managed keys are read from deployment environment variables. BYOK keys are supplied only for the request and are never written to the database. The API deliberately does not return raw provider error bodies.

## API surface
- \`GET /health\`: public health probe.
- \`GET /v1/providers\`: authenticated provider capability and managed-availability catalogue.
- \`GET /v1/conversations\`: authenticated conversation summaries.
- \`GET /v1/conversations/{id}\`: authenticated conversation and message history.
- \`POST /v1/chat/stream\`: authenticated streaming chat.

## Security boundary
The initial access token is a single-owner deployment credential, not a multi-user identity system. It must be supplied during private setup and stored on Android using Keystore-backed encryption. Never embed it in the APK. Do not log BYOK keys, request bodies containing keys, or provider authorization headers. Public multi-user launch requires proper account authentication, per-user data isolation, quotas, and encrypted credential storage.

## Local development
See \`backend/README.md\` and \`backend/.env.example\`. SQLite is for local development. Use PostgreSQL for cloud hosting.
