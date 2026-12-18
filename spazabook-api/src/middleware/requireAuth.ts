import type { Request, Response, NextFunction } from 'express';
import { auth } from '../firebase.js';
import { prisma } from '../prisma.js';

export interface AuthenticatedRequest extends Request {
  ownerId?: string;
}




export async function requireAuth(req: AuthenticatedRequest, res: Response, next: NextFunction) {
  const header = req.headers.authorization;
  if (!header?.startsWith('Bearer ')) {
    return res.status(401).json({ 
      error: 'Missing or invalid Authorization header' 
    });
  }

  let decoded;
  try {
    decoded = await auth.verifyIdToken(header.slice(7));
  } catch {
    return res.status(401).json({ error: 'Invalid or expired token' });
  }

  try {
    const owner = await prisma.owner.upsert({
      where: { firebaseUid: decoded.uid },
      update: {},
      create: {
        firebaseUid: decoded.uid,
        email: decoded.email ?? '',
        name: decoded.name ?? '',
        profileImage: decoded.picture ?? '',
      },
    });
    req.ownerId = owner.id;
    next();
  } catch (err) {
    console.error('OWNER_LOOKUP_ERROR:', err);
    return res.status(500).json({ error: 'Could not load account' });
  }
}

