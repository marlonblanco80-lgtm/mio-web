import React from 'react';
import { Wallet } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export const LoginSplashPage: React.FC = () => {
  const { signInWithGoogle, authError } = useAuth();

  return (
    <div
      className="app-shell"
      style={{
        justifyContent: 'center',
        alignItems: 'center',
        padding: 28,
        textAlign: 'center',
      }}
    >
      <div
        className="splash-animate"
        style={{
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center',
          gap: 16,
          maxWidth: 360,
          width: '100%',
        }}
      >
        <div
          style={{
            width: 92,
            height: 92,
            borderRadius: 24,
            background: 'var(--verde)',
            color: '#FFFFFF',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            boxShadow: '0 10px 24px rgba(46, 125, 50, 0.25)',
          }}
        >
          <Wallet size={48} />
        </div>

        <h1 style={{ fontSize: '2rem', fontWeight: 700, color: 'var(--verde-oscuro)' }}>
          Mi Cuentas
        </h1>

        <p style={{ color: 'var(--texto-secundario)', fontSize: '0.98rem', lineHeight: 1.5 }}>
          ¡Bienvenido! Controlá tus deudas y préstamos en colones (₡) desde cualquier lugar.
        </p>

        <div style={{ width: '100%', marginTop: 12 }}>
          <button
            className="btn btn-primary btn-full"
            onClick={signInWithGoogle}
            style={{ padding: '14px 20px', fontSize: '1rem' }}
          >
            <svg width="20" height="20" viewBox="0 0 48 48" aria-hidden="true">
              <path
                fill="#FFC107"
                d="M43.611 20.083H42V20H24v8h11.303c-1.649 4.657-6.08 8-11.303 8-6.627 0-12-5.373-12-12s5.373-12 12-12c3.059 0 5.842 1.154 7.961 3.039l5.657-5.657C34.046 6.053 29.268 4 24 4 12.955 4 4 12.955 4 24s8.955 20 20 20 20-8.955 20-20c0-1.341-.138-2.65-.389-3.917z"
              />
              <path
                fill="#FF3D00"
                d="M6.306 14.691l6.571 4.819C14.655 15.108 18.961 12 24 12c3.059 0 5.842 1.154 7.961 3.039l5.657-5.657C34.046 6.053 29.268 4 24 4 16.318 4 9.656 8.337 6.306 14.691z"
              />
              <path
                fill="#4CAF50"
                d="M24 44c5.166 0 9.86-1.977 13.409-5.192l-6.19-5.238A11.91 11.91 0 0 1 24 36c-5.202 0-9.619-3.317-11.283-7.946l-6.522 5.025C9.505 39.556 16.227 44 24 44z"
              />
              <path
                fill="#1976D2"
                d="M43.611 20.083H42V20H24v8h11.303a12.04 12.04 0 0 1-4.087 5.571l.003-.002 6.19 5.238C36.971 39.205 44 34 44 24c0-1.341-.138-2.65-.389-3.917z"
              />
            </svg>
            Continuar con Google
          </button>
        </div>

        {authError && (
          <p style={{ color: 'var(--rojo-deuda)', fontSize: '0.85rem' }}>{authError}</p>
        )}

        <p style={{ color: 'var(--texto-secundario)', fontSize: '0.78rem', marginTop: 8 }}>
          Tus deudas, préstamos e historial se guardan de forma privada en tu cuenta de Google.
        </p>
      </div>
    </div>
  );
};
