import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth.ts';
import { isAdmin, isFormateur, isEtudiant } from '../types/User.ts';
import { getMesCours, getMesCoursFormateur } from '../services/courseService.ts';
import { getNotes } from '../services/noteService.ts';
import { getMesSeances } from '../services/planningService.ts';
import api from '../services/api.ts';

const DashboardPage: React.FC = () => {
  const { user, loading } = useAuth();

  // Student stats
  const [coursCount, setCoursCount] = useState<number>(0);
  const [notesCount, setNotesCount] = useState<number>(0);
  const [notesAvg, setNotesAvg] = useState<number | null>(null);
  const [seancesCount, setSeancesCount] = useState<number>(0);
  
  // Formateur stats
  const [formateurCoursCount, setFormateurCoursCount] = useState<number>(0);
  const [formateurSeancesCount, setFormateurSeancesCount] = useState<number>(0);

  useEffect(() => {
    if (user && isEtudiant(user)) {
      getMesCours().then(res => {
        const data = res.data;
        setCoursCount(Array.isArray(data) ? data.length : 0);
      });
      getNotes().then(res => {
        const data = res.data;
        if (Array.isArray(data)) {
          const notes = data.filter((n: any) => n.etudiant?.id === user.id);
          setNotesCount(notes.length);
          if (notes.length > 0) {
            const avg = notes.reduce((sum: number, n: any) => sum + n.valeur, 0) / notes.length;
            setNotesAvg(Number(avg.toFixed(2)));
          } else {
            setNotesAvg(null);
          }
        }
      });
      getMesSeances().then(res => {
        const data = res.data;
        if (Array.isArray(data)) {
          // Only future sessions
          const now = new Date();
          const upcoming = data.filter((s: any) => new Date(s.dateSeance) >= now);
          setSeancesCount(upcoming.length);
        }
      });
    }
    
    if (user && isFormateur(user)) {
      // Fetch formateur courses
      getMesCoursFormateur().then(res => {
        const data = res.data;
        if (Array.isArray(data)) {
          setFormateurCoursCount(data.length);
        }
      });
      
      // Fetch formateur seances
      api.get('/api/planning/formateur').then(res => {
        const data = res.data;
        if (Array.isArray(data)) {
          const now = new Date();
          const upcoming = data.filter((s: any) => new Date(s.dateSeance) >= now);
          setFormateurSeancesCount(upcoming.length);
        }
      }).catch(() => {
        setFormateurSeancesCount(0);
      });
    }
  }, [user]);

  if (loading) {
    return (
      <div className="d-flex justify-content-center align-items-center min-vh-100">
        <div className="spinner-border text-primary" role="status">
          <span className="visually-hidden">Chargement...</span>
        </div>
      </div>
    );
  }
  
  if (!user) return <div className="container mt-5"><div className="alert alert-warning">Non autorisé</div></div>;

  const getRoleLabel = () => {
    if (isAdmin(user)) return 'Administrateur';
    if (isFormateur(user)) return 'Formateur';
    return 'Étudiant';
  };

  const getRoleBadgeClass = () => {
    if (isAdmin(user)) return 'badge bg-danger';
    if (isFormateur(user)) return 'badge bg-info';
    return 'badge bg-success';
  };

  return (
    <div className="container-fluid" style={{ paddingTop: '80px' }}>
      <div className="row">
        <div className="col-12">
          {/* Welcome Header */}
          <div className="card mb-4 border-0 bg-primary text-white">
            <div className="card-body p-4">
              <h1 className="card-title h3 mb-1">Bonjour, {user.prenom} {user.nom}!</h1>
              <p className="card-text mb-0">
                <span className={getRoleBadgeClass()}>{getRoleLabel()}</span>
              </p>
            </div>
          </div>

          {/* Stats Cards */}
          <div className="row g-4 mb-4">
            {/* Etudiant Stats */}
            {isEtudiant(user) && (
              <>
                <div className="col-md-6 col-lg-3">
                  <div className="card h-100 border-0 shadow-sm">
                    <div className="card-body">
                      <h6 className="text-muted text-uppercase mb-2">Cours inscrits</h6>
                      <h2 className="mb-0">{coursCount}</h2>
                    </div>
                  </div>
                </div>
                <div className="col-md-6 col-lg-3">
                  <div className="card h-100 border-0 shadow-sm">
                    <div className="card-body">
                      <h6 className="text-muted text-uppercase mb-2">Notes reçues</h6>
                      <h2 className="mb-0">{notesCount}</h2>
                      <div className="mt-2 small text-muted">Moyenne : {notesAvg !== null ? notesAvg : '--'}</div>
                    </div>
                  </div>
                </div>
                <div className="col-md-6 col-lg-3">
                  <div className="card h-100 border-0 shadow-sm">
                    <div className="card-body">
                      <h6 className="text-muted text-uppercase mb-2">Séances à venir</h6>
                      <h2 className="mb-0">{seancesCount}</h2>
                    </div>
                  </div>
                </div>
              </>
            )}
            
            {/* Formateur Stats */}
            {isFormateur(user) && (
              <>
                <div className="col-md-6 col-lg-3">
                  <div className="card h-100 border-0 shadow-sm bg-info text-white">
                    <div className="card-body">
                      <h6 className="text-uppercase mb-2">Mes cours</h6>
                      <h2 className="mb-0">{formateurCoursCount}</h2>
                    </div>
                  </div>
                </div>
                <div className="col-md-6 col-lg-3">
                  <div className="card h-100 border-0 shadow-sm bg-primary text-white">
                    <div className="card-body">
                      <h6 className="text-uppercase mb-2">Séances à venir</h6>
                      <h2 className="mb-0">{formateurSeancesCount}</h2>
                    </div>
                  </div>
                </div>
              </>
            )}
            
            {/* Admin Stats */}
            {isAdmin(user) && (
              <>
                <div className="col-md-6 col-lg-3">
                  <div className="card h-100 border-0 shadow-sm">
                    <div className="card-body">
                      <h6 className="text-muted text-uppercase mb-2">Cours</h6>
                      <h2 className="mb-0">--</h2>
                    </div>
                  </div>
                </div>
                <div className="col-md-6 col-lg-3">
                  <div className="card h-100 border-0 shadow-sm">
                    <div className="card-body">
                      <h6 className="text-muted text-uppercase mb-2">Étudiants</h6>
                      <h2 className="mb-0">--</h2>
                    </div>
                  </div>
                </div>
                <div className="col-md-6 col-lg-3">
                  <div className="card h-100 border-0 shadow-sm">
                    <div className="card-body">
                      <h6 className="text-muted text-uppercase mb-2">Formateurs</h6>
                      <h2 className="mb-0">--</h2>
                    </div>
                  </div>
                </div>
                <div className="col-md-6 col-lg-3">
                  <div className="card h-100 border-0 shadow-sm">
                    <div className="card-body">
                      <h6 className="text-muted text-uppercase mb-2">Séances</h6>
                      <h2 className="mb-0">--</h2>
                    </div>
                  </div>
                </div>
              </>
            )}
          </div>

          {/* Quick Actions */}
          <div className="card border-0 shadow-sm">
            <div className="card-header bg-white border-0">
              <h5 className="mb-0">Actions Rapides</h5>
            </div>
            <div className="card-body">
              <div className="row g-3">
                <div className="col-6 col-md-4 col-lg-3">
                  <Link to="/courses" className="btn btn-outline-primary w-100 py-3">
                    Voir mes cours
                  </Link>
                </div>
                <div className="col-6 col-md-4 col-lg-3">
                  <Link to="/planning" className="btn btn-outline-primary w-100 py-3">
                    Mon planning
                  </Link>
                </div>
                {isEtudiant(user) && (
                  <div className="col-6 col-md-4 col-lg-3">
                    <Link to="/notes" className="btn btn-outline-primary w-100 py-3">
                      Mes notes
                    </Link>
                  </div>
                )}
                {isAdmin(user) && (
                  <div className="col-6 col-md-4 col-lg-3">
                    <Link to="/etudiants" className="btn btn-outline-primary w-100 py-3">
                      Liste étudiants
                    </Link>
                  </div>
                )}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default DashboardPage;
