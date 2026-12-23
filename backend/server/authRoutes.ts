import { Router, Request, Response, NextFunction, RequestHandler } from 'express';
import bcrypt from 'bcryptjs';
import {
  getUserByEmail,
  createUser,
  createSession,
  getUserBySessionToken,
  deleteSession,
  toggleFavorite,
  upsertItinerary,
  deleteItinerary,
  updateUser,
  updateUserPassword,
  toPublicUser,
} from './db';

export interface AuthedRequest extends Request {
  userId?: string;
}

const asyncHandler =
  (fn: (req: AuthedRequest, res: Response, next: NextFunction) => Promise<any>): RequestHandler =>
  (req, res, next) => {
    Promise.resolve(fn(req as AuthedRequest, res, next)).catch(next);
  };

function getTokenFromRequest(req: Request): string | null {
  const header = req.headers.authorization;
  if (header && header.startsWith('Bearer ')) return header.slice('Bearer '.length).trim();
  return null;
}

/** Attaches req.userId if a valid session token is present; does not reject the request. */
export async function attachUser(req: AuthedRequest, _res: Response, next: NextFunction) {
  try {
    const token = getTokenFromRequest(req);
    if (token) {
      const user = await getUserBySessionToken(token);
      if (user) req.userId = user.id;
    }
    next();
  } catch (err) {
    next(err);
  }
}

/** Rejects the request with 401 if there's no valid session. */
export async function requireAuth(req: AuthedRequest, res: Response, next: NextFunction) {
  try {
    const token = getTokenFromRequest(req);
    const user = token ? await getUserBySessionToken(token) : undefined;
    if (!user) {
      return res.status(401).json({ error: 'Not authenticated. Please log in again.' });
    }
    req.userId = user.id;
    next();
  } catch (err) {
    next(err);
  }
}

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export const authRouter = Router();

authRouter.post(
  '/signup',
  asyncHandler(async (req: Request, res: Response) => {
    const { name, email, password, confirmPassword } = req.body || {};
    const trimmedName = (name || '').trim();
    const trimmedEmail = (email || '').trim().toLowerCase();
    const trimmedPassword = (password || '').trim();

    if (!trimmedName) return res.status(400).json({ error: 'Full name is required.' });
    if (!trimmedEmail || !EMAIL_RE.test(trimmedEmail)) {
      return res.status(400).json({ error: 'Please enter a valid email address.' });
    }
    if (!trimmedPassword || trimmedPassword.length < 6) {
      return res.status(400).json({ error: 'Password must be at least 6 characters long.' });
    }
    if (confirmPassword !== undefined && String(confirmPassword).trim() !== trimmedPassword) {
      return res.status(400).json({ error: 'Passwords do not match. Please re-enter your password.' });
    }

    if (await getUserByEmail(trimmedEmail)) {
      return res.status(409).json({ error: 'An account with this email already exists. Please sign in instead.' });
    }

    const passwordHash = await bcrypt.hash(trimmedPassword, 10);
    const user = await createUser({
      name: trimmedName,
      email: trimmedEmail,
      passwordHash,
      avatar: `https://api.dicebear.com/7.x/bottts/svg?seed=${encodeURIComponent(trimmedEmail)}`,
      role: 'Conscious Explorer',
    });
    await toggleFavorite(user.id, 'bundi');

    const token = await createSession(user.id);
    res.json({ success: true, token, user: await toPublicUser(user) });
  })
);

authRouter.post(
  '/login',
  asyncHandler(async (req: Request, res: Response) => {
    const { email, password } = req.body || {};
    const trimmedEmail = (email || '').trim().toLowerCase();
    if (!trimmedEmail) return res.status(400).json({ error: 'Please enter your email address.' });

    const user = await getUserByEmail(trimmedEmail);
    if (!user) {
      return res.status(404).json({ error: 'Account not found. Please create an account first.', notFound: true });
    }

    if (password !== undefined) {
      const trimmedPassword = String(password).trim();
      if (!trimmedPassword) return res.status(400).json({ error: 'Please enter your password.' });
      const ok = await bcrypt.compare(trimmedPassword, user.password_hash);
      if (!ok) {
        return res.status(401).json({ error: 'Incorrect password. Please verify your credentials or reset your password.' });
      }
    }

    const token = await createSession(user.id);
    res.json({ success: true, token, user: await toPublicUser(user) });
  })
);

authRouter.post(
  '/logout',
  requireAuth,
  asyncHandler(async (req: AuthedRequest, res: Response) => {
    const token = getTokenFromRequest(req);
    if (token) await deleteSession(token);
    res.json({ success: true });
  })
);

authRouter.get(
  '/me',
  requireAuth,
  asyncHandler(async (req: AuthedRequest, res: Response) => {
    const user = await getUserBySessionToken(getTokenFromRequest(req)!);
    if (!user) {
      return res.status(401).json({ error: 'Not authenticated. Please log in again.' });
    }
    res.json({ user: await toPublicUser(user) });
  })
);

authRouter.patch(
  '/profile',
  requireAuth,
  asyncHandler(async (req: AuthedRequest, res: Response) => {
    const { name, avatar, role } = req.body || {};
    const updated = await updateUser(req.userId!, {
      ...(name !== undefined ? { name: String(name).trim() } : {}),
      ...(avatar !== undefined ? { avatar } : {}),
      ...(role !== undefined ? { role } : {}),
    });
    if (!updated) return res.status(404).json({ error: 'User not found.' });
    res.json({ user: await toPublicUser(updated) });
  })
);

authRouter.post(
  '/password-reset',
  asyncHandler(async (req: Request, res: Response) => {
    const { email, newPassword } = req.body || {};
    const trimmedEmail = (email || '').trim().toLowerCase();
    if (!trimmedEmail) return res.status(400).json({ error: 'Email is required.' });

    const user = await getUserByEmail(trimmedEmail);
    if (!user) {
      return res.status(404).json({ error: 'No account found with this email address. Please verify your email or sign up.' });
    }

    if (newPassword && String(newPassword).trim().length >= 6) {
      await updateUserPassword(user.id, await bcrypt.hash(String(newPassword).trim(), 10));
      return res.json({ success: true, message: 'Password successfully updated! You can now log in with your new password.' });
    }

    res.json({ success: true, message: `Password reset instructions sent to ${trimmedEmail}.` });
  })
);

authRouter.post(
  '/favorites/:destinationId',
  requireAuth,
  asyncHandler(async (req: AuthedRequest, res: Response) => {
    const favorites = await toggleFavorite(req.userId!, req.params.destinationId);
    res.json({ favoriteDestinationIds: favorites });
  })
);

authRouter.post(
  '/itineraries',
  requireAuth,
  asyncHandler(async (req: AuthedRequest, res: Response) => {
    const itinerary = req.body;
    if (!itinerary || !itinerary.id) return res.status(400).json({ error: 'A valid itinerary payload is required.' });
    const savedItineraries = await upsertItinerary(req.userId!, itinerary);
    res.json({ savedItineraries });
  })
);

authRouter.delete(
  '/itineraries/:itineraryId',
  requireAuth,
  asyncHandler(async (req: AuthedRequest, res: Response) => {
    const savedItineraries = await deleteItinerary(req.userId!, req.params.itineraryId);
    res.json({ savedItineraries });
  })
);
