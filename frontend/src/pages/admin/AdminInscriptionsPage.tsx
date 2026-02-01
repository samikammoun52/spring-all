import React, { useEffect, useState } from 'react';
import { getInscriptions, createInscription, deleteInscription } from '../../services/inscriptionService';
import { getEtudiants } from '../../services/etudiantService';
import { getCourses } from '../../services/courseService';
import { Inscription } from '../../types/Inscription';
import { Etudiant } from '../../types/Etudiant';
import { Course } from '../../types/Course';

interface InscriptionFormData {
  etudiantId: number;
  coursId: number;
}

const AdminInscriptionsPage: React.FC = () => {
  const [inscriptions, setInscriptions] = useState<Inscription[]>([]);
  const [etudiants, setEtudiants] = useState<Etudiant[]>([]);
  const [courses, setCourses] = useState<Course[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  
  const [showModal, setShowModal] = useState(false);
  const [formData, setFormData] = useState<InscriptionFormData>({
    etudiantId: 0,
    coursId: 0
  });
  const [formErrors, setFormErrors] = useState<Record<string, string>>({});
  const [submitting, setSubmitting] = useState(false);
  const [filterEtudiant, setFilterEtudiant] = useState(0);
  const [filterCourse, setFilterCourse] = useState(0);

  const fetchInscriptions = async () => {
    try {
      setLoading(true);
      const res = await getInscriptions();
      const data = res.data;
      if (Array.isArray(data)) {
        setInscriptions(data);
      } else if (data && Array.isArray(data.content)) {
        setInscriptions(data.content);
      } else {
        setInscriptions([]);
      }
    } catch (err: any) {
      setError('Erreur lors du chargement des inscriptions');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const fetchEtudiants = async () => {
    try {
      const res = await getEtudiants();
      const data = res.data;
      if (Array.isArray(data)) {
        setEtudiants(data);
      } else if (data && Array.isArray(data.content)) {
        setEtudiants(data.content);
      }
    } catch (err: any) {
      console.error(err);
    }
  };

  const fetchCourses = async () => {
    try {
      const res = await getCourses();
      const data = res.data;
      if (Array.isArray(data)) {
        setCourses(data);
      } else if (data && Array.isArray(data.content)) {
        setCourses(data.content);
      }
    } catch (err: any) {
      console.error(err);
    }
  };

  useEffect(() => {
    fetchInscriptions();
    fetchEtudiants();
    fetchCourses();
  }, []);

  const filteredInscriptions = inscriptions.filter(i => {
    if (filterEtudiant && i.etudiant?.id !== filterEtudiant) return false;
    if (filterCourse && i.cours?.id !== filterCourse) return false;
    return true;
  });

  const openCreateModal = () => {
    setFormData({ etudiantId: 0, coursId: 0 });
    setFormErrors({});
    setShowModal(true);
  };

  const closeModal = () => {
    setShowModal(false);
    setFormErrors({});
  };

  const validateForm = (): boolean => {
    const errors: Record<string, string> = {};
    if (!formData.etudiantId) errors.etudiantId = 'Un étudiant doit être sélectionné';
    if (!formData.coursId) errors.coursId = 'Un cours doit être sélectionné';
    
    // Check if already inscribed
    if (inscriptions.some(i => i.etudiant?.id === formData.etudiantId && i.cours?.id === formData.coursId)) {
      errors.inscription = 'Cet étudiant est déjà inscrit à ce cours';
    }
    
    setFormErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!validateForm()) return;

    setSubmitting(true);
    try {
      await createInscription(formData.etudiantId, formData.coursId);
      setSuccess('Inscription créée avec succès');
      closeModal();
      fetchInscriptions();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Erreur lors de l\'inscription');
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Êtes-vous sûr de vouloir annuler cette inscription ?')) return;
    
    try {
      await deleteInscription(id);
      setSuccess('Inscription annulée avec succès');
      fetchInscriptions();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Erreur lors de l\'annulation');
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
            <h5 className="mb-0">Gestion des Inscriptions</h5>
            <small className="text-muted">{filteredInscriptions.length} inscription(s)</small>
          </div>
          <button className="btn btn-primary" onClick={openCreateModal}>
            <i className="bi bi-plus-lg me-1"></i> Nouvelle Inscription
          </button>
        </div>
        <div className="card-body">
          {/* Filters */}
          <div className="row mb-3">
            <div className="col-md-4">
              <select
                className="form-control"
                value={filterEtudiant}
                onChange={(e) => setFilterEtudiant(parseInt(e.target.value))}
              >
                <option value={0}>-- Tous les étudiants --</option>
                {etudiants.map(e => (
                  <option key={e.id} value={e.id}>
                    {e.prenom} {e.nom}
                  </option>
                ))}
              </select>
            </div>
            <div className="col-md-4">
              <select
                className="form-control"
                value={filterCourse}
                onChange={(e) => setFilterCourse(parseInt(e.target.value))}
              >
                <option value={0}>-- Tous les cours --</option>
                {courses.map(c => (
                  <option key={c.id} value={c.id}>
                    {c.code} - {c.titre}
                  </option>
                ))}
              </select>
            </div>
          </div>

          {/* Table */}
          <div className="table-responsive">
            <table className="table table-hover">
              <thead className="table-light">
                <tr>
                  <th>Étudiant</th>
                  <th>Cours</th>
                  <th>Date d'inscription</th>
                  <th>Statut</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filteredInscriptions.map((inscription) => (
                  <tr key={inscription.id}>
                    <td>{inscription.etudiant?.nom || '-'}</td>
                    <td>{inscription.cours?.titre || '-'}</td>
                    <td>{new Date(inscription.dateInscription).toLocaleDateString('fr-FR')}</td>
                    <td>
                      <span className="badge bg-success">Inscrit</span>
                    </td>
                    <td>
                      <button 
                        className="btn btn-sm btn-outline-danger"
                        onClick={() => handleDelete(inscription.id)}
                        title="Annuler l'inscription"
                      >
                        <i className="bi bi-trash"></i>
                      </button>
                    </td>
                  </tr>
                ))}
                {filteredInscriptions.length === 0 && (
                  <tr>
                    <td colSpan={5} className="text-center text-muted py-4">
                      Aucune inscription trouvée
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
                <h5 className="modal-title">Nouvelle Inscription</h5>
                <button type="button" className="btn-close" onClick={closeModal}></button>
              </div>
              <form onSubmit={handleSubmit}>
                <div className="modal-body">
                  {formErrors.inscription && (
                    <div className="alert alert-warning">{formErrors.inscription}</div>
                  )}
                  
                  <div className="mb-3">
                    <label className="form-label">Étudiant *</label>
                    <select
                      className={`form-control ${formErrors.etudiantId ? 'is-invalid' : ''}`}
                      value={formData.etudiantId}
                      onChange={(e) => setFormData({ ...formData, etudiantId: parseInt(e.target.value) })}
                    >
                      <option value={0}>-- Sélectionner un étudiant --</option>
                      {etudiants.map(e => (
                        <option key={e.id} value={e.id}>
                          {e.prenom} {e.nom}
                        </option>
                      ))}
                    </select>
                    {formErrors.etudiantId && <div className="invalid-feedback">{formErrors.etudiantId}</div>}
                  </div>

                  <div className="mb-3">
                    <label className="form-label">Cours *</label>
                    <select
                      className={`form-control ${formErrors.coursId ? 'is-invalid' : ''}`}
                      value={formData.coursId}
                      onChange={(e) => setFormData({ ...formData, coursId: parseInt(e.target.value) })}
                    >
                      <option value={0}>-- Sélectionner un cours --</option>
                      {courses.map(c => (
                        <option key={c.id} value={c.id}>
                          {c.code} - {c.titre}
                        </option>
                      ))}
                    </select>
                    {formErrors.coursId && <div className="invalid-feedback">{formErrors.coursId}</div>}
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-secondary" onClick={closeModal}>
                    Annuler
                  </button>
                  <button type="submit" className="btn btn-primary" disabled={submitting}>
                    {submitting ? 'Inscription en cours...' : 'Inscrire'}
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

export default AdminInscriptionsPage;
