import React, { useEffect, useState } from 'react';
import { getEtudiants, createEtudiant, updateEtudiant, deleteEtudiant } from '../../services/etudiantService';
import { Etudiant } from '../../types/Etudiant';

interface EtudiantFormData {
  matricule: string;
  nom: string;
  prenom: string;
  email: string;
  password?: string;
}

const AdminEtudiantsPage: React.FC = () => {
  const [etudiants, setEtudiants] = useState<Etudiant[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  
  // Modal state
  const [showModal, setShowModal] = useState(false);
  const [editingEtudiant, setEditingEtudiant] = useState<Etudiant | null>(null);
  const [formData, setFormData] = useState<EtudiantFormData>({
    matricule: '',
    nom: '',
    prenom: '',
    email: '',
    password: ''
  });
  const [formErrors, setFormErrors] = useState<Record<string, string>>({});
  const [submitting, setSubmitting] = useState(false);

  // Search & filter
  const [searchTerm, setSearchTerm] = useState('');

  const fetchEtudiants = async () => {
    try {
      setLoading(true);
      const res = await getEtudiants();
      const data = res.data;
      if (Array.isArray(data)) {
        setEtudiants(data);
      } else if (data && Array.isArray(data.content)) {
        setEtudiants(data.content);
      } else {
        setEtudiants([]);
      }
    } catch (err: any) {
      setError('Erreur lors du chargement des étudiants');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchEtudiants();
  }, []);

  const filteredEtudiants = etudiants.filter(e => {
    if (!searchTerm.trim()) return true;
    const searchLower = searchTerm.toLowerCase();
    return (
      (e.nom && e.nom.toLowerCase().includes(searchLower)) ||
      (e.prenom && e.prenom.toLowerCase().includes(searchLower)) ||
      (e.email && e.email.toLowerCase().includes(searchLower)) ||
      (e.matricule && e.matricule.toLowerCase().includes(searchLower))
    );
  });

  const openCreateModal = () => {
    setEditingEtudiant(null);
    setFormData({ matricule: '', nom: '', prenom: '', email: '', password: '' });
    setFormErrors({});
    setShowModal(true);
  };

  const openEditModal = (etudiant: Etudiant) => {
    setEditingEtudiant(etudiant);
    setFormData({
      matricule: etudiant.matricule,
      nom: etudiant.nom,
      prenom: etudiant.prenom,
      email: etudiant.email,
      password: ''
    });
    setFormErrors({});
    setShowModal(true);
  };

  const closeModal = () => {
    setShowModal(false);
    setEditingEtudiant(null);
    setFormData({ matricule: '', nom: '', prenom: '', email: '', password: '' });
    setFormErrors({});
  };

  const validateForm = (): boolean => {
    const errors: Record<string, string> = {};
    if (!formData.matricule.trim()) errors.matricule = 'Le matricule est requis';
    if (!formData.nom.trim()) errors.nom = 'Le nom est requis';
    if (!formData.prenom.trim()) errors.prenom = 'Le prénom est requis';
    if (!formData.email.trim()) errors.email = 'L\'email est requis';
    else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.email)) errors.email = 'Email invalide';
    if (!editingEtudiant && !formData.password) errors.password = 'Le mot de passe est requis pour un nouvel étudiant';
    setFormErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!validateForm()) return;

    setSubmitting(true);
    try {
      if (editingEtudiant) {
        await updateEtudiant(editingEtudiant.id, formData);
        setSuccess('Étudiant modifié avec succès');
      } else {
        await createEtudiant(formData);
        setSuccess('Étudiant créé avec succès');
      }
      closeModal();
      fetchEtudiants();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Erreur lors de l\'enregistrement');
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Êtes-vous sûr de vouloir supprimer cet étudiant ?')) return;
    
    try {
      await deleteEtudiant(id);
      setSuccess('Étudiant supprimé avec succès');
      fetchEtudiants();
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

      <div className="card border-0 shadow-sm">
        <div className="card-header bg-white border-0 d-flex justify-content-between align-items-center py-3">
          <div>
            <h5 className="mb-0">Gestion des Étudiants</h5>
            <small className="text-muted">{filteredEtudiants.length} étudiant(s)</small>
          </div>
          <button className="btn btn-primary" onClick={openCreateModal}>
            <i className="bi bi-plus-lg me-1"></i> Nouvel Étudiant
          </button>
        </div>
        <div className="card-body">
          {/* Search */}
          <div className="row mb-3">
            <div className="col-md-4">
              <input
                type="text"
                className="form-control"
                placeholder="Rechercher..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
              />
            </div>
          </div>

          {/* Table */}
          <div className="table-responsive">
            <table className="table table-hover">
              <thead className="table-light">
                <tr>
                  <th>Matricule</th>
                  <th>Nom</th>
                  <th>Prénom</th>
                  <th>Email</th>
                  <th>Date d'inscription</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filteredEtudiants.map((etudiant) => (
                  <tr key={etudiant.id}>
                    <td><span className="badge bg-secondary">{etudiant.matricule}</span></td>
                    <td>{etudiant.nom}</td>
                    <td>{etudiant.prenom}</td>
                    <td>{etudiant.email}</td>
                    <td>{etudiant.dateInscription ? new Date(etudiant.dateInscription).toLocaleDateString('fr-FR') : '-'}</td>
                    <td>
                      <button 
                        className="btn btn-sm btn-outline-primary me-1"
                        onClick={() => openEditModal(etudiant)}
                        title="Modifier"
                      >
                        <i className="bi bi-pencil"></i>
                      </button>
                      <button 
                        className="btn btn-sm btn-outline-danger"
                        onClick={() => handleDelete(etudiant.id)}
                        title="Supprimer"
                      >
                        <i className="bi bi-trash"></i>
                      </button>
                    </td>
                  </tr>
                ))}
                {filteredEtudiants.length === 0 && (
                  <tr>
                    <td colSpan={6} className="text-center text-muted py-4">
                      Aucun étudiant trouvé
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>
      </div>

      {/* Modal */}
      {showModal && (
        <div className="modal fade show d-block" tabIndex={-1} style={{ backgroundColor: 'rgba(0,0,0,0.5)' }}>
          <div className="modal-dialog">
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title">
                  {editingEtudiant ? 'Modifier l\'étudiant' : 'Nouvel étudiant'}
                </h5>
                <button type="button" className="btn-close" onClick={closeModal}></button>
              </div>
              <form onSubmit={handleSubmit}>
                <div className="modal-body">
                  <div className="mb-3">
                    <label className="form-label">Matricule *</label>
                    <input
                      type="text"
                      className={`form-control ${formErrors.matricule ? 'is-invalid' : ''}`}
                      value={formData.matricule}
                      onChange={(e) => setFormData({ ...formData, matricule: e.target.value })}
                    />
                    {formErrors.matricule && <div className="invalid-feedback">{formErrors.matricule}</div>}
                  </div>
                  <div className="mb-3">
                    <label className="form-label">Nom *</label>
                    <input
                      type="text"
                      className={`form-control ${formErrors.nom ? 'is-invalid' : ''}`}
                      value={formData.nom}
                      onChange={(e) => setFormData({ ...formData, nom: e.target.value })}
                    />
                    {formErrors.nom && <div className="invalid-feedback">{formErrors.nom}</div>}
                  </div>
                  <div className="mb-3">
                    <label className="form-label">Prénom *</label>
                    <input
                      type="text"
                      className={`form-control ${formErrors.prenom ? 'is-invalid' : ''}`}
                      value={formData.prenom}
                      onChange={(e) => setFormData({ ...formData, prenom: e.target.value })}
                    />
                    {formErrors.prenom && <div className="invalid-feedback">{formErrors.prenom}</div>}
                  </div>
                  <div className="mb-3">
                    <label className="form-label">Email *</label>
                    <input
                      type="email"
                      className={`form-control ${formErrors.email ? 'is-invalid' : ''}`}
                      value={formData.email}
                      onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                    />
                    {formErrors.email && <div className="invalid-feedback">{formErrors.email}</div>}
                  </div>
                  <div className="mb-3">
                    <label className="form-label">
                      Mot de passe {editingEtudiant ? '(laisser vide pour ne pas changer)' : '*'}
                    </label>
                    <input
                      type="password"
                      className={`form-control ${formErrors.password ? 'is-invalid' : ''}`}
                      value={formData.password}
                      onChange={(e) => setFormData({ ...formData, password: e.target.value })}
                    />
                    {formErrors.password && <div className="invalid-feedback">{formErrors.password}</div>}
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-secondary" onClick={closeModal}>
                    Annuler
                  </button>
                  <button type="submit" className="btn btn-primary" disabled={submitting}>
                    {submitting ? 'Enregistrement...' : 'Enregistrer'}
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

export default AdminEtudiantsPage;
