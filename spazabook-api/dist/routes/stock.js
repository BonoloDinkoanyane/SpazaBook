import { Router } from 'express';
import { prisma } from '../prisma.js';
const router = Router();
function getStockId(req) {
    const { id } = req.params;
    return typeof id === 'string' ? id : null;
}
function getOwnerId(req) {
    return req.ownerId ?? null;
}
router.post('/', async (req, res) => {
    const ownerId = getOwnerId(req);
    if (!ownerId)
        return res.status(401).json({ error: 'Unauthorized' });
    try {
        const { name, quantity, price, category, lowStockThreshold } = req.body;
        const item = await prisma.stockItem.create({
            data: {
                name,
                quantity,
                price,
                category,
                lowStockThreshold,
                owner: { connect: { id: ownerId } },
            },
        });
        res.status(201).json(item);
    }
    catch (err) {
        res.status(400).json({ error: 'Could not create stock item' });
    }
});
router.get('/', async (req, res) => {
    const ownerId = getOwnerId(req);
    if (!ownerId)
        return res.status(401).json({ error: 'Unauthorized' });
    try {
        const items = await prisma.stockItem.findMany({ where: { ownerId } });
        res.json(items);
    }
    catch (err) {
        res.status(500).json({ error: 'Could not fetch stock items' });
    }
});
router.get('/:id', async (req, res) => {
    const ownerId = getOwnerId(req);
    const id = getStockId(req);
    if (!ownerId)
        return res.status(401).json({ error: 'Unauthorized' });
    if (!id)
        return res.status(400).json({ error: 'Item id is required' });
    try {
        const item = await prisma.stockItem.findFirst({ where: { id, ownerId } });
        if (!item)
            return res.status(404).json({ error: 'Item not found' });
        res.json(item);
    }
    catch (err) {
        res.status(500).json({ error: 'Could not fetch stock item' });
    }
});
router.put('/:id', async (req, res) => {
    const ownerId = getOwnerId(req);
    const id = getStockId(req);
    if (!ownerId)
        return res.status(401).json({ error: 'Unauthorized' });
    if (!id)
        return res.status(400).json({ error: 'Item id is required' });
    try {
        const { name, quantity, price, category, lowStockThreshold } = req.body;
        const item = await prisma.stockItem.update({
            where: { id, ownerId },
            data: { name, quantity, price, category, lowStockThreshold },
        });
        res.json(item);
    }
    catch (err) {
        res.status(404).json({ error: 'Item not found' });
    }
});
router.delete('/:id', async (req, res) => {
    const ownerId = getOwnerId(req);
    const id = getStockId(req);
    if (!ownerId)
        return res.status(401).json({ error: 'Unauthorized' });
    if (!id)
        return res.status(400).json({ error: 'Item id is required' });
    try {
        await prisma.stockItem.delete({ where: { id, ownerId } });
        res.status(204).send();
    }
    catch (err) {
        res.status(404).json({ error: 'Item not found' });
    }
});
export default router;
//# sourceMappingURL=stock.js.map