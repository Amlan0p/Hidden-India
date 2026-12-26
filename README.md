<div align="center">

# Hidden India

**Explore India. Discover the Unseen.**

An AI-powered native Android travel platform to discover **167 curated offbeat destinations**, generate grounded multi-day itineraries, translate across **17 Indian languages** with speech playback, browse **offline maps**, and access rapid emergency SOS.

[![Download APK](https://img.shields.io/badge/Download_APK-v1.0.0-FF8C00?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Amlan0p/Hidden-India/releases/latest)
[![Kotlin](https://img.shields.io/badge/Kotlin_2.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Node.js](https://img.shields.io/badge/Node.js_22-339933?style=for-the-badge&logo=nodedotjs&logoColor=white)](https://nodejs.org)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org)

[Download Latest APK](https://github.com/Amlan0p/Hidden-India/releases/latest) · [Screenshots](#-app-screenshots) · [Features](#-key-features) · [Architecture](#-architecture) · [Local Setup](#-local-setup)

<br />

<img src="docs/screenshots/discover.png" alt="Hidden India Discover Screen" width="380" />

</div>

---

## Overview

Popular travel apps repeatedly funnel visitors toward the same crowded hotspots. **Hidden India** pairs a rich **offline-ready catalog of 167 lesser-known destinations** across India with an **Express + PostgreSQL + AI backend** — helping travelers plan realistic routes, understand local culture and etiquette, translate everyday phrases, and stay safe even with patchy connectivity.

---

## App Screenshots

### Destination Guide & Embedded Map
<p align="center"><img src="docs/screenshots/destination-detail.png" alt="Hidden India Destination Detail" width="380" /></p>
<p align="center"><em>Curated destination header (Bomdila, Arunachal Pradesh) with best season, daily budget, offline pack size &amp; interactive OpenStreetMap view.</em></p>

<br />

### Cultural Experiences
<p align="center"><img src="docs/screenshots/experiences.png" alt="Hidden India Cultural Experiences" width="380" /></p>
<p align="center"><em>Verified local experiences (monastery dawn chants &amp; prayers) with duration and map links.</em></p>

<br />

### Ask the Place — AI Travel Companion
<p align="center"><img src="docs/screenshots/ask-ai.png" alt="Hidden India Guide AI Chat" width="380" /></p>
<p align="center"><em>Domain-scoped India travel &amp; culinary assistant with saved chat history and safety/etiquette tips.</em></p>

<br />

### Local Language Assistant & TTS
<p align="center"><img src="docs/screenshots/translator.png" alt="Hidden India Translator" width="380" /></p>
<p align="center"><em>Translations across 17 Indian languages with native script, phonetic pronunciation, literal meaning, cultural etiquette tip &amp; audio playback.</em></p>

<br />

### Interactive OpenStreetMap Explorer
<p align="center"><img src="docs/screenshots/interactive-map.png" alt="Hidden India Interactive Map" width="380" /></p>
<p align="center"><em>Filterable Leaflet map pins for hidden places, local food spots, and cultural experiences across India.</em></p>

<br />

### Offline Vault
<p align="center"><img src="docs/screenshots/offline-vault.png" alt="Hidden India Offline Vault" width="380" /></p>
<p align="center"><em>Manage downloaded destination packs with cached map tiles, culture lexicon &amp; emergency toolkit.</em></p>

---

## Key Features

### Discovery & Verified Catalog
- **167 Bundled Destinations** — Stored locally in `destinations.json` with cover thumbnails (`assets/cover_thumbs/`) and a **3.9 MB bundled SQLite verified image database** (`2,617` records with license/confidence metadata) so browsing works instantly.
- **Rich Destination Guides** — Places to visit, local cuisine, artisan experiences, ancient lore & historical chronicles, cultural guidelines, best season, daily budget estimates, emergency contacts, and YouTube links.
- **Search & Category Filtering** — Dedicated `HomeScreen` showcase and filterable `DiscoverScreen` across Heritage, Offbeat, Nature, Spiritual, Beaches, and Culture.

### AI Travel Intelligence
- **Grounded AI Trip Planner** — Runs deterministic **Haversine nearest-neighbor day routing** on the backend first (`planner.ts`), scoring by interest and budget, then enhances the wording via **Groq (`openai/gpt-oss-120b`)** with automatic **Google Gemini** fallback.
- **Ask the Place Companion** — Domain-guardrailed India travel & heritage chatbot with saved conversation history and Groq → Gemini → curated local knowledge fallback.
- **Cultural Translator + TTS** — Covers **17 bundled languages**, returning native script, Romanized phonetics, literal meaning, and a cultural etiquette tip — paired with on-device Android **Text-to-Speech** playback.

### Offline-First Maps & Safety
- **Interactive Leaflet Maps + Offline Tile Cache** — Embedded Leaflet map in Android `WebView` with live GPS tracking and local **OpenStreetMap tile caching (zooms 11–14)**.
- **Offline Vault** — Downloadable destination packs, cached images (`OfflineImageCache`), offline map mode, and quick access to Translator & SOS.
- **Emergency SOS** — National emergency dialers, live GPS coordinates, and nearest hospital/police lookup via backend **Geoapify Places API** (5 km → 15 km parallel search) with multi-mirror **OSM Overpass** fallback on both backend and device (`DirectOsmEmergencyService`).
- **Secure Accounts & Dual Themes** — bcrypt-hashed passwords, 30-day PostgreSQL sessions, Android `EncryptedSharedPreferences` (AES-256-GCM), synced favorites & itineraries, inline SVG avatars, and **Light + AMOLED Dark** theme toggle.

---

## Architecture

```mermaid
flowchart TB
    subgraph Android["Android App (Kotlin + Jetpack Compose)"]
        UI["16 Screens · 6-Tab Bottom Nav<br/>Light & AMOLED Dark Themes"]
        Assets["Bundled Offline Assets<br/>167 Destinations · 17 Languages · SQLite DB · Leaflet"]
        Sec["EncryptedSharedPreferences<br/>Retrofit + OkHttp + Offline Tile Cache"]
    end

    subgraph Backend["Express + TypeScript API (Render)"]
        API["REST Endpoints<br/>Auth · AI · Geo · Image Proxy"]
        Router["Deterministic Route Planner<br/>Haversine Clustering"]
    end

    DB[("PostgreSQL (Neon)<br/>users · sessions · favorites · itineraries · conversations")]
    AI["Groq Cloud → Gemini Fallback → Local Fallback"]
    GEO["Geoapify Places → OSM Overpass → Nominatim"]

    UI --> Assets
    UI --> Sec
    Sec -->|"HTTPS / Bearer Token"| API
    API --> Router
    API --> DB
    API --> AI
    API --> GEO
```

---

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Android App** | Kotlin 2.0.21, Jetpack Compose (BOM `2024.10.01`), Material 3, Navigation Compose 2.8, ViewModel, Coroutines, Coil + `coil-svg` 2.7 |
| **Networking & Storage** | Retrofit 2.11, OkHttp 4.12, Gson, SQLite (bundled verified image DB), `EncryptedSharedPreferences` (AES-256-GCM) |
| **Maps & Speech** | Leaflet (bundled in WebView), OpenStreetMap tiles, Offline Tile Cache (zoom 11–14), Android `TextToSpeech` |
| **Backend API** | Node.js 22, TypeScript 5.8, Express 4, PostgreSQL (`pg`, auto-TLS for Neon), `bcryptjs`, `esbuild` |
| **AI & Geo Services** | `groq-sdk` (`openai/gpt-oss-120b`), `@google/genai` (`gemini-3.7-flash` fallback), Geoapify Places API, OSM Overpass, Nominatim |
| **CI/CD & Hosting** | GitHub Actions APK release workflow (`.github/workflows/release-apk.yml`), Render Blueprint (`render.yaml`) |

---

## App Navigation

| Bottom Tab | Screen | Purpose |
| :--- | :--- | :--- |
| **Discover** | `HomeScreen` | Featured destinations, quick search, category browse |
| **Plan** | `TripPlannerScreen` | Build and save Haversine-grounded multi-day itineraries |
| **Ask AI** | `AskPlaceScreen` | Domain-scoped India heritage & travel chat companion |
| **Map** | `InteractiveMapScreen` | Live GPS Leaflet map with online/offline tile mode |
| **Offline** | `OfflineVaultScreen` | Cached destination packs, offline maps & quick tools |
| **Saved** | `FavoritesScreen` | Synced favorite destinations & saved trips |

Additional flows: `Welcome`, `Login`, `Signup`, `Discover` (filtered search results), `DestinationDetail`, `ItineraryResult`, `Translator`, `EmergencySOS`, `Profile`, and `ResponsibleTourism`.

---

## Backend API Endpoints

| Group | Endpoints |
| :--- | :--- |
| **Health & AI Status** | `GET /api/health` · `GET /api/ai/status` |
| **Auth & Sync** | `POST /api/auth/{signup,login,logout,password-reset}` · `GET /api/auth/me` · `PATCH /api/auth/profile` · `POST /api/auth/favorites/:destinationId` · `POST/DELETE /api/auth/itineraries` |
| **AI Intelligence** | `POST /api/ai/plan-trip` · `POST /api/ai/ask-place` · `POST /api/ai/translate` |
| **Conversations** | `GET/POST /api/users/:userId/conversations` · `GET/DELETE /api/users/:userId/conversations/:conversationId` |
| **Geo & Media** | `GET /api/geo/{reverse,nearest-emergency,ip-location}` · `GET /api/image-proxy` |

---

## Download APK

Pre-built Android APKs are published on GitHub Releases via the manual GitHub Actions workflow (`:app:assembleDebug`).

- **Latest Release:** [`github.com/Amlan0p/Hidden-India/releases/latest`](https://github.com/Amlan0p/Hidden-India/releases/latest)
- **Live Backend API:** `https://hidden-india-backend.onrender.com/`
- **Requirements:** Android 7.0+ (`minSdk 24`, `targetSdk 35`)

> Because this is a debug build distributed outside Google Play, allow *"Install from unknown sources"* when installing on your device.

---

## Local Setup

### 1. Backend API

```bash
git clone https://github.com/Amlan0p/Hidden-India.git
cd Hidden-India/backend

cp .env.example .env
npm install
npm run dev          # Starts tsx dev server on http://localhost:3001/api/health
```

Production build: `npm install --include=dev && npm run build && npm start`.

| Env Variable | Purpose |
| :--- | :--- |
| `DATABASE_URL` | PostgreSQL connection string (tables auto-created on boot) |
| `GROQ_API_KEY` | Primary AI provider key for trip planning, chat, and translation |
| `GEMINI_API_KEY` | Optional fallback AI provider key |
| `GEOAPIFY_API_KEY` | Fast nearby hospital/police discovery (falls back to OSM Overpass) |
| `DATABASE_SSL` | Optional: `true`, `false`, or `no-verify` |
| `PORT` | Server port (`.env.example` sets `3001`) |

### 2. Android App

1. Open `Hidden-India/android/` in **Android Studio** (Java 17, Gradle 8.14.3, `compileSdk 35`).
2. Sync Gradle and optionally update `API_BASE_URL` in `android/app/build.gradle` if targeting your local backend (`http://10.0.2.2:3001/` for the Android emulator).
3. Run on a connected device or emulator, or build with `./gradlew :app:assembleDebug`.

---

## Project Structure

```text
Hidden-India/
├── .github/workflows/release-apk.yml   # Builds & publishes debug APK to GitHub Releases
├── render.yaml                         # Render deployment config for backend/
├── android/
│   └── app/src/main/
│       ├── assets/                     # destinations.json (167), languages.json (17), leaflet.*, SQLite image DB
│       ├── java/in/hiddenindia/app/
│       │   ├── data/                   # Image/tile caches, DirectOsmEmergencyService, repositories
│       │   ├── network/                # Retrofit API client, AuthInterceptor, Encrypted TokenStorage
│       │   └── ui/                     # 16 Compose screens, 6-tab nav bar, dual theme, ViewModels
│       └── res/                        # Vector temple logo, splash screens, Playfair/Inter/JetBrains fonts
└── backend/
    ├── server.ts                       # Express API (AI, geo, emergency, image proxy, conversations)
    ├── server/                         # authRoutes.ts, db.ts, planner.ts, chatFormat.ts
    └── src/data/                       # Server-side destinations & languages data
```

---

## Author

Built by **Amlan Kar** — B.Tech CSE Student, Narula Institute of Technology

[![Portfolio](https://img.shields.io/badge/Portfolio-amlan0p.github.io-6D28D9?style=flat-square&logo=googlechrome&logoColor=white)](https://amlan0p.github.io/Portfolio/)
[![GitHub](https://img.shields.io/badge/GitHub-Amlan0p-181717?style=flat-square&logo=github&logoColor=white)](https://github.com/Amlan0p)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-Amlan_Kar-0A66C2?style=flat-square&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/amlan-kar-961b7b43b)
[![Email](https://img.shields.io/badge/Email-amlankar00%40gmail.com-EA4335?style=flat-square&logo=gmail&logoColor=white)](mailto:amlankar00@gmail.com)
