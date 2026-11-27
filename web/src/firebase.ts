import { initializeApp } from 'firebase/app';
import { initializeAppCheck, ReCaptchaEnterpriseProvider } from 'firebase/app-check';
import { getAuth, GoogleAuthProvider } from 'firebase/auth';
import { getFirestore } from 'firebase/firestore';

const firebaseConfig = {
  apiKey: 'AIzaSyBL66sUm_NaowiYBDQJoAkR3HlJ8wbeiQ8',
  authDomain: 'micuentas-cr-2026.firebaseapp.com',
  projectId: 'micuentas-cr-2026',
  storageBucket: 'micuentas-cr-2026.firebasestorage.app',
  messagingSenderId: '314306530879',
  appId: '1:314306530879:web:19d4930bf6fa137d0ef28a',
};

export const app = initializeApp(firebaseConfig);

initializeAppCheck(app, {
  provider: new ReCaptchaEnterpriseProvider('6LcqIjUuAAAAAG6h7dfUS6_1vFxSlntRC54L4YEx'),
  isTokenAutoRefreshEnabled: true,
});

export const auth = getAuth(app);
export const googleProvider = new GoogleAuthProvider();
export const db = getFirestore(app);
