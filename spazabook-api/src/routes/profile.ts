import { Router } from 'express';
import { prisma } from '../prisma.js';
import { isNonEmptyString } from '../utils/validators.js';
import type { AuthenticatedRequest } from '../middleware/requireAuth.js';

const router = Router();

// retturns the owner record for the authenticated user
// requireAuth has already found or created it, so this is a plain lookup
router.get('/', async (req: AuthenticatedRequest, res) => {
  try {
    const owner = await prisma.owner.findUnique({ where: { id: req.ownerId! } });
    if (!owner) return res.status(404).json({ error: 'Profile not found' });
    res.json(owner);
  } catch (err) {
    res.status(500).json({ error: 'Could not fetch profile' });
  }
});

// updates the owner's shopName and/or language
router.put('/', async (req: AuthenticatedRequest, res) => {
  const { shopName, language, name } = req.body;

if (
  shopName !== undefined &&
  !isNonEmptyString(shopName)
) {
  return res.status(400).json({
    error: 'shopName must not be empty'
  });
}

if (
  language !== undefined &&
  ![0, 1, 2].includes(language)
) {
  return res.status(400).json({
    error: 'Invalid language'
  });
}

if (
    name !== undefined &&
    !isNonEmptyString(name)
  ) {
    return res.status(400).json({
      error: 'Name must not be empty'
    });
  }

  try {
    const owner = await prisma.owner.update({
      where: {
        id: req.ownerId!
      },
      data: {
        ...(shopName !== undefined && { shopName }),
        ...(language !== undefined && { language }),
        ...(name !== undefined && { name })
      }
    });

    res.json(owner);

  } catch (err) {
    res.status(500).json({
      error: 'Could not update profile'
    });
  }
});

export default router;
