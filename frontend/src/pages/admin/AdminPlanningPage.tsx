import React, { useEffect, useState } from 'react';
import { getPlannings, createPlanning, updatePlanning, deletePlanning } from '../../services/planningService';
import { getCourses } from '../../services/courseService';
import { getSalles } from '../../services/salleService';
import { Planning } from '../../types/Planning';
import { Course } from '../../types/Course';
import { Salle } from '../../types/Salle';

interface PlanningFormData {
  dateSeance: string;
  heureDebut: string;
  heureFin: string;
  typeSeance: string;
  description: string;
  estConfirme: boolean;
  coursId: number;
  salleId: number;
}

const AdminPlanningPage: React.FC = () => {
  const [plannings, setPlannings] = useState<Planning[]>([]);
  const [courses, setCourses] = useState<Course[]>([]);
  const [salles, setSalles] = useState<Salle[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  
  const [showModal, setShowModal] = useState(false);
  const [editingPlanning, setEditingPlanning] = useState<Planning | null>(null);
  const [formData, setFormData] = useState<PlanningFormData>({
    dateSeance: '',
    heureDebut: '',
    heureFin: '',
    typeSeance: 'THEORIQUE',
    description: '',
    estConfirme: false,
    coursId: 0,
    salleId: 0
  });
  const [formErrors, setFormErrors] = useState<Record<string, string>>({});
  const [submitting, setSubmitting] = useState(false);
  const [filterDate, setFilterDate] = useState('');

  const fetchPlannings = async () => {
    try {
      setLoading(true);
      const res = await getPlannings();
      const data = res.data;
      if (Array.isArray(data)) {
        setPlannings(data);
      } else if (data && Array.isArray(data.content)) {
        setPlannings(data.content);
      } else {
        setPlannings([]);
      }
    } catch (err: any) {
      setError('Erreur lors du chargement du planning');
      console.error(err);
    } finally {
      setLoading(false);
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

  const fetchSalles = async () => {
    try {
      const res = await getSalles();
      const data = res.data;
      if (Array.isArray(data)) {
        setSalles(data);
      } else if (data && Array.isArray(data.content)) {
        setSalles(data.content);
      }
    } catch (err: any) {
      console.error(err);
    }
  };

  useEffect(() => {
    fetchPlannings();
    fetchCourses();
    fetchSalles();
  }, []);

  const filteredPlannings = plannings.filter(p =>
    !filterDate || p.dateSeance === filterDate
  ).sort((a, b) => new Date(a.dateSeance).getTime() - new Date(b.dateSeance).getTime());

  const openCreateModal = () => {
    setEditingPlanning(null);
    setFormData({
      dateSeance: '',
      heureDebut: '',
      heureFin: '',
      typeSeance: 'THEORIQUE',
      description: '',
      estConfirme: false,
      coursId: 0,
      salleId: 0
    });
    setFormErrors({});
    setShowModal(true);
  };

  const openEditModal = (planning: Planning) => {
    setEditingPlanning(planning);
    setFormData({
      dateSeance: planning.dateSeance,
      heureDebut: planning.heureDebut,
      heureFin: planning.heureFin,
      typeSeance: planning.typeSeance || 'THEORIQUE',
      description: planning.description,
      estConfirme: planning.estConfirme,
      coursId: planning.coursId || 0,
      salleId: planning.salle?.id || 0
    });
    setFormErrors({});
    setShowModal(true);
  };

  const closeModal = () => {
    setShowModal(false);
    setEditingPlanning(null);
    setFormErrors({});
  };

  const validateForm = (): boolean => {
    const errors: Record<string, string> = {};
    if (!formData.dateSeance) errors.dateSeance = 'La date est requise';
    if (!formData.heureDebut) errors.heureDebut = 'L\'heure de début est requise';
    if (!formData.heureFin) errors.heureFin = 'L\'heure de fin est requise';
    if (!formData.typeSeance) errors.typeSeance = 'Le type de séance est requis';
    if (!formData.coursId) errors.coursId = 'Un cours doit être sélectionné';
    if (!formData.salleId) errors.salleId = 'Une salle doit être sélectionnée';
    setFormErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!validateForm()) return;

    setSubmitting(true);
    try {
      if (editingPlanning) {
        await updatePlanning(editingPlanning.id, formData);
        setSuccess('Séance modifiée avec succès');
      } else {
        await createPlanning(formData);
        setSuccess('Séance créée avec succès');
      }
      closeModal();
      fetchPlannings();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Erreur lors de l\'enregistrement');
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Êtes-vous sûr de vouloir supprimer cette séance ?')) return;
    
    try {
      await deletePlanning(id);
      setSuccess('Séance supprimée avec succès');
      fetchPlannings();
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
            <h5 className="mb-0">Gestion du Planning</h5>
            <small className="text-muted">{filteredPlannings.length} séance(s)</small>
          </div>
          <button className="btn btn-primary" onClick={openCreateModal}>
            <i className="bi bi-plus-lg me-1"></i> Nouvelle Séance
          </button>
        </div>
        <div className="card-body">
          {/* Filter */}
          <div className="row mb-3">
            <div className="col-md-4">
              <input
                type="date"
                className="form-control"
                value={filterDate}
                onChange={(e) => setFilterDate(e.target.value)}
                placeholder="Filtrer par date"
              />
            </div>
          </div>

          {/* Table */}
          <div className="table-responsive">
            <table className="table table-hover">
              <thead className="table-light">
                <tr>
                  <th>Date</th>
                  <th>Heure</th>
                  <th>Type</th>
                  <th>Cours</th>
                  <th>Salle</th>
                  <th>Confirmé</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filteredPlannings.map((planning) => (
                  <tr key={planning.id}>
                    <td>{new Date(planning.dateSeance).toLocaleDateString('fr-FR')}</td>
                    <td>{planning.heureDebut} - {planning.heureFin}</td>
                    <td><span className="badge bg-info">{planning.typeSeance}</span></td>
                    <td>{planning.coursTitre || planning.cours?.titre || '-'}</td>
                    <td>{planning.salleNom || planning.salle?.nom || '-'}</td>
                    <td>
                      <span className={`badge ${planning.estConfirme ? 'bg-success' : 'bg-warning'}`}>
                        {planning.estConfirme ? 'Oui' : 'Non'}
                      </span>
                    </td>
                    <td>
                      <button 
                        className="btn btn-sm btn-outline-primary me-1"
                        onClick={() => openEditModal(planning)}
                        title="Modifier"
                      >
                        <i className="bi bi-pencil"></i>
                      </button>
                      <button 
                        className="btn btn-sm btn-outline-danger"
                        onClick={() => handleDelete(planning.id)}
                        title="Supprimer"
                      >
                        <i className="bi bi-trash"></i>
                      </button>
                    </td>
                  </tr>
                ))}
                {filteredPlannings.length === 0 && (
                  <tr>
                    <td colSpan={7} className="text-center text-muted py-4">
                      Aucune séance trouvée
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
                  {editingPlanning ? 'Modifier la séance' : 'Nouvelle séance'}
                </h5>
                <button type="button" className="btn-close" onClick={closeModal}></button>
              </div>
              <form onSubmit={handleSubmit}>
                <div className="modal-body">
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

                  <div className="row">
                    <div className="col-md-6 mb-3">
                      <label className="form-label">Date *</label>
                      <input
                        type="date"
                        className={`form-control ${formErrors.dateSeance ? 'is-invalid' : ''}`}
                        value={formData.dateSeance}
                        onChange={(e) => setFormData({ ...formData, dateSeance: e.target.value })}
                      />
                      {formErrors.dateSeance && <div className="invalid-feedback">{formErrors.dateSeance}</div>}
                    </div>
                    <div className="col-md-6 mb-3">
                      <label className="form-label">Type *</label>
                      <select
                        className={`form-control ${formErrors.typeSeance ? 'is-invalid' : ''}`}
                        value={formData.typeSeance}
                        onChange={(e) => setFormData({ ...formData, typeSeance: e.target.value })}
                      >
                        <option value="THEORIQUE">Théorique</option>
                        <option value="PRATIQUE">Pratique</option>
                        <option value="EVALUATION">Évaluation</option>
                      </select>
                      {formErrors.typeSeance && <div className="invalid-feedback">{formErrors.typeSeance}</div>}
                    </div>
                  </div>

                  <div className="row">
                    <div className="col-md-6 mb-3">
                      <label className="form-label">Heure de début *</label>
                      <input
                        type="time"
                        className={`form-control ${formErrors.heureDebut ? 'is-invalid' : ''}`}
                        value={formData.heureDebut}
                        onChange={(e) => setFormData({ ...formData, heureDebut: e.target.value })}
                      />
                      {formErrors.heureDebut && <div className="invalid-feedback">{formErrors.heureDebut}</div>}
                    </div>
                    <div className="col-md-6 mb-3">
                      <label className="form-label">Heure de fin *</label>
                      <input
                        type="time"
                        className={`form-control ${formErrors.heureFin ? 'is-invalid' : ''}`}
                        value={formData.heureFin}
                        onChange={(e) => setFormData({ ...formData, heureFin: e.target.value })}
                      />
                      {formErrors.heureFin && <div className="invalid-feedback">{formErrors.heureFin}</div>}
                    </div>
                  </div>

                  <div className="mb-3">
                    <label className="form-label">Salle *</label>
                    <select
                      className={`form-control ${formErrors.salleId ? 'is-invalid' : ''}`}
                      value={formData.salleId}
                      onChange={(e) => setFormData({ ...formData, salleId: parseInt(e.target.value) || 0 })}
                    >
                      <option value="0">-- Sélectionner une salle --</option>
                      {salles.map(salle => (
                        <option key={salle.id} value={salle.id}>
                          {salle.nom} (Salle {salle.numero}, {salle.capacite} places)
                        </option>
                      ))}
                    </select>
                    {formErrors.salleId && <div className="invalid-feedback d-block">{formErrors.salleId}</div>}
                  </div>

                  <div className="mb-3">
                    <label className="form-label">Description</label>
                    <textarea
                      className="form-control"
                      rows={3}
                      value={formData.description}
                      onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                    ></textarea>
                  </div>

                  <div className="form-check">
                    <input
                      type="checkbox"
                      className="form-check-input"
                      id="confirmed"
                      checked={formData.estConfirme}
                      onChange={(e) => setFormData({ ...formData, estConfirme: e.target.checked })}
                    />
                    <label className="form-check-label" htmlFor="confirmed">
                      Séance confirmée
                    </label>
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

export default AdminPlanningPage;
