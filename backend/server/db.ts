import pg from 'pg';
import crypto from 'crypto';
import bcrypt from 'bcryptjs';

const { Pool } = pg;

// ----------------------------------------------------
// Persistent PostgreSQL database (Neon-ready).
//
// Accounts, sessions, favorites, saved itineraries, and Ask-the-Place
// conversations are stored in PostgreSQL configured via DATABASE_URL.
// Call `await initDb()` once during server startup before serving requests.
// ----------------------------------------------------

function getConnectionString(): string {
  const url = process.env.DATABASE_URL;
  if (!url) {
    throw new Error('DATABASE_URL is not set. Provide a PostgreSQL connection string (e.g. from Neon).');
  }
  // Strip sslmode / channel_binding so getSslConfig() is the single source of truth
  // and works consistently across pg versions and Neon pooled/direct URLs.
  try {
    const parsed = new URL(url);
    parsed.searchParams.delete('sslmode');
    parsed.searchParams.delete('channel_binding');
    return parsed.toString();
  } catch {
    return url;
  }
}

// SSL rules:
//  - DATABASE_SSL=true / 1      -> verify TLS certificates (standard for Neon & managed Postgres)
//  - DATABASE_SSL=no-verify     -> enable TLS without certificate verification
//  - DATABASE_SSL=false / 0     -> disable TLS
//  - unset (auto)               -> disable TLS for localhost / bare internal hostnames,
//                                  enable verified TLS for remote hosts (e.g. *.neon.tech)
function getSslConfig(connectionString: string): false | { rejectUnauthorized: boolean } {
  const flag = (process.env.DATABASE_SSL || '').trim().toLowerCase();
  if (flag === 'true' || flag === '1') return { rejectUnauthorized: true };
  if (flag === 'no-verify') return { rejectUnauthorized: false };
  if (flag === 'false' || flag === '0') return false;

  try {
    const { hostname } = new URL(connectionString);
    const isLocal = hostname === 'localhost' || hostname === '127.0.0.1' || hostname === '::1';
    const isInternal = !hostname.includes('.');
    return isLocal || isInternal ? false : { rejectUnauthorized: true };
  } catch {
    return false;
  }
}

let pool: pg.Pool | undefined;

export function getPool(): pg.Pool {
  if (!pool) {
    const connectionString = getConnectionString();
    pool = new Pool({
      connectionString,
      ssl: getSslConfig(connectionString),
      max: Number(process.env.DB_POOL_MAX) || 10,
      idleTimeoutMillis: 30000,
      connectionTimeoutMillis: 15000,
    });

    // Idle clients can disconnect when serverless Postgres (e.g. Neon) suspends.
    pool.on('error', (err) => {
      console.error('Unexpected PostgreSQL pool error:', err.message);
    });
  }
  return pool;
}

export async function closeDb(): Promise<void> {
  if (pool) {
    const active = pool;
    pool = undefined;
    await active.end();
  }
}

export async function initDb(): Promise<void> {
  await getPool().query(`
    CREATE TABLE IF NOT EXISTS users (
      id TEXT PRIMARY KEY,
      name TEXT NOT NULL,
      email TEXT NOT NULL UNIQUE,
      password_hash TEXT NOT NULL,
      avatar TEXT,
      role TEXT,
      created_at TEXT NOT NULL
    );

    CREATE TABLE IF NOT EXISTS sessions (
      token TEXT PRIMARY KEY,
      user_id TEXT NOT NULL,
      created_at TEXT NOT NULL,
      expires_at TEXT NOT NULL,
      FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
    );

    CREATE TABLE IF NOT EXISTS favorites (
      user_id TEXT NOT NULL,
      destination_id TEXT NOT NULL,
      created_at TEXT NOT NULL,
      PRIMARY KEY (user_id, destination_id)
    );

    CREATE TABLE IF NOT EXISTS itineraries (
      id TEXT PRIMARY KEY,
      user_id TEXT NOT NULL,
      destination_id TEXT NOT NULL,
      destination_name TEXT NOT NULL,
      payload TEXT NOT NULL,
      created_at TEXT NOT NULL
    );

    CREATE TABLE IF NOT EXISTS conversations (
      id TEXT PRIMARY KEY,
      user_id TEXT NOT NULL,
      destination_id TEXT,
      destination_name TEXT,
      title TEXT,
      messages TEXT NOT NULL,
      created_at TEXT NOT NULL,
      updated_at TEXT NOT NULL
    );

    CREATE INDEX IF NOT EXISTS idx_sessions_user ON sessions(user_id);
    CREATE INDEX IF NOT EXISTS idx_favorites_user ON favorites(user_id);
    CREATE INDEX IF NOT EXISTS idx_itineraries_user ON itineraries(user_id);
    CREATE INDEX IF NOT EXISTS idx_conversations_user ON conversations(user_id);
  `);
}

// ----------------------------------------------------
// Types
// ----------------------------------------------------
export interface DbUser {
  id: string;
  name: string;
  email: string;
  password_hash: string;
  avatar: string | null;
  role: string | null;
  created_at: string;
}

export interface PublicUser {
  id: string;
  name: string;
  email: string;
  avatar: string;
  role: string;
  favoriteDestinationIds: string[];
  savedItineraries: any[];
}

// ----------------------------------------------------
// User queries
// ----------------------------------------------------
export async function getUserByEmail(email: string): Promise<DbUser | undefined> {
  const { rows } = await getPool().query<DbUser>('SELECT * FROM users WHERE email = $1', [
    email.trim().toLowerCase(),
  ]);
  return rows[0];
}

export async function getUserById(id: string): Promise<DbUser | undefined> {
  const { rows } = await getPool().query<DbUser>('SELECT * FROM users WHERE id = $1', [id]);
  return rows[0];
}

export async function createUser(params: {
  name: string;
  email: string;
  passwordHash: string;
  avatar: string;
  role: string;
}): Promise<DbUser> {
  const id = `usr_${Date.now()}_${crypto.randomBytes(4).toString('hex')}`;
  const createdAt = new Date().toISOString();
  const { rows } = await getPool().query<DbUser>(
    `INSERT INTO users (id, name, email, password_hash, avatar, role, created_at)
     VALUES ($1, $2, $3, $4, $5, $6, $7)
     RETURNING *`,
    [id, params.name, params.email.trim().toLowerCase(), params.passwordHash, params.avatar, params.role, createdAt]
  );
  return rows[0];
}

export async function updateUser(
  id: string,
  patch: Partial<Pick<DbUser, 'name' | 'avatar' | 'role'>>
): Promise<DbUser | undefined> {
  const existing = await getUserById(id);
  if (!existing) return undefined;
  const next = { ...existing, ...patch };
  const { rows } = await getPool().query<DbUser>(
    'UPDATE users SET name = $1, avatar = $2, role = $3 WHERE id = $4 RETURNING *',
    [next.name, next.avatar, next.role, id]
  );
  return rows[0];
}

export async function updateUserPassword(id: string, passwordHash: string): Promise<void> {
  await getPool().query('UPDATE users SET password_hash = $1 WHERE id = $2', [passwordHash, id]);
}

// ----------------------------------------------------
// Sessions
// ----------------------------------------------------
const SESSION_TTL_DAYS = 30;

export async function createSession(userId: string): Promise<string> {
  const token = crypto.randomBytes(32).toString('hex');
  const createdAt = new Date();
  const expiresAt = new Date(createdAt.getTime() + SESSION_TTL_DAYS * 24 * 60 * 60 * 1000);
  await getPool().query(
    'INSERT INTO sessions (token, user_id, created_at, expires_at) VALUES ($1, $2, $3, $4)',
    [token, userId, createdAt.toISOString(), expiresAt.toISOString()]
  );
  return token;
}

export async function getUserBySessionToken(token: string): Promise<DbUser | undefined> {
  if (!token) return undefined;
  const { rows } = await getPool().query<{ token: string; user_id: string; expires_at: string }>(
    'SELECT token, user_id, expires_at FROM sessions WHERE token = $1',
    [token]
  );
  const session = rows[0];
  if (!session) return undefined;
  if (new Date(session.expires_at).getTime() < Date.now()) {
    await getPool().query('DELETE FROM sessions WHERE token = $1', [token]);
    return undefined;
  }
  return getUserById(session.user_id);
}

export async function deleteSession(token: string): Promise<void> {
  await getPool().query('DELETE FROM sessions WHERE token = $1', [token]);
}

// ----------------------------------------------------
// Favorites
// ----------------------------------------------------
export async function getFavorites(userId: string): Promise<string[]> {
  const { rows } = await getPool().query<{ destination_id: string }>(
    'SELECT destination_id FROM favorites WHERE user_id = $1',
    [userId]
  );
  return rows.map((r) => r.destination_id);
}

export async function toggleFavorite(userId: string, destinationId: string): Promise<string[]> {
  const { rows } = await getPool().query(
    'SELECT 1 FROM favorites WHERE user_id = $1 AND destination_id = $2',
    [userId, destinationId]
  );
  if (rows[0]) {
    await getPool().query('DELETE FROM favorites WHERE user_id = $1 AND destination_id = $2', [
      userId,
      destinationId,
    ]);
  } else {
    await getPool().query(
      'INSERT INTO favorites (user_id, destination_id, created_at) VALUES ($1, $2, $3) ON CONFLICT (user_id, destination_id) DO NOTHING',
      [userId, destinationId, new Date().toISOString()]
    );
  }
  return getFavorites(userId);
}

// ----------------------------------------------------
// Itineraries
// ----------------------------------------------------
export async function getItineraries(userId: string): Promise<any[]> {
  const { rows } = await getPool().query<{ payload: string }>(
    'SELECT payload FROM itineraries WHERE user_id = $1 ORDER BY created_at DESC',
    [userId]
  );
  return rows.map((r) => JSON.parse(r.payload));
}

export async function upsertItinerary(userId: string, itinerary: any): Promise<any[]> {
  await getPool().query(
    `INSERT INTO itineraries (id, user_id, destination_id, destination_name, payload, created_at)
     VALUES ($1, $2, $3, $4, $5, $6)
     ON CONFLICT (id) DO UPDATE
       SET payload = EXCLUDED.payload
       WHERE itineraries.user_id = EXCLUDED.user_id`,
    [
      itinerary.id,
      userId,
      itinerary.destinationId,
      itinerary.destinationName,
      JSON.stringify(itinerary),
      new Date().toISOString(),
    ]
  );
  return getItineraries(userId);
}

export async function deleteItinerary(userId: string, itineraryId: string): Promise<any[]> {
  await getPool().query('DELETE FROM itineraries WHERE id = $1 AND user_id = $2', [itineraryId, userId]);
  return getItineraries(userId);
}

// ----------------------------------------------------
// Conversations (Ask the Place chat history)
// ----------------------------------------------------
export async function getConversations(userId: string): Promise<any[]> {
  const { rows } = await getPool().query(
    'SELECT * FROM conversations WHERE user_id = $1 ORDER BY updated_at DESC',
    [userId]
  );
  return rows.map(rowToConversation);
}

export async function getConversation(userId: string, conversationId: string): Promise<any | undefined> {
  const { rows } = await getPool().query(
    'SELECT * FROM conversations WHERE id = $1 AND user_id = $2',
    [conversationId, userId]
  );
  return rows[0] ? rowToConversation(rows[0]) : undefined;
}

export async function upsertConversation(userId: string, conv: any): Promise<any | undefined> {
  const now = new Date().toISOString();
  await getPool().query(
    `INSERT INTO conversations (id, user_id, destination_id, destination_name, title, messages, created_at, updated_at)
     VALUES ($1, $2, $3, $4, $5, $6, $7, $8)
     ON CONFLICT (id) DO UPDATE
       SET destination_id = EXCLUDED.destination_id,
           destination_name = EXCLUDED.destination_name,
           title = EXCLUDED.title,
           messages = EXCLUDED.messages,
           updated_at = EXCLUDED.updated_at
       WHERE conversations.user_id = EXCLUDED.user_id`,
    [
      conv.conversationId,
      userId,
      conv.destinationId,
      conv.destinationName,
      conv.title,
      JSON.stringify(conv.messages || []),
      conv.createdAt || now,
      now,
    ]
  );
  return getConversation(userId, conv.conversationId);
}

export async function deleteConversation(userId: string, conversationId: string): Promise<boolean> {
  const result = await getPool().query('DELETE FROM conversations WHERE id = $1 AND user_id = $2', [
    conversationId,
    userId,
  ]);
  return (result.rowCount ?? 0) > 0;
}

function rowToConversation(row: any) {
  return {
    conversationId: row.id,
    userId: row.user_id,
    destinationId: row.destination_id,
    destinationName: row.destination_name,
    title: row.title,
    createdAt: row.created_at,
    updatedAt: row.updated_at,
    messages: JSON.parse(row.messages || '[]'),
  };
}

export const DEMO_ROBOT_AVATAR =
  'https://api.dicebear.com/7.x/bottts/svg?seed=developer%40hidden_india.in';

const DEVELOPER_LEGACY_AVATAR = `data:image/svg+xml;charset=utf-8,${encodeURIComponent(`
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 120 120">
  <defs>
    <linearGradient id="bg1" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#ea580c" />
      <stop offset="100%" stop-color="#7c2d12" />
    </linearGradient>
  </defs>
  <circle cx="60" cy="60" r="58" fill="url(#bg1)" stroke="#f97316" stroke-width="2"/>
  <path d="M38 48 C38 32 50 24 60 24 C70 24 82 32 82 48 C82 56 76 64 60 66 C44 64 38 56 38 48 Z" fill="#fed7aa"/>
  <path d="M34 40 C34 26 48 18 60 18 C74 18 86 28 86 42 C82 36 72 32 60 32 C48 32 38 36 34 40 Z" fill="#f97316"/>
  <path d="M48 20 C54 14 66 14 72 20 C66 22 54 22 48 20 Z" fill="#fbbf24"/>
  <circle cx="52" cy="46" r="2.5" fill="#431407"/>
  <circle cx="68" cy="46" r="2.5" fill="#431407"/>
  <path d="M50 56 C55 58 58 55 60 54 C62 55 65 58 70 56 C66 54 62 52 60 52 C58 52 54 54 50 56 Z" fill="#431407"/>
  <path d="M26 102 C28 78 44 70 60 70 C76 70 92 78 94 102 Z" fill="#fff7ed"/>
  <path d="M54 70 L60 88 L66 70 Z" fill="#ea580c"/>
</svg>`.trim())}`;

const encodeSvg = (svg: string) => `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svg.trim())}`;

export const CULTURAL_PRESET_AVATARS: string[] = [
  // 0: Cultural Connoisseur
  DEVELOPER_LEGACY_AVATAR,
  // 1: Himalayan Nomad
  encodeSvg(`
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 120 120">
  <defs>
    <linearGradient id="bg2" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#0284c7" />
      <stop offset="100%" stop-color="#0f172a" />
    </linearGradient>
  </defs>
  <circle cx="60" cy="60" r="58" fill="url(#bg2)" stroke="#38bdf8" stroke-width="2"/>
  <path d="M38 46 C38 30 48 22 60 22 C72 22 82 30 82 46 C82 56 76 64 60 66 C44 64 38 56 38 46 Z" fill="#fde047" fill-opacity="0.8"/>
  <path d="M34 44 C34 26 46 16 60 16 C74 16 86 26 86 44 C82 38 72 36 60 36 C48 36 38 38 34 44 Z" fill="#0284c7"/>
  <rect x="44" y="44" width="14" height="9" rx="3" fill="#0f172a"/>
  <rect x="62" y="44" width="14" height="9" rx="3" fill="#0f172a"/>
  <line x1="58" y1="48" x2="62" y2="48" stroke="#0f172a" stroke-width="2"/>
  <path d="M24 104 C26 76 44 68 60 68 C76 68 94 76 96 104 Z" fill="#e0f2fe"/>
  <path d="M52 68 L60 104 L68 68 Z" fill="#0284c7"/>
</svg>`),
  // 2: Heritage Chronicler
  encodeSvg(`
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 120 120">
  <defs>
    <linearGradient id="bg3" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#be123c" />
      <stop offset="100%" stop-color="#4c0519" />
    </linearGradient>
  </defs>
  <circle cx="60" cy="60" r="58" fill="url(#bg3)" stroke="#fb7185" stroke-width="2"/>
  <circle cx="60" cy="50" r="22" fill="#fed7aa"/>
  <path d="M36 46 C36 28 46 20 60 20 C74 20 84 28 84 46 C84 56 80 64 80 72 C74 58 72 38 60 38 C48 38 46 58 40 72 C40 64 36 56 36 46 Z" fill="#1e1b4b"/>
  <circle cx="60" cy="42" r="2" fill="#be123c"/>
  <circle cx="52" cy="48" r="2.2" fill="#1e1b4b"/>
  <circle cx="68" cy="48" r="2.2" fill="#1e1b4b"/>
  <path d="M26 104 C28 78 44 68 60 68 C76 68 92 78 94 104 Z" fill="#fdf2f8"/>
  <path d="M44 68 L60 104 L84 76 Z" fill="#e11d48"/>
</svg>`),
  // 3: Wildlife Naturalist
  encodeSvg(`
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 120 120">
  <defs>
    <linearGradient id="bg4" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#059669" />
      <stop offset="100%" stop-color="#064e3b" />
    </linearGradient>
  </defs>
  <circle cx="60" cy="60" r="58" fill="url(#bg4)" stroke="#34d399" stroke-width="2"/>
  <ellipse cx="60" cy="38" rx="28" ry="8" fill="#a16207"/>
  <path d="M42 38 C42 24 50 18 60 18 C70 18 78 24 78 38 Z" fill="#ca8a04"/>
  <path d="M42 42 C42 38 48 38 60 38 C72 38 78 38 78 42 C78 56 74 64 60 66 C46 64 42 56 42 42 Z" fill="#fed7aa"/>
  <circle cx="52" cy="48" r="2" fill="#1e293b"/>
  <circle cx="68" cy="48" r="2" fill="#1e293b"/>
  <path d="M26 104 C28 78 44 70 60 70 C76 70 92 78 94 104 Z" fill="#fef08a"/>
  <path d="M48 70 L60 104 L72 70 Z" fill="#047857"/>
</svg>`),
  // 4: Spiritual Seeker
  encodeSvg(`
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 120 120">
  <defs>
    <linearGradient id="bg5" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#d97706" />
      <stop offset="100%" stop-color="#451a03" />
    </linearGradient>
  </defs>
  <circle cx="60" cy="60" r="58" fill="url(#bg5)" stroke="#fbbf24" stroke-width="2"/>
  <circle cx="60" cy="48" r="20" fill="#fed7aa"/>
  <path d="M58 36 L62 36 L60 46 Z" fill="#dc2626"/>
  <circle cx="60" cy="47" r="1.5" fill="#fbbf24"/>
  <circle cx="52" cy="48" r="2" fill="#1e293b"/>
  <circle cx="68" cy="48" r="2" fill="#1e293b"/>
  <path d="M26 104 C28 78 44 68 60 68 C76 68 92 78 94 104 Z" fill="#fef3c7"/>
  <path d="M38 72 L60 104 L82 72 Z" fill="#f59e0b"/>
</svg>`),
  // 5: Coast-to-Coast Wanderer
  encodeSvg(`
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 120 120">
  <defs>
    <linearGradient id="bg6" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#0d9488" />
      <stop offset="100%" stop-color="#134e4a" />
    </linearGradient>
  </defs>
  <circle cx="60" cy="60" r="58" fill="url(#bg6)" stroke="#2dd4bf" stroke-width="2"/>
  <path d="M36 40 C36 24 48 18 60 18 C72 18 84 24 84 40 L92 44 L92 48 L84 46 C82 56 74 64 60 66 C46 64 38 56 36 46 L28 48 L28 44 Z" fill="#fed7aa"/>
  <path d="M34 36 C34 22 46 16 60 16 C74 16 86 22 86 36 Z" fill="#14b8a6"/>
  <rect x="28" y="40" width="8" height="14" rx="3" fill="#0f172a"/>
  <rect x="84" y="40" width="8" height="14" rx="3" fill="#0f172a"/>
  <path d="M26 104 C28 78 44 70 60 70 C76 70 92 78 94 104 Z" fill="#ccfbf1"/>
  <path d="M52 70 L60 104 L68 70 Z" fill="#0f766e"/>
</svg>`),
];

export function presetAvatarForEmail(email: string): string {
  const clean = (email || '').trim().toLowerCase();
  if (!clean) return CULTURAL_PRESET_AVATARS[0];
  let hash = 0;
  for (let i = 0; i < clean.length; i++) {
    hash = (Math.imul(hash, 31) + clean.charCodeAt(i)) | 0;
  }
  const idx = ((hash % CULTURAL_PRESET_AVATARS.length) + CULTURAL_PRESET_AVATARS.length) % CULTURAL_PRESET_AVATARS.length;
  return CULTURAL_PRESET_AVATARS[idx];
}

// ----------------------------------------------------
// Seed the demo account (Developer) so the "Try Demo Account" button
// on the login page keeps working. Idempotent — only runs once.
// ----------------------------------------------------
export async function seedDemoAccount(): Promise<void> {
  // Migrate legacy demo accounts if present
  const legacy = await getUserByEmail('arjun.singh@heritage.in');
  if (legacy) {
    await getPool().query(
      "UPDATE users SET email = 'developer@hidden_india.in', name = 'Developer' WHERE id = $1",
      [legacy.id]
    );
  }

  const existing = await getUserByEmail('developer@hidden_india.in');
  if (existing) {
    // Update name to Developer if it was not set
    if (existing.name !== 'Developer') {
      await getPool().query("UPDATE users SET name = 'Developer' WHERE id = $1", [existing.id]);
    }
    // Keep the robot avatar as the demo account's default
    if (
      !existing.avatar ||
      existing.avatar.includes('Indian_man_portrait') ||
      existing.avatar.includes('googleusercontent') ||
      existing.avatar === DEVELOPER_LEGACY_AVATAR
    ) {
      await getPool().query('UPDATE users SET avatar = $1 WHERE id = $2', [
        DEMO_ROBOT_AVATAR,
        existing.id,
      ]);
    }
    return;
  }

  const passwordHash = await bcrypt.hash('heritage123', 10);
  const user = await createUser({
    name: 'Developer',
    email: 'developer@hidden_india.in',
    passwordHash,
    avatar: DEMO_ROBOT_AVATAR,
    role: 'Cultural Connoisseur',
  });

  for (const destId of ['bundi', 'majuli', 'orchha']) {
    await toggleFavorite(user.id, destId);
  }
}

export async function toPublicUser(u: DbUser): Promise<PublicUser> {
  const [favoriteDestinationIds, savedItineraries] = await Promise.all([
    getFavorites(u.id),
    getItineraries(u.id),
  ]);
  return {
    id: u.id,
    name: u.name,
    email: u.email,
    avatar: u.avatar || '',
    role: u.role || 'Conscious Explorer',
    favoriteDestinationIds,
    savedItineraries,
  };
}
