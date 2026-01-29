import React from 'react';
import { Link } from 'react-router-dom';

const NotFoundPage: React.FC = () => (
  <div className="min-vh-100 d-flex align-items-center justify-content-center bg-light">
    <div className="text-center">
      <h1 className="display-1 fw-bold text-primary">404</h1>
      <h2 className="mb-3">Page Non Trouvée</h2>
      <p className="text-muted mb-4">La page que vous recherchez n'existe pas ou a été déplacée.</p>
      <Link to="/" className="btn btn-primary">Retour à l'accueil</Link>
    </div>
  </div>
);

export default NotFoundPage;
