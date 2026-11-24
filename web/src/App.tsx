import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { LoginSplashPage } from './pages/LoginSplashPage';
import { HomePage } from './pages/HomePage';
import { CuentaListPage } from './pages/CuentaListPage';
import { HistorialPage } from './pages/HistorialPage';
import { CuentaFormPage } from './pages/CuentaFormPage';
import { CuentaDetailPage } from './pages/CuentaDetailPage';
import { MovimientoFormPage } from './pages/MovimientoFormPage';

const AppRoutes: React.FC = () => {
  const { user, loading } = useAuth();

  if (loading) {
    return (
      <div className="app-shell" style={{ justifyContent: 'center', alignItems: 'center' }}>
        <p style={{ color: 'var(--texto-secundario)' }}>Cargando Mi Cuentas...</p>
      </div>
    );
  }

  if (!user) {
    return <LoginSplashPage />;
  }

  return (
    <Routes>
      <Route path="/" element={<HomePage />} />

      <Route path="/deudas" element={<CuentaListPage tipo="debts" />} />
      <Route path="/deudas/nuevo" element={<CuentaFormPage tipo="debts" />} />
      <Route path="/deudas/:id" element={<CuentaDetailPage tipo="debts" />} />
      <Route path="/deudas/:id/editar" element={<CuentaFormPage tipo="debts" />} />
      <Route path="/deudas/:id/movimiento" element={<MovimientoFormPage tipo="debts" />} />
      <Route path="/historial-deudas" element={<HistorialPage tipo="debts" />} />

      <Route path="/prestamos" element={<CuentaListPage tipo="loans" />} />
      <Route path="/prestamos/nuevo" element={<CuentaFormPage tipo="loans" />} />
      <Route path="/prestamos/:id" element={<CuentaDetailPage tipo="loans" />} />
      <Route path="/prestamos/:id/editar" element={<CuentaFormPage tipo="loans" />} />
      <Route path="/prestamos/:id/movimiento" element={<MovimientoFormPage tipo="loans" />} />
      <Route path="/historial-prestamos" element={<HistorialPage tipo="loans" />} />

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
};

export const App: React.FC = () => (
  <AuthProvider>
    <BrowserRouter>
      <AppRoutes />
    </BrowserRouter>
  </AuthProvider>
);

export default App;
