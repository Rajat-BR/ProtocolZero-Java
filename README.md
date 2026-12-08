# ProtocolZero

AI-powered CI/CD failure diagnosis. Paste a failed build/test log, get back the
failure type, root cause, suggested fixes, and a confidence score.

## Stack

- **Backend** — Spring Boot (Java 21), one AI call via OpenRouter
- **Frontend** — React

## Run

```bash
./run.sh
```

The API starts on `http://localhost:8000`.

In a second terminal:

```bash
cd frontend
npm install
npm start
```

The UI runs on `http://localhost:3000` and talks to the API on port 8000.

## API

- `GET /` — health check
- `POST /analyze` — body `{"log": "<paste a log>"}`

Response fields: `failure_type`, `root_cause`, `fixes`, `confidence`, `verdict`,
`validation_notes`, `processing_time_ms`.

The API key is read from the `OPENROUTER_API_KEY` environment variable in `.env`
(not committed).

Deployment: see [DEPLOY.md](DEPLOY.md).
