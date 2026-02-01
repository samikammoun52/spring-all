import React, { useEffect, useState } from 'react';
import { getSalles, createSalle, updateSalle, deleteSalle } from '../../services/salleService';
import { Salle } from '../../types/Salle';

interface SalleFormData {
  numero: string;
  nom: string;
  capacite: number;
  equipements: string;
  estDisponible: boolean;
}

const AdminSallesPage: React.FC = () => {
  const [salles, setSalles] = useState<Salle[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  
  const [showModal, setShowModal] = useState(false);
  const [editingSalle, setEditingSalle] = useState<Salle | null>(null);
  const [formData, setFormData] = useState<SalleFormData>({
    numero: '',
    nom: '',
    capacite: 0,
    equipements: '',
    estDisponible: true
  });
  const [formErrors, setFormErrors] = useState<Record<string, string>>({});
  const [submitting, setSubmitting] = useState(false);
  const [searchTerm, setSearchTerm] = useState('');
  const [expandedSalle, setExpandedSalle] = useState<number | null>(null);

  const fetchSalles = async () => {
    try {
      setLoading(true);
      const res = await getSalles();
      const data = res.data;
      if (Array.isArray(data)) {
        setSalles(data);
      } else if (data && Array.isArray(data.content)) {
        setSalles(data.content);
      } else {
        setSalles([]);
      }
    } catch (err: any) {
      setError('Erreur lors du chargement des salles');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchSalles();
  }, []);

  const filteredSalles = salles.filter(s => {
    if (!searchTerm.trim()) return true;
    const searchLower = searchTerm.toLowerCase();
    return (
      (s.numero && s.numero.toLowerCase().includes(searchLower)) ||
      (s.nom && s.nom.toLowerCase().includes(searchLower)) ||
      (s.equipements && s.equipements.toLowerCase().includes(searchLower))
    );
  });

  const openCreateModal = () => {
    setEditingSalle(null);
    setFormData({ numero: '', nom: '', capacite: 0, equipements: '', estDisponible: true });
    setFormErrors({});
    setShowModal(true);
  };

  const openEditModal = (salle: Salle) => {
    setEditingSalle(salle);
    setFormData({
      numero: salle.numero,
      nom: salle.nom,
      capacite: salle.capacite,
      equipements: salle.equipements,
      estDisponible: salle.estDisponible
    });
    setFormErrors({});
    setShowModal(true);
  };

  const closeModal = () => {
    setShowModal(false);
    setFormErrors({});
  };

  const validateForm = () => {
    const errors: Record<string, string> = {};

    if (!formData.numero.trim()) errors.numero = 'Le numéro est requis';
    if (!formData.nom.trim()) errors.nom = 'Le nom est requis';
    if (formData.capacite <= 0) errors.capacite = 'La capacité doit être supérieure à 0';

    setFormErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    if (!validateForm()) return;

    setSubmitting(true);
    try {
      if (editingSalle) {
        await updateSalle(editingSalle.id, formData);
        setSuccess('Salle modifiée avec succès');
      } else {
        await createSalle(formData);
        setSuccess('Salle créée avec succès');
      }
      closeModal();
      fetchSalles();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Erreur lors de l\'opération');
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Êtes-vous sûr de vouloir supprimer cette salle ?')) return;

    try {
      await deleteSalle(id);
      setSuccess('Salle supprimée avec succès');
      fetchSalles();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Erreur lors de la suppression');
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
      <div className="row mb-4">
        <div className="col-md-6">
          <h2><i className="bi bi-door-closed me-2"></i>Gestion des Salles</h2>
        </div>
        <div className="col-md-6 text-end">
          <button className="btn btn-primary" onClick={openCreateModal}>
            <i className="bi bi-plus me-2"></i>Ajouter une Salle
          </button>
        </div>
      </div>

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

      <div className="card">
        <div className="card-header">
          <input
            type="text"
            className="form-control"
            placeholder="Rechercher par numéro, nom ou équipements..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
          />
        </div>
        <div className="card-body">
          <div className="table-responsive">
            <table className="table table-hover">
              <thead className="table-dark">
                <tr>
                  <th>Numéro</th>
                  <th>Nom</th>
                  <th>Capacité</th>
                  <th>Équipements</th>
                  <th>Disponible</th>
                  <th>Séances</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filteredSalles.map((salle) => (
                  <React.Fragment key={salle.id}>
                    <tr>
                      <td><strong>{salle.numero}</strong></td>
                      <td>{salle.nom}</td>
                      <td><span className="badge bg-primary">{salle.capacite} places</span></td>
                      <td>{salle.equipements}</td>
                      <td>
                        <span className={`badge ${salle.estDisponible ? 'bg-success' : 'bg-danger'}`}>
                          {salle.estDisponible ? 'Disponible' : 'Non disponible'}
                        </span>
                      </td>
                      <td>
                        <button 
                          className="btn btn-sm btn-info"
                          onClick={() => setExpandedSalle(expandedSalle === salle.id ? null : salle.id)}
                          title="Voir les séances"
                        >
                          <i className="bi bi-calendar-event me-1"></i>
                          {salle.seances.length} séance{salle.seances.length > 1 ? 's' : ''}
                        </button>
                      </td>
                      <td>
                        <button
                          className="btn btn-sm btn-outline-primary me-1"
                          onClick={() => openEditModal(salle)}
                          title="Modifier"
                        >
                          <i className="bi bi-pencil"></i>
                        </button>
                        <button
                          className="btn btn-sm btn-outline-danger"
                          onClick={() => handleDelete(salle.id)}
                          title="Supprimer"
                        >
                          <i className="bi bi-trash"></i>
                        </button>
                      </td>
                    </tr>
                    {expandedSalle === salle.id && salle.seances.length > 0 && (
                      <tr>
                        <td colSpan={7}>
                          <div className="p-3 bg-light">
                            <h6 className="mb-3"><i className="bi bi-calendar3 me-2"></i>Séances planifiées dans cette salle:</h6>
                            <div className="table-responsive">
                              <table className="table table-sm table-bordered">
                                <thead className="table-light">
                                  <tr>
                                    <th>Date</th>
                                    <th>Jour</th>
                                    <th>Heure</th>
                                    <th>Type</th>
                                    <th>Description</th>
                                    <th>Statut</th>
                                  </tr>
                                </thead>
                                <tbody>
                                  {salle.seances.map((seance) => (
                                    <tr key={seance.id}>
                                      <td>{new Date(seance.dateSeance).toLocaleDateString('fr-FR')}</td>
                                      <td>{seance.jourSemaineFrancais}</td>
                                      <td>{seance.heureDebut} - {seance.heureFin}</td>
                                      <td><span className="badge bg-secondary">{seance.typeSeance}</span></td>
                                      <td>{seance.description}</td>
                                      <td>
                                        <span className={`badge ${seance.estConfirme ? 'bg-success' : 'bg-warning'}`}>
                                          {seance.estConfirme ? 'Confirmée' : 'En attente'}
                                        </span>
                                      </td>
                                    </tr>
                                  ))}
                                </tbody>
                              </table>
                            </div>
                          </div>
                        </td>
                      </tr>
                    )}
                    {expandedSalle === salle.id && salle.seances.length === 0 && (
                      <tr>
                        <td colSpan={7}>
                          <div className="p-3 bg-light text-center text-muted">
                            <i className="bi bi-calendar-x me-2"></i>Aucune séance planifiée dans cette salle
                          </div>
                        </td>
                      </tr>
                    )}
                  </React.Fragment>
                ))}
                {filteredSalles.length === 0 && (
                  <tr>
                    <td colSpan={7} className="text-center text-muted py-4">
                      Aucune salle trouvée
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>
      </div>

      {showModal && (
        <div className="modal d-block" style={{ backgroundColor: 'rgba(0, 0, 0, 0.5)' }}>
          <div className="modal-dialog">
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title">
                  {editingSalle ? 'Modifier une Salle' : 'Ajouter une Salle'}
                </h5>
                <button type="button" className="btn-close" onClick={closeModal}></button>
              </div>
              <form onSubmit={handleSubmit}>
                <div className="modal-body">
                  <div className="mb-3">
                    <label className="form-label">Numéro *</label>
                    <input
                      type="text"
                      className={`form-control ${formErrors.numero ? 'is-invalid' : ''}`}
                      value={formData.numero}
                      onChange={(e) => setFormData({ ...formData, numero: e.target.value })}
                    />
                    {formErrors.numero && (
                      <div className="invalid-feedback d-block">{formErrors.numero}</div>
                    )}
                  </div>

                  <div className="mb-3">
                    <label className="form-label">Nom *</label>
                    <input
                      type="text"
                      className={`form-control ${formErrors.nom ? 'is-invalid' : ''}`}
                      value={formData.nom}
                      onChange={(e) => setFormData({ ...formData, nom: e.target.value })}
                      placeholder="ex: Amphithéâtre 101"
                    />
                    {formErrors.nom && (
                      <div className="invalid-feedback d-block">{formErrors.nom}</div>
                    )}
                  </div>

                  <div className="mb-3">
                    <label className="form-label">Capacité *</label>
                    <input
                      type="number"
                      className={`form-control ${formErrors.capacite ? 'is-invalid' : ''}`}
                      value={formData.capacite}
                      onChange={(e) => setFormData({ ...formData, capacite: parseInt(e.target.value) || 0 })}
                    />
                    {formErrors.capacite && (
                      <div className="invalid-feedback d-block">{formErrors.capacite}</div>
                    )}
                  </div>

                  <div className="mb-3">
                    <label className="form-label">Équipements</label>
                    <textarea
                      className="form-control"
                      rows={3}
                      value={formData.equipements}
                      onChange={(e) => setFormData({ ...formData, equipements: e.target.value })}
                      placeholder="ex: Video projecteur, Tableau blanc, Sonorisation"
                    />
                  </div>

                  <div className="form-check">
                    <input
                      type="checkbox"
                      className="form-check-input"
                      id="disponible"
                      checked={formData.estDisponible}
                      onChange={(e) => setFormData({ ...formData, estDisponible: e.target.checked })}
                    />
                    <label className="form-check-label" htmlFor="disponible">
                      Salle disponible
                    </label>
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-secondary" onClick={closeModal}>
                    Annuler
                  </button>
                  <button type="submit" className="btn btn-primary" disabled={submitting}>
                    {submitting ? 'En cours...' : editingSalle ? 'Modifier' : 'Créer'}
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default AdminSallesPage;
