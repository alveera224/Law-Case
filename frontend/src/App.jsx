import { Navigate, Route, Routes } from 'react-router-dom';
import Layout from './components/Layout';
import Dashboard from './pages/Dashboard';
import ClientsList from './pages/ClientsList';
import ClientForm from './pages/ClientForm';
import LawyersList from './pages/LawyersList';
import LawyerForm from './pages/LawyerForm';
import CasesList from './pages/CasesList';
import CaseForm from './pages/CaseForm';
import CaseDetails from './pages/CaseDetails';
import HearingsList from './pages/HearingsList';
import Login from './pages/Login';
import Signup from './pages/Signup';
import { AuthProvider, useAuth } from './api/AuthContext';

function ProtectedRoute({ children }) {
  const { isAuthenticated, loading } = useAuth();

  if (loading) {
    return (
      <div style={{ display: 'flex', height: '100vh', alignItems: 'center', justifyContent: 'center' }}>
        <div className="spinner"></div>
      </div>
    );
  }

  return isAuthenticated ? children : <Navigate to="/login" replace />;
}

function AppRoutes() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/signup" element={<Signup />} />
      <Route path="/" element={<ProtectedRoute><Layout /></ProtectedRoute>}>
        <Route index element={<Navigate to="/dashboard" replace />} />
        <Route path="dashboard" element={<Dashboard />} />
        <Route path="clients" element={<ClientsList />} />
        <Route path="clients/new" element={<ClientForm />} />
        <Route path="clients/edit/:id" element={<ClientForm />} />
        <Route path="lawyers" element={<LawyersList />} />
        <Route path="lawyers/new" element={<LawyerForm />} />
        <Route path="lawyers/edit/:id" element={<LawyerForm />} />
        <Route path="cases" element={<CasesList />} />
        <Route path="cases/new" element={<CaseForm />} />
        <Route path="cases/edit/:id" element={<CaseForm />} />
        <Route path="cases/:id" element={<CaseDetails />} />
        <Route path="hearings" element={<HearingsList />} />
      </Route>
    </Routes>
  );
}

function App() {
  return (
    <AuthProvider>
      <AppRoutes />
    </AuthProvider>
  );
}

export default App;
