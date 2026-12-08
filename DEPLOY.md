# Deploy on Render (free)

Two free services: a Docker Web Service (backend) and a Static Site (frontend).
Only the backend uses free instance hours.

## Backend (Web Service)

- Runtime: **Docker** (uses the repo `Dockerfile`)
- Instance Type: **Free**
- Environment variable: `OPENROUTER_API_KEY` (secret)
- Health Check Path: `/`

## Frontend (Static Site)

- Root Directory: `frontend`
- Build Command: `npm ci && npm run build`
- Publish Directory: `build`
- Environment variable: `REACT_APP_API_URL` = the backend URL (no trailing slash)

## Keep the backend awake

Free web services sleep after 15 minutes without traffic. Add a free monitor at
https://uptimerobot.com:

- Type: **HTTP(s)**
- URL: the backend URL
- Interval: **5 minutes**

> The free plan grants 750 instance hours/month — enough for **one** web service
> running 24/7. Don't keep two free backends awake at once.
