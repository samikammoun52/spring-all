import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import Navbar from './components/Navbar';
import LoginPage from './pages/LoginPage';
import DashboardPage from './pages/DashboardPage';
import CoursesPage from './pages/CoursesPage';
import CourseDetailPage from './pages/CourseDetailPage';
import InscriptionCoursPage from './pages/InscriptionCoursPage';
import NotesPage from './pages/NotesPage';
import PlanningPage from './pages/PlanningPage';
import EtudiantsPage from './pages/EtudiantsPage';
import FormateursPage from './pages/FormateursPage';
import NotFoundPage from './pages/NotFoundPage';
import ProfilePage from './pages/ProfilePage';
import MesPaymentsPage from './pages/MesPaymentsPage';
import AdminPaymentsPage from './pages/AdminPaymentsPage';
import { useAuth } from './hooks/useAuth';
import { isAdmin, isFormateur, isEtudiant } from './types/User';

function App() {
  const { user, loading } = useAuth();
  
  if (loading) {
    return (
      <div className="d-flex justify-content-center align-items-center min-vh-100">
        <div className="spinner-border text-primary" role="status">
          <span className="visually-hidden">Chargement...</span>
        </div>
      </div>
    );
  }

  const getHomeRedirect = () => {
    if (!user) return <Navigate to="/login" />;
    if (isAdmin(user)) return <Navigate to="/admin/dashboard" />;
    if (isFormateur(user)) return <Navigate to="/formateur/dashboard" />;
    return <Navigate to="/etudiant/dashboard" />;
  };

  return (
    <Router>
      {user && <Navbar />}
      <Routes>
        {/* Public routes */}
        <Route path="/" element={getHomeRedirect()} />
        <Route path="/login" element={user ? getHomeRedirect() : <LoginPage />} />
        
        {/* Protected routes */}
        {user && (
          <>
            {/* Dashboard routes per role */}
            <Route path="/admin/dashboard" element={isAdmin(user) ? <DashboardPage /> : <Navigate to="/" />} />
            <Route path="/formateur/dashboard" element={isFormateur(user) ? <DashboardPage /> : <Navigate to="/" />} />
            <Route path="/etudiant/dashboard" element={isEtudiant(user) ? <DashboardPage /> : <Navigate to="/" />} />
            <Route path="/dashboard" element={<Navigate to="/" />} />
            
            {/* Common routes */}
            <Route path="/courses" element={<CoursesPage />} />
            <Route path="/courses/:id" element={<CourseDetailPage />} />
            <Route path="/notes" element={<NotesPage />} />
            <Route path="/planning" element={<PlanningPage />} />
            <Route path="/profile" element={<ProfilePage />} />
            
            {/* Etudiant routes */}
            {isEtudiant(user) && (
              <>
                <Route path="/etudiant/inscription" element={<InscriptionCoursPage />} />
                <Route path="/etudiant/payments" element={<MesPaymentsPage />} />
              </>
            )}
            
            {/* Admin only routes */}
            {isAdmin(user) && (
              <>
                <Route path="/etudiants" element={<EtudiantsPage />} />
                <Route path="/formateurs" element={<FormateursPage />} />
                <Route path="/admin/payments" element={<AdminPaymentsPage />} />
              </>
            )}
          </>
        )}
        
        {/* Catch all */}
        <Route path="*" element={user ? <NotFoundPage /> : <Navigate to="/login" />} />
      </Routes>
    </Router>
  );
}

export default App;
