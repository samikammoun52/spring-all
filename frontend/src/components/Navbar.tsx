import React from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { isAdmin, isFormateur, isEtudiant } from '../types/User';

const Navbar: React.FC = () => {
  const { user } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();
  
  if (!user) return null;

  const handleLogout = () => {
    localStorage.removeItem('token');
    navigate('/login');
    window.location.reload();
  };

  const isActive = (path: string) => location.pathname === path || location.pathname.startsWith(path + '/');

  const getRoleLabel = () => {
    if (isAdmin(user)) return 'Administrateur';
    if (isFormateur(user)) return 'Formateur';
    if (isEtudiant(user)) return 'Étudiant';
    return 'Utilisateur';
  };

  const getRoleBadgeClass = () => {
    if (isAdmin(user)) return 'badge bg-danger';
    if (isFormateur(user)) return 'badge bg-info';
    if (isEtudiant(user)) return 'badge bg-success';
    return 'badge bg-secondary';
  };

  const getDashboardPath = () => {
    if (isAdmin(user)) return '/admin/dashboard';
    if (isFormateur(user)) return '/formateur/dashboard';
    return '/etudiant/dashboard';
  };

  return (
    <nav className="navbar navbar-expand-lg navbar-dark bg-dark fixed-top">
      <div className="container-fluid">
        <Link className="navbar-brand fw-bold" to={getDashboardPath()}>
          Centre Formation
        </Link>
        
        <button className="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
          <span className="navbar-toggler-icon"></span>
        </button>
        
        <div className="collapse navbar-collapse" id="navbarNav">
          <ul className="navbar-nav me-auto">
            <li className="nav-item">
              <Link className={`nav-link ${isActive(getDashboardPath()) ? 'active' : ''}`} to={getDashboardPath()}>
                Dashboard
              </Link>
            </li>
            {(isEtudiant(user) || isFormateur(user) ) && (
            <li className="nav-item">
              <Link className={`nav-link ${isActive('/courses') ? 'active' : ''}`} to="/courses">
                Mes Cours
              </Link>
            </li>
            )}
            {isEtudiant(user) && (
              <li className="nav-item">
                <Link className={`nav-link ${isActive('/etudiant/inscription') ? 'active' : ''}`} to="/etudiant/inscription">
                  S'inscrire
                </Link>
              </li>
            )}
            {isEtudiant(user) && (
              <li className="nav-item">
                <Link className={`nav-link ${isActive('/etudiant/payments') ? 'active' : ''}`} to="/etudiant/payments">
                  <i className="bi bi-credit-card me-1"></i>
                  Mes Paiements
                </Link>
              </li>
            )}
            {(isEtudiant(user) ) && (
              <li className="nav-item">
                <Link className={`nav-link ${isActive('/notes') ? 'active' : ''}`} to="/notes">
                  Notes
                </Link>
              </li>
            )}
            {(isEtudiant(user) || isFormateur(user) ) && (
            <li className="nav-item">
              <Link className={`nav-link ${isActive('/planning') ? 'active' : ''}`} to="/planning">
                Planning
              </Link>
            </li>)}
            {isAdmin(user) && (
              <>
                <li className="nav-item">
                  <Link className={`nav-link ${isActive('/admin/etudiants') ? 'active' : ''}`} to="/admin/etudiants">
                    <i className="bi bi-people me-1"></i>
                    Étudiants
                  </Link>
                </li>
                <li className="nav-item">
                  <Link className={`nav-link ${isActive('/admin/formateurs') ? 'active' : ''}`} to="/admin/formateurs">
                    <i className="bi bi-person-badge me-1"></i>
                    Formateurs
                  </Link>
                </li>
                <li className="nav-item">
                  <Link className={`nav-link ${isActive('/admin/courses') ? 'active' : ''}`} to="/admin/courses">
                    <i className="bi bi-book me-1"></i>
                    Cours
                  </Link>
                </li>
                <li className="nav-item">
                  <Link className={`nav-link ${isActive('/admin/planning') ? 'active' : ''}`} to="/admin/planning">
                    <i className="bi bi-calendar3 me-1"></i>
                    Planning
                  </Link>
                </li>
                <li className="nav-item">
                  <Link className={`nav-link ${isActive('/admin/notes') ? 'active' : ''}`} to="/admin/notes">
                    <i className="bi bi-file-text me-1"></i>
                    Notes
                  </Link>
                </li>
                <li className="nav-item">
                  <Link className={`nav-link ${isActive('/admin/inscriptions') ? 'active' : ''}`} to="/admin/inscriptions">
                    <i className="bi bi-list-check me-1"></i>
                    Inscriptions
                  </Link>
                </li>
                <li className="nav-item">
                  <Link className={`nav-link ${isActive('/admin/salles') ? 'active' : ''}`} to="/admin/salles">
                    <i className="bi bi-door-closed me-1"></i>
                    Salles
                  </Link>
                </li>
                <li className="nav-item">
                  <Link className={`nav-link ${isActive('/admin/payments') ? 'active' : ''}`} to="/admin/payments">
                    <i className="bi bi-wallet2 me-1"></i>
                    Paiements
                  </Link>
                </li>
              </>
            )}
          </ul>
          
          <div className="d-flex align-items-center">
            <Link to="/profile" className="btn btn-outline-info btn-sm me-2">
              Mon Profil
            </Link>
            <span className="text-light me-2">{user.prenom} {user.nom}</span>
            <span className={`${getRoleBadgeClass()} me-3`}>{getRoleLabel()}</span>
            <button className="btn btn-outline-light btn-sm" onClick={handleLogout}>
              Déconnexion
            </button>
          </div>
        </div>
      </div>
    </nav>
  );
};

export default Navbar;
