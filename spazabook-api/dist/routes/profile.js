import { Router } from 'express';
import { prisma } from '../prisma.js';
import { isNonEmptyString } from '../utils/validators.js';
const router = Router();
// Returns the Owner record for the authenticated user
router.get('/', async (req, res) => {
    if (!req.ownerId)
        return res.status(401).json({ error: 'Unauthorized' });
    try {
        const owner = await prisma.owner.upsert({
            where: { firebaseUid: req.ownerId },
            update: {},
            create: {
                email: req.email ?? '',
                firebaseUid: req.ownerId,
            },
        });
        res.json(owner);
    }
    catch (err) {
        res.status(500).json({ error: 'Could not fetch profile' });
    }
});
// Updates the Owner's shopName and/or language. Ignores unknown fields
router.put('/', async (req, res) => {
    if (!req.ownerId)
        return res.status(401).json({ error: 'Unauthorized' });
    const { shopName, language } = req.body;
    if (!isNonEmptyString(shopName)) {
        return res.status(400).json({ error: 'shopName is required' });
    }
    if (language !== undefined && !isNonEmptyString(language)) {
        return res.status(400).json({ error: 'language must be a non-empty string' });
    }
    try {
        const owner = await prisma.owner.upsert({
            where: { firebaseUid: req.ownerId },
            update: {
                ...(shopName !== undefined && { shopName }),
                ...(language !== undefined && { language }),
            },
            create: {
                email: req.email ?? '',
                firebaseUid: req.ownerId,
                ...(shopName !== undefined && { shopName }),
                ...(language !== undefined && { language }),
            },
        });
        res.json(owner);
    }
    catch (err) {
        res.status(500).json({ error: 'Could not update profile' });
    }
});
export default router;
//# sourceMappingURL=profile.js.map