import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import Navbar from './components/Navbar.tsx';
import LoginPage from './pages/LoginPage.tsx';
import DashboardPage from './pages/DashboardPage.tsx';
import CoursesPage from './pages/CoursesPage.tsx';
import CourseDetailPage from './pages/CourseDetailPage.tsx';
import InscriptionCoursPage from './pages/InscriptionCoursPage.tsx';
import NotesPage from './pages/NotesPage.tsx';
import PlanningPage from './pages/PlanningPage.tsx';
import EtudiantsPage from './pages/EtudiantsPage.tsx';
import FormateursPage from './pages/FormateursPage.tsx';
import NotFoundPage from './pages/NotFoundPage.tsx';
import ProfilePage from './pages/ProfilePage.tsx';
import { useAuth } from './hooks/useAuth.ts';
import { isAdmin, isFormateur, isEtudiant } from './types/User.ts';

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
              <Route path="/etudiant/inscription" element={<InscriptionCoursPage />} />
            )}
            
            {/* Admin only routes */}
            {isAdmin(user) && (
              <>
                <Route path="/etudiants" element={<EtudiantsPage />} />
                <Route path="/formateurs" element={<FormateursPage />} />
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
