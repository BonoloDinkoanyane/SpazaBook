import { Router } from 'express';
import { prisma } from '../prisma.js';
const router = Router();
// Enpoint returns a combined, chronologically sorted list of all credit
// transactions and repayments across every customer that belongs
// to the authenticated owner
function getStartDate(period) {
    const now = new Date();
    switch (period) {
        case 'day':
            return new Date(now.getFullYear(), now.getMonth(), now.getDate());
        case 'week': {
            const start = new Date(now);
            start.setDate(now.getDate() - 7);
            return start;
        }
        case 'month':
            return new Date(now.getFullYear(), now.getMonth(), 1);
        default:
            return null;
    }
}
router.get('/', async (req, res) => {
    if (!req.ownerId)
        return res.status(401).json({
            error: 'Unauthorized'
        });
    const ownerId = req.ownerId;
    const period = req.query.period;
    const type = req.query.type;
    const rawPage = parseInt(req.query.page, 10);
    const rawLimit = parseInt(req.query.limit, 10);
    const page = Number.isFinite(rawPage) && rawPage >= 1 ? rawPage : 1;
    const limit = Number.isFinite(rawLimit) && rawLimit >= 1 && rawLimit <= 200 ? rawLimit : 50;
    const skip = (page - 1) * limit;
    const startDate = getStartDate(period);
    const dateFilter = startDate ? { createdAt: { gte: startDate } } : {};
    // Ownership is scoped through the parent Customer relation because neither
    // CreditTransaction nor Repayment stores ownerId directly
    const ownerFilter = { customer: { ownerId } };
    try {
        // Fetches both types in parallel unless the caller filtered to one
        const [rawCredits, rawRepayments] = await Promise.all([
            type === 'repayment'
                ? []
                : prisma.creditTransaction.findMany({
                    where: { ...dateFilter, ...ownerFilter },
                    include: { customer: { select: { id: true, name: true } } },
                    orderBy: { createdAt: 'desc' },
                }),
            type === 'credit'
                ? []
                : prisma.repayment.findMany({
                    where: { ...dateFilter, ...ownerFilter },
                    include: { customer: { select: { id: true, name: true } } },
                    orderBy: { createdAt: 'desc' },
                }),
        ]);
        // Normalises both lists to a common shape
        const credits = rawCredits.map((t) => ({
            id: t.id,
            type: 'credit',
            customerId: t.customerId,
            customer: t.customer,
            amount: Number(t.amount),
            description: t.description ?? null,
            createdAt: t.createdAt,
        }));
        const repayments = rawRepayments.map((r) => ({
            id: r.id,
            type: 'repayment',
            customerId: r.customerId,
            customer: r.customer,
            amount: Number(r.amount),
            description: null,
            createdAt: r.createdAt,
        }));
        // Merge and sort newest-first, then applies in-memory pagination so the
        // caller gets a consistent ordering regardless of which type is requested
        const all = [...credits, ...repayments].sort((a, b) => b.createdAt.getTime() - a.createdAt.getTime());
        const total = all.length;
        const entries = all.slice(skip, skip + limit);
        const pages = Math.ceil(total / limit) || 1;
        res.json({
            page,
            limit,
            total,
            pages,
            entries,
        });
    }
    catch (err) {
        res.status(500).json({ error: 'Could not fetch ledger' });
    }
});
export default router;
//# sourceMappingURL=ledger.js.map