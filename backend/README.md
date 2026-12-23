# Hidden India: backend

Node 22.13+ / Express / TypeScript API (AI trip planner, Ask-the-Place, translator, accounts, SOS helper).

## Run locally
```bash
cd backend
cp .env.example .env      # add DATABASE_URL (PostgreSQL/Neon) and GROQ_API_KEY
npm install
npm run dev               # http://localhost:3001/api/health
```

## Build / start (what Render runs)
```bash
npm install --include=dev && npm run build
npm start
```

## Notes
- Accounts, sessions, favorites, itineraries, and Ask-the-Place conversations are stored in PostgreSQL (`DATABASE_URL`, e.g. Neon). Tables and indexes are created automatically on startup via `initDb()`.
- TLS verification is enabled automatically for remote Postgres hosts (`*.neon.tech`) and disabled for `localhost`. Override with `DATABASE_SSL=true|false|no-verify`.
- `GET /api/geo/nearest-emergency?lat=&lon=` finds the nearest hospital and police station through OpenStreetMap (used by the SOS screen as a fallback).
- Image URLs are no longer served by this API: the Android app reads them from its bundled image database.
