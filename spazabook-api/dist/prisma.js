import "dotenv/config";
import { PrismaPg } from "@prisma/adapter-pg";
import { PrismaClient } from "./generated/prisma/client.js";
const adapter = new PrismaPg({ connectionString: process.env.DATABASE_URL });
// Single shared instance, imported by every route file, so the whole
// app uses one connection pool instead of opening a new one on every call
export const prisma = new PrismaClient({ adapter });
//# sourceMappingURL=prisma.js.map