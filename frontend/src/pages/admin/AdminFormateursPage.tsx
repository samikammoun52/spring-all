import React, { useEffect, useState } from 'react';
import { getFormateurs, createFormateur, updateFormateur, deleteFormateur } from '../../services/formateurService';
import { Formateur } from '../../types/Formateur';

interface FormateurFormData {
  nom: string;
  prenom: string;
  email: string;
  specialite: string;
  password?: string;
}

const AdminFormateursPage: React.FC = () => {
  const [formateurs, setFormateurs] = useState<Formateur[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  
  // Modal state
  const [showModal, setShowModal] = useState(false);
  const [editingFormateur, setEditingFormateur] = useState<Formateur | null>(null);
  const [formData, setFormData] = useState<FormateurFormData>({
    nom: '',
    prenom: '',
    email: '',
    specialite: '',
    password: ''
  });
  const [formErrors, setFormErrors] = useState<Record<string, string>>({});
  const [submitting, setSubmitting] = useState(false);
  const [searchTerm, setSearchTerm] = useState('');

  const fetchFormateurs = async () => {
    try {
      setLoading(true);
      const res = await getFormateurs();
      console.log('API Response:', res);
      const data = res.data;
      console.log('Data:', data);
      console.log('Is array:', Array.isArray(data));
      console.log('Has content:', data && Array.isArray(data.content));
      if (Array.isArray(data)) {
        setFormateurs(data);
      } else if (data && Array.isArray(data.content)) {
        setFormateurs(data.content);
      } else {
        console.log('Setting empty array');
        setFormateurs([]);
      }
    } catch (err: any) {
      setError('Erreur lors du chargement des formateurs');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchFormateurs();
  }, []);

  const filteredFormateurs = formateurs.filter(f => {
    if (!searchTerm.trim()) return true; // Show all if no search term
    const searchLower = searchTerm.toLowerCase();
    return (
      (f.nom && f.nom.toLowerCase().includes(searchLower)) ||
      (f.prenom && f.prenom.toLowerCase().includes(searchLower)) ||
      (f.email && f.email.toLowerCase().includes(searchLower)) ||
      (f.specialite && f.specialite.toLowerCase().includes(searchLower))
    );
  });

  const openCreateModal = () => {
    setEditingFormateur(null);
    setFormData({ nom: '', prenom: '', email: '', specialite: '', password: '' });
    setFormErrors({});
    setShowModal(true);
  };

  const openEditModal = (formateur: Formateur) => {
    setEditingFormateur(formateur);
    setFormData({
      nom: formateur.nom,
      prenom: formateur.prenom || '',
      email: formateur.email,
      specialite: formateur.specialite,
      password: ''
    });
    setFormErrors({});
    setShowModal(true);
  };

  const closeModal = () => {
    setShowModal(false);
    setEditingFormateur(null);
    setFormData({ nom: '', prenom: '', email: '', specialite: '', password: '' });
    setFormErrors({});
  };

  const validateForm = (): boolean => {
    const errors: Record<string, string> = {};
    if (!formData.nom.trim()) errors.nom = 'Le nom est requis';
    if (!formData.prenom.trim()) errors.prenom = 'Le prénom est requis';
    if (!formData.email.trim()) errors.email = 'L\'email est requis';
    else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.email)) errors.email = 'Email invalide';
    if (!formData.specialite.trim()) errors.specialite = 'La spécialité est requise';
    if (!editingFormateur && !formData.password) errors.password = 'Le mot de passe est requis pour un nouveau formateur';
    setFormErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!validateForm()) return;

    setSubmitting(true);
    try {
      if (editingFormateur) {
        await updateFormateur(editingFormateur.id, formData);
        setSuccess('Formateur modifié avec succès');
      } else {
        await createFormateur(formData);
        setSuccess('Formateur créé avec succès');
      }
      closeModal();
      fetchFormateurs();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Erreur lors de l\'enregistrement');
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Êtes-vous sûr de vouloir supprimer ce formateur ?')) return;
    
    try {
      await deleteFormateur(id);
      setSuccess('Formateur supprimé avec succès');
      fetchFormateurs();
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
            <h5 className="mb-0">Gestion des Formateurs</h5>
            <small className="text-muted">{filteredFormateurs.length} formateur(s)</small>
          </div>
          <button className="btn btn-primary" onClick={openCreateModal}>
            <i className="bi bi-plus-lg me-1"></i> Nouveau Formateur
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
                  <th>Nom</th>
                  <th>Prénom</th>
                  <th>Email</th>
                  <th>Spécialité</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filteredFormateurs.map((formateur) => (
                  <tr key={formateur.id}>
                    <td>
                      <strong>{formateur.nom || '-'}</strong>
                    </td>
                    <td>{formateur.prenom || '-'}</td>
                    <td>
                      <small className="text-muted">{formateur.email || '-'}</small>
                    </td>
                    <td>
                      <span className="badge bg-info text-dark" style={{ fontSize: '0.85rem' }}>
                        {formateur.specialite || 'Non spécifiée'}
                      </span>
                    </td>
                    <td>
                      <div className="btn-group btn-group-sm" role="group">
                        <button 
                          className="btn btn-outline-primary"
                          onClick={() => openEditModal(formateur)}
                          title="Modifier"
                        >
                          <i className="bi bi-pencil"></i>
                        </button>
                        <button 
                          className="btn btn-outline-danger"
                          onClick={() => handleDelete(formateur.id)}
                          title="Supprimer"
                        >
                          <i className="bi bi-trash"></i>
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
                {filteredFormateurs.length === 0 && (
                  <tr>
                    <td colSpan={5} className="text-center text-muted py-4">
                      <i className="bi bi-inbox me-2"></i>Aucun formateur trouvé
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
                  {editingFormateur ? 'Modifier le formateur' : 'Nouveau formateur'}
                </h5>
                <button type="button" className="btn-close" onClick={closeModal}></button>
              </div>
              <form onSubmit={handleSubmit}>
                <div className="modal-body">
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
                    <label className="form-label">Spécialité *</label>
                    <input
                      type="text"
                      className={`form-control ${formErrors.specialite ? 'is-invalid' : ''}`}
                      value={formData.specialite}
                      onChange={(e) => setFormData({ ...formData, specialite: e.target.value })}
                    />
                    {formErrors.specialite && <div className="invalid-feedback">{formErrors.specialite}</div>}
                  </div>
                  <div className="mb-3">
                    <label className="form-label">
                      Mot de passe {editingFormateur ? '(laisser vide pour ne pas changer)' : '*'}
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

export default AdminFormateursPage;
