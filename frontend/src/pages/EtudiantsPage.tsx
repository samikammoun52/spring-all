import React, { useEffect, useState } from 'react';
import { getEtudiants } from '../services/etudiantService.ts';
import { Etudiant } from '../types/Etudiant.ts';

const EtudiantsPage: React.FC = () => {
  const [etudiants, setEtudiants] = useState<Etudiant[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    getEtudiants()
      .then((res) => {
        const data = res.data;
        if (Array.isArray(data)) {
          setEtudiants(data);
        } else if (data && Array.isArray(data.content)) {
          setEtudiants(data.content);
        } else {
          setEtudiants([]);
          console.error('Unexpected API response format:', data);
        }
      })
      .catch((err) => {
        console.error('Error fetching etudiants:', err);
        setError('Erreur lors du chargement des étudiants');
        setEtudiants([]);
      })
      .finally(() => setLoading(false));
  }, []);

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

  if (error) {
    return (
      <div className="container-fluid" style={{ paddingTop: '80px' }}>
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      </div>
    );
  }

  return (
    <div className="container-fluid" style={{ paddingTop: '80px' }}>
      <div className="row">
        <div className="col-12">
          <div className="card border-0 shadow-sm">
            <div className="card-header bg-white border-0 d-flex justify-content-between align-items-center">
              <h5 className="mb-0">Les Étudiants</h5>
              <span className="badge bg-primary">{etudiants.length} étudiants</span>
            </div>
            <div className="card-body">
              {etudiants.length === 0 ? (
                <p className="text-muted mb-0">Aucun étudiant disponible.</p>
              ) : (
                <div className="table-responsive">
                  <table className="table table-hover">
                    <thead>
                      <tr>
                        <th>Matricule</th>
                        <th>Nom</th>
                        <th>Prénom</th>
                        <th>Email</th>
                      </tr>
                    </thead>
                    <tbody>
                      {etudiants.map((etudiant) => (
                        <tr key={etudiant.id}>
                          <td><span className="badge bg-secondary">{etudiant.matricule}</span></td>
                          <td>{etudiant.nom}</td>
                          <td>{etudiant.prenom}</td>
                          <td>{etudiant.email}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default EtudiantsPage;
