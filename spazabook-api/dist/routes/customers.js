import { Router } from 'express';
import { prisma } from '../prisma.js';
import { isNonEmptyString, isPositiveNumber } from '../utils/validators.js';
const router = Router();
function getCustomerId(req) {
    const { id } = req.params;
    return typeof id === 'string' ? id : null;
}
router.post('/', async (req, res) => {
    try {
        console.log("==== CREATE CUSTOMER ====");
        console.log("ownerId:", req.ownerId);
        console.log("body:", req.body);

        const customer = await prisma.customer.create({
            data: {
                ownerId: req.ownerId,
                name: req.body.name,
                phone: req.body.phone,
                address: req.body.address,
                creditLimit: req.body.creditLimit ?? 0
            }
        });

        return res.status(201).json(customer);

    } catch (err) {
        console.error("CREATE CUSTOMER ERROR:");
        console.error(err);

        return res.status(500).json({
            error: "Could not create customer",
            details: err
        });
    }
});
router.get('/', async (req, res) => {
    if (!req.ownerId)
        return res.status(401).json({ error: 'Unauthorized' });
    try {
        const customers = await prisma.customer.findMany({
            where: {
                ownerId: req.ownerId
            },
            include: {
                transactions: true,
                repayments: true
            },
        });
        // Keep the balance derived from transaction history rather than storing it.
        const withBalance = customers.map((c) => {
            const owed = c.transactions.reduce((sum, t) => sum + Number(t.amount), 0);
            const paid = c.repayments.reduce((sum, r) => sum + Number(r.amount), 0);
            return { ...c, balance: owed - paid };
        });
        res.json(withBalance);
    }
    catch (err) {
        res.status(500).json({ error: 'Could not fetch customers' });
    }
});
// Fetches a single customer only if it belongs to the requesting owner,
// null otherwise. Centralised here since every route below needs this
// same ownership check before acting on a specific customer id.
async function findOwnedCustomer(id, ownerId) {
    const customer = await prisma.customer.findUnique({
        where: {
            id
        },
        include: {
            transactions: true,
            repayments: true
        },
    });
    if (!customer || customer.ownerId !== ownerId)
        return null;
    return customer;
}
router.get('/:id', async (req, res) => {
    const customerId = getCustomerId(req);
    if (!customerId)
        return res.status(400).json({
            error: 'Customer id is required'
        });
    try {
        const customer = await findOwnedCustomer(customerId, req.ownerId);
        if (!customer)
            return res.status(404).json({
                error: 'Customer not found'
            });
        const owed = customer.transactions.reduce((sum, t) => sum + Number(t.amount), 0);
        const paid = customer.repayments.reduce((sum, r) => sum + Number(r.amount), 0);
        res.json({ ...customer, balance: owed - paid });
    }
    catch (err) {
        res.status(500).json({ error: 'Could not fetch customer' });
    }
});
router.put('/:id', async (req, res) => {
    const customerId = getCustomerId(req);
    if (!customerId)
        return res.status(400).json({
            error: 'Customer id is required'
        });
    try {
        const existing = await findOwnedCustomer(customerId, req.ownerId);
        if (!existing)
            return res.status(404).json({
                error: 'Customer not found'
            });
        const { name, phone, address, creditLimit } = req.body;
        const customer = await prisma.customer.update({
            where: { id: existing.id },
            data: { name, phone, address, creditLimit },
        });
        res.json(customer);
    }
    catch (err) {
        res.status(400).json({ error: 'Could not update customer' });
    }
});
router.delete('/:id', async (req, res) => {
    const customerId = getCustomerId(req);
    if (!customerId)
        return res.status(400).json({
            error: 'Customer id is required'
        });
    try {
        const existing = await findOwnedCustomer(customerId, req.ownerId);
        if (!existing)
            return res.status(404).json({
                error: 'Customer not found'
            });
        await prisma.customer.delete({ where: { id: existing.id } });
        res.status(204).send();
    }
    catch (err) {
        res.status(400).json({ error: 'Could not delete customer' });
    }
});
// Nested under a specific customer, rather than a standalone
// /transactions endpoint, since a credit entry never exists on its own.
router.post('/:id/credit', async (req, res) => {
    const customerId = getCustomerId(req);
    if (!customerId)
        return res.status(400).json({
            error: 'Customer id is required'
        });
    try {
        const existing = await findOwnedCustomer(customerId, req.ownerId);
        if (!existing)
            return res.status(404).json({
                error: 'Customer not found'
            });
        const { amount, description } = req.body;
        if (!isPositiveNumber(amount)) {
            return res.status(400).json({
                error: 'Amount must be a positive number'
            });
        }
        const transaction = await prisma.creditTransaction.create({
            data: {
                customerId: existing.id,
                amount,
                description
            },
        });
        res.status(201).json(transaction);
    }
    catch (err) {
        res.status(400).json({ error: 'Could not record credit transaction' });
    }
});
router.post('/:id/repayments', async (req, res) => {
    const customerId = getCustomerId(req);
    if (!customerId)
        return res.status(400).json({
            error: 'Customer id is required'
        });
    try {
        const existing = await findOwnedCustomer(customerId, req.ownerId);
        if (!existing)
            return res.status(404).json({
                error: 'Customer not found'
            });
        const { amount } = req.body;
        if (!isPositiveNumber(amount)) {
            return res.status(400).json({
                error: 'Amount must be a positive number'
            });
        }
        const repayment = await prisma.repayment.create({
            data: {
                customerId: existing.id,
                amount
            },
        });
        res.status(201).json(repayment);
    }
    catch (err) {
        res.status(400).json({ error: 'Could not record repayment' });
    }
});
export default router;
//# sourceMappingURL=customers.js.map