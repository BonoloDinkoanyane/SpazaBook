import { auth } from "../firebase.js";
export async function requireAuth(req, res, next) {
    const authHeader = req.headers.authorization;
    if (!authHeader?.startsWith("Bearer ")) {
        return res.status(401).json({ error: "Missing or invalid Authorization header" });
    }
    try {
        const token = authHeader.slice(7); // remove "Bearer "
        const decoded = await auth.verifyIdToken(token);
        const owner = await prisma.owner.findUnique({
    where: {
        firebaseUid: decoded.uid
    }
});
        req.ownerId = decoded.uid;
        if (decoded.email !== undefined) {
            req.email = decoded.email;
        }
        next();
    }
    catch (err) {
        return res.status(401).json({ error: "Invalid or expired token" });
    }
}
//# sourceMappingURL=requireAuth.js.map