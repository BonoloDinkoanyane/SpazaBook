import { Router } from 'express';
import { prisma } from '../prisma.js';
import type { AuthenticatedRequest } from '../middleware/requireAuth.js';

const router = Router();

// Resolves a period filter into a start date
function getStartDate(period?: string): Date | null {
  const now = new Date();
  switch (period) {
    case 'day': //since midnight
      return new Date(now.getFullYear(), now.getMonth(), now.getDate());
    case 'week': { // rolling 7 days
      const start = new Date(now);
      start.setDate(now.getDate() - 7);
      return start;
    }
    case 'month': //since the 1st of the current month
      return new Date(now.getFullYear(), now.getMonth(), 1);
    default:
      return null;
  }
}

router.get('/', async (req: AuthenticatedRequest, res) => {
  if (!req.ownerId) return res.status(401).json({ error: 'Unauthorized' });

  try {
    const ownerId = req.ownerId;
    const period = req.query.period as string | undefined;
    const startDate = getStartDate(period);
    const dateFilter = startDate ? { createdAt: { gte: startDate } } : {};

    // CreditTransaction/Repayment have no ownerId of their own, so
    // ownership is scoped through the parent Customer relation
    const ownerFilter = { customer: { ownerId } };

    // Issued/repaid totals ARE period-filtered, not a running total
    const transactions = await prisma.creditTransaction.findMany({
      where: { ...dateFilter, ...ownerFilter },
    });
    const repayments = await prisma.repayment.findMany({
      where: { ...dateFilter, ...ownerFilter },
    });
    const totalCreditIssued = transactions.reduce((sum, t) => sum + Number(t.amount), 0);
    const totalRepaid = repayments.reduce((sum, r) => sum + Number(r.amount), 0);

    // Outstanding balance ignores the period filter because it's a
    // snapshot of everything owed right now across all this owner's
    // customers
    const allTransactions = await prisma.creditTransaction.findMany({ 
        where: ownerFilter 
    });

    const allRepayments = await prisma.repayment.findMany({ 
        where: ownerFilter 
    });

    const outstandingBalance =
      allTransactions.reduce((sum, t) => sum + Number(t.amount), 0) -
      allRepayments.reduce((sum, r) => sum + Number(r.amount), 0);

    const stockItems = await prisma.stockItem.findMany({ 
        where: { ownerId } 
    });

    const customerCount = await prisma.customer.count({
  where: { ownerId }
});

const stockCount = stockItems.length;

const stockValue = stockItems.reduce(
  (sum, item) => sum + item.quantity * Number(item.sellingPrice),
  0
);
const owner = await prisma.owner.findUnique({
  where: { id: ownerId },
  select: {
    shopName: true
  }
});

    const lowStockItems = stockItems.filter((item) => item.quantity <= item.lowStockThreshold);
res.json({
  period: period ?? "all-time",

  totalCreditIssued,
  totalRepaid,
  outstandingBalance,

  customerCount,
  stockCount,
  stockValue,

  lowStockItems,

   shopName: owner?.shopName ?? "New Shop",

  alerts: {
    lowStockCount: lowStockItems.length
  }
});
  } catch (err) {
    res.status(500).json({ 
        error: 'Could not load dashboard data' 
    });
  }
});

export default router;