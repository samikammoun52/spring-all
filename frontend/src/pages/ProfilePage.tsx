import React, { useEffect, useState } from 'react';
import { useAuth } from '../hooks/useAuth.ts';
import { getCurrentEtudiant } from '../services/etudiantService.ts';
import { getCurrentFormateur } from '../services/formateurService.ts';
import { isEtudiant, isFormateur } from '../types/User.ts';
import api from '../services/api.ts';

const ProfilePage: React.FC = () => {
  const { user } = useAuth();
  const [form, setForm] = useState<any>({ nom: '', prenom: '', email: '' });
  const [loading, setLoading] = useState(true);
  const [success, setSuccess] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (user) {
      const loadProfile = async () => {
        try {
          if (isEtudiant(user)) {
            const res = await getCurrentEtudiant();
            const data = res.data;
            setForm({ nom: data.nom, prenom: data.prenom, email: data.email, matricule: data.matricule });
          } else if (isFormateur(user)) {
            const res = await getCurrentFormateur();
            const data = res.data;
            setForm({ nom: data.nom, prenom: data.prenom, email: data.email, specialite: data.specialite });
          }
        } catch (err) {
          setError('Erreur lors du chargement du profil');
        } finally {
          setLoading(false);
        }
      };
      loadProfile();
    }
  }, [user]);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);
    try {
      if (!user) {
        setError('Utilisateur non connecté');
        return;
      }
      let response;
      if (isEtudiant(user)) {
        response = await api.put('/api/etudiants/me', form);
      } else if (isFormateur(user)) {
        response = await api.put('/api/formateurs/me', form);
      }
      
      // Check if email changed and update token
      if (response?.data?.emailChanged && response?.data?.token) {
        localStorage.setItem('token', response.data.token);
        setSuccess('Profil mis à jour avec succès. Votre session a été rafraîchie.');
        // Reload to update user context with new token
        window.location.reload();
      } else {
        setSuccess('Profil mis à jour avec succès');
      }
    } catch (err: any) {
      setError(err.response?.data?.error || 'Erreur lors de la mise à jour');
    }
  };

  if (loading) {
    return (
      <div className="container-fluid" style={{ paddingTop: '80px' }}>
        <div className="d-flex justify-content-center py-5">
          <div className="spinner-border text-primary" role="status">
            <span className="visually-hidden">Chargement...</span>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="container-fluid" style={{ paddingTop: '80px' }}>
      <div className="row justify-content-center">
        <div className="col-md-6 col-lg-5">
          <div className="card border-0 shadow-sm">
            <div className="card-header bg-white border-0">
              <h5 className="mb-0">Mon Profil</h5>
            </div>
            <div className="card-body">
              {error && (
                <div className="alert alert-danger alert-dismissible fade show" role="alert">
                  {error}
                  <button type="button" className="btn-close" onClick={() => setError(null)}></button>
                </div>
              )}
              {success && (
                <div className="alert alert-success alert-dismissible fade show" role="alert">
                  {success}
                  <button type="button" className="btn-close" onClick={() => setSuccess(null)}></button>
                </div>
              )}
              <form onSubmit={handleSubmit}>
                <div className="mb-3">
                  <label className="form-label">Nom</label>
                  <input
                    type="text"
                    className="form-control"
                    name="nom"
                    value={form.nom}
                    onChange={handleChange}
                    required
                  />
                </div>
                <div className="mb-3">
                  <label className="form-label">Prénom</label>
                  <input
                    type="text"
                    className="form-control"
                    name="prenom"
                    value={form.prenom}
                    onChange={handleChange}
                    required
                  />
                </div>
                <div className="mb-3">
                  <label className="form-label">Email</label>
                  <input
                    type="email"
                    className="form-control"
                    name="email"
                    value={form.email}
                    onChange={handleChange}
                    required
                  />
                </div>
                {isEtudiant(user) && (
                  <div className="mb-3">
                    <label className="form-label">Matricule</label>
                    <input
                      type="text"
                      className="form-control"
                      name="matricule"
                      value={form.matricule || ''}
                      onChange={handleChange}
                      required
                    />
                  </div>
                )}
                {isFormateur(user) && (
                  <div className="mb-3">
                    <label className="form-label">Spécialité</label>
                    <input
                      type="text"
                      className="form-control"
                      name="specialite"
                      value={form.specialite || ''}
                      onChange={handleChange}
                      required
                    />
                  </div>
                )}
                <button type="submit" className="btn btn-primary w-100">
                  Mettre à jour
                </button>
              </form>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ProfilePage;
