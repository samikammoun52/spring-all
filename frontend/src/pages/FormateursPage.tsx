import React, { useEffect, useState } from 'react';
import { getFormateurs } from '../services/formateurService.ts';
import { Formateur } from '../types/Formateur.ts';

const FormateursPage: React.FC = () => {
  const [formateurs, setFormateurs] = useState<Formateur[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    getFormateurs()
      .then((res) => {
        const data = res.data;
        if (Array.isArray(data)) {
          setFormateurs(data);
        } else if (data && Array.isArray(data.content)) {
          setFormateurs(data.content);
        } else {
          setFormateurs([]);
          console.error('Unexpected API response format:', data);
        }
      })
      .catch((err) => {
        console.error('Error fetching formateurs:', err);
        setError('Erreur lors du chargement des formateurs');
        setFormateurs([]);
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
              <h5 className="mb-0">Les Formateurs</h5>
              <span className="badge bg-primary">{formateurs.length} formateurs</span>
            </div>
            <div className="card-body">
              {formateurs.length === 0 ? (
                <p className="text-muted mb-0">Aucun formateur disponible.</p>
              ) : (
                <div className="table-responsive">
                  <table className="table table-hover">
                    <thead>
                      <tr>
                        <th>Nom</th>
                        <th>Prénom</th>
                        <th>Email</th>
                        <th>Spécialité</th>
                      </tr>
                    </thead>
                    <tbody>
                      {formateurs.map((formateur) => (
                        <tr key={formateur.id}>
                          <td>{formateur.nom}</td>
                          <td>{formateur.prenom}</td>
                          <td>{formateur.email}</td>
                          <td><span className="badge bg-info">{formateur.specialite}</span></td>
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

export default FormateursPage;
