import React from 'react';
import { Link } from 'react-router-dom';

const HomePage: React.FC = () => (
  <div className="main-content" style={{marginLeft: 0, display: 'flex', alignItems: 'center', justifyContent: 'center', minHeight: '100vh'}}>
    <div className="modern-card" style={{maxWidth: 720, width: '100%', textAlign: 'center'}}>
      <div style={{fontSize: '3.5rem', marginBottom: '1rem'}}>🎓</div>
      <h1 className="page-title">Centre Formation</h1>
      <p className="lead" style={{marginBottom: '2rem'}}>
        Votre plateforme moderne de gestion des formations pour étudiants et formateurs.
      </p>
      <hr />
      <div style={{textAlign: 'left', marginTop: '2rem'}}>
        <h4>✨ Ce que vous pouvez faire</h4>
        <ul>
          <li>📚 Accédez à vos cours et ressources pédagogiques</li>
          <li>📝 Consultez vos notes et suivez votre progression</li>
          <li>📅 Visualisez votre emploi du temps en temps réel</li>
          <li>👥 Découvrez vos formateurs et camarades</li>
        </ul>
        <h4 style={{marginTop: '2rem'}}>🔐 Comment se connecter</h4>
        <ol>
          <li>Cliquez sur <strong>"Se connecter"</strong> ci-dessous</li>
          <li>Entrez vos identifiants (nom d'utilisateur et mot de passe)</li>
          <li>Accédez à votre tableau de bord personnalisé</li>
        </ol>
      </div>
      <Link to="/login" className="btn btn-primary btn-lg" style={{marginTop: '2rem'}}>
        🚀 Se connecter
      </Link>
    </div>
  </div>
);

export default HomePage;
