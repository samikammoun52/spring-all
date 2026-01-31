import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { login } from '../services/authService';

const LoginPage: React.FC = () => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const response = await login(username, password);
      const { token, roles } = response.data;
      
      localStorage.setItem('token', token);
      
      if (roles.includes('ROLE_ADMIN')) {
        navigate('/admin/dashboard');
      } else if (roles.includes('ROLE_FORMATEUR')) {
        navigate('/formateur/dashboard');
      } else if (roles.includes('ROLE_ETUDIANT')) {
        navigate('/etudiant/dashboard');
      } else {
        navigate('/dashboard');
      }
      
      window.location.reload();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Identifiants incorrects');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-vh-100 d-flex align-items-center justify-content-center bg-light">
      <div className="container">
        <div className="row justify-content-center">
          <div className="col-md-6 col-lg-5">
            <div className="card shadow-lg border-0">
              <div className="card-body p-5">
                <div className="text-center mb-4">
                  <h2 className="fw-bold text-primary">Centre Formation</h2>
                  <p className="text-muted">Connectez-vous à votre espace</p>
                </div>
                
                <form onSubmit={handleSubmit}>
                  <div className="mb-3">
                    <label htmlFor="username" className="form-label">Email</label>
                    <input
                      id="username"
                      type="text"
                      className="form-control form-control-lg"
                      placeholder="votre@email.com"
                      value={username}
                      onChange={(e) => setUsername(e.target.value)}
                      required
                      disabled={loading}
                    />
                  </div>
                  
                  <div className="mb-4">
                    <label htmlFor="password" className="form-label">Mot de passe</label>
                    <input
                      id="password"
                      type="password"
                      className="form-control form-control-lg"
                      placeholder="••••••••"
                      value={password}
                      onChange={(e) => setPassword(e.target.value)}
                      required
                      disabled={loading}
                    />
                  </div>
                  
                  <button 
                    type="submit" 
                    className="btn btn-primary btn-lg w-100" 
                    disabled={loading}
                  >
                    {loading ? (
                      <>
                        <span className="spinner-border spinner-border-sm me-2" role="status"></span>
                        Connexion...
                      </>
                    ) : 'Se connecter'}
                  </button>
                </form>
                
                {error && (
                  <div className="alert alert-danger mt-4 mb-0" role="alert">
                    {error}
                  </div>
                )}
                
                <div className="mt-4 text-center">
                  <p className="text-muted mb-2">Utilisez les identifiants suivants pour tester :</p>
                  <p><strong>Formateur:</strong> marie.lefebvre@centre.fr / formateur123</p>
                  <p><strong>Étudiant:</strong> jean.dupont@email.com / etudiant123</p>
                  <p><strong>Admin:</strong> admin@centre.fr / admin123</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default LoginPage;
