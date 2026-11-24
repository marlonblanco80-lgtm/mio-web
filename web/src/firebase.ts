import { initializeApp } from 'firebase/app';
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
export const auth = getAuth(app);
export const googleProvider = new GoogleAuthProvider();
export const db = getFirestore(app);
