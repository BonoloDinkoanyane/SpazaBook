import { Router } from "express";
import { auth } from "../firebase.js";
import { prisma } from "../prisma.js";
const router = Router();
/**
 * POST /auth/google
 * Body: { idToken: string }
 */
router.post("/google", async (req, res) => {
    try {
        const { idToken } = req.body;
        if (!idToken) {
            return res.status(400).json({ error: "Missing idToken" });
        }
        // Verify Google ID token using Firebase Admin
        const decoded = await auth.verifyIdToken(idToken);
        const googleUid = decoded.uid;
        const email = decoded.email;
        const name = decoded.name;
        const picture = decoded.picture;
        // Check if user already exists
        let owner = await prisma.owner.findUnique({
            where: { firebaseUid: googleUid },
        });
        // If not, create new owner
        if (!owner) {
            owner = await prisma.owner.create({
                data: {
                    firebaseUid: googleUid,
                    email: email ?? "",
                    name: name ?? "",
                    profileImage: picture ?? "",
                },
            });
        }
        // Temporary token (you can replace with JWT later)
        const token = googleUid;
        return res.json({
            token,
            ownerId: owner.id,
        });
    }
    catch (err) {
        console.error("GOOGLE_AUTH_ERROR:", err);
        return res.status(500).json({ error: "Google authentication failed" });
    }
});
export default router;
//# sourceMappingURL=auth.js.map