import express from 'express';
import cors from 'cors';
import 'dotenv/config';

// ESM + Node16/Nodenext require explicit .js extensions in TS source.
// After build, these resolve to dist/routes/*.js automatically.

import customerRoutes from './routes/customers.js';
import stockRoutes from './routes/stock.js';
import dashboardRoutes from './routes/dashboard.js';
import profileRoutes from './routes/profile.js';
import ledgerRoutes from './routes/ledger.js';
import authRoutes from './middleware/auth.js';

import { requireAuth } from './middleware/requireAuth.js';

const app = express();

app.use(cors());
app.use(express.json());

// Public route
app.use('/auth', authRoutes);

// Protected routes
app.use('/api/customers', requireAuth, customerRoutes);
app.use('/api/stock', requireAuth, stockRoutes);
app.use('/api/dashboard', requireAuth, dashboardRoutes);
app.use('/api/profile', requireAuth, profileRoutes);
app.use('/api/ledger', requireAuth, ledgerRoutes);

// Health check
app.get('/', (_req, res) => {
  res.send('SpazaBook API is running');
});

const PORT = process.env.PORT || 3000;

app.listen(PORT, () => {
  console.log(`API running on port ${PORT}`);
});
