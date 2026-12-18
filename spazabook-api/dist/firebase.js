import { initializeApp, cert } from "firebase-admin/app";
import { getAuth } from "firebase-admin/auth";
// Build service account object from environment variables
const serviceAccount = {
    projectId: process.env.FIREBASE_PROJECT_ID,
    clientEmail: process.env.FIREBASE_CLIENT_EMAIL,
    privateKey: process.env.FIREBASE_PRIVATE_KEY,
};
// Initialize Firebase Admin
initializeApp({
    credential: cert(serviceAccount),
});
// Export auth instance
export const auth = getAuth();
//# sourceMappingURL=firebase.js.map