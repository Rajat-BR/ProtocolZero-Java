# ProtocolZero

AI-powered CI/CD failure diagnosis. Paste a failed build/test log, get back the
failure type, root cause, suggested fixes, and a confidence score.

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

## Deploy on Render (free)

The project deploys as **two free Render services**:

1. **Backend** — a Web Service built from the `Dockerfile` (Java 21).
2. **Frontend** — a Static Site built from the `frontend/` folder.

Only the backend uses free instance hours, so keep it to a single web service.

### Backend (Web Service)

- New → Web Service → connect this GitHub repo.
- Runtime: **Docker** (uses the repo `Dockerfile`).
- Instance type: **Free**.
- Environment variable: `OPENROUTER_API_KEY` = your key (mark it secret).
- Deploy, then note the URL, e.g. `https://protocolzero-api.onrender.com`.
- Health check: `GET /` returns `{"status":"ok", ...}`.

### Frontend (Static Site)

- New → Static Site → same repo.
- Root directory: `frontend`
- Build command: `npm ci && npm run build`
- Publish directory: `build`
- Environment variable: `REACT_APP_API_URL` = the backend URL from above.
- Deploy. This is the public site URL.

### Keep the backend awake

Free web services sleep after 15 minutes without traffic. Create a free monitor at
https://uptimerobot.com:

- Monitor type: **HTTP(s)**
- URL: your backend URL (e.g. `https://protocolzero-api.onrender.com/`)
- Interval: **5 minutes**

A request every 5 minutes keeps the backend awake 24/7, well within the 750 free
instance hours per month.
