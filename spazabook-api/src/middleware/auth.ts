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
  // Check if user already exists
let owner = await prisma.owner.findUnique({
  where: {
    firebaseUid: decoded.uid
  }
});

// Create default owner profile
if (!owner) {
  owner = await prisma.owner.create({
    data: {
      firebaseUid: decoded.uid,
      email: decoded.email ?? "",
      name: decoded.name ?? null,
      profileImage: decoded.picture ?? null,
      shopName: null,
      language: 0
    }
  });
}

    // Temporary token (you can replace with JWT later)
    const token = googleUid;

    return res.json({
      token,
      ownerId: owner.id,
    });

  } catch (err) {
    console.error("GOOGLE_AUTH_ERROR:", err);
    return res.status(500).json({ error: "Google authentication failed" });
  }
});

export default router;
