import React, { useEffect, useState } from 'react';
import { getCourses, createCourse, updateCourse, deleteCourse } from '../../services/courseService';
import { getFormateurs } from '../../services/formateurService';
import { Course } from '../../types/Course';
import { Formateur } from '../../types/Formateur';

interface CourseFormData {
  code: string;
  titre: string;
  description: string;
  placesDisponibles: number;
  dateDebut: string;
  dateFin: string;
  estOuvertInscription: boolean;
  prix: number;
  formateurId: number;
}

const AdminCoursesPage: React.FC = () => {
  const [courses, setCourses] = useState<Course[]>([]);
  const [formateurs, setFormateurs] = useState<Formateur[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  
  const [showModal, setShowModal] = useState(false);
  const [editingCourse, setEditingCourse] = useState<Course | null>(null);
  const [formData, setFormData] = useState<CourseFormData>({
    code: '',
    titre: '',
    description: '',
    placesDisponibles: 30,
    dateDebut: '',
    dateFin: '',
    estOuvertInscription: true,
    prix: 0,
    formateurId: 0
  });
  const [formErrors, setFormErrors] = useState<Record<string, string>>({});
  const [submitting, setSubmitting] = useState(false);
  const [searchTerm, setSearchTerm] = useState('');

  const fetchCourses = async () => {
    try {
      setLoading(true);
      const res = await getCourses();
      const data = res.data;
      if (Array.isArray(data)) {
        setCourses(data);
      } else if (data && Array.isArray(data.content)) {
        setCourses(data.content);
      } else {
        setCourses([]);
      }
    } catch (err: any) {
      setError('Erreur lors du chargement des cours');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const fetchFormateurs = async () => {
    try {
      const res = await getFormateurs();
      const data = res.data;
      if (Array.isArray(data)) {
        setFormateurs(data);
      } else if (data && Array.isArray(data.content)) {
        setFormateurs(data.content);
      }
    } catch (err: any) {
      console.error(err);
    }
  };

  useEffect(() => {
    fetchCourses();
    fetchFormateurs();
  }, []);

  const filteredCourses = courses.filter(c => {
    if (!searchTerm.trim()) return true;
    const searchLower = searchTerm.toLowerCase();
    return (
      (c.code && c.code.toLowerCase().includes(searchLower)) ||
      (c.titre && c.titre.toLowerCase().includes(searchLower))
    );
  });

  const openCreateModal = () => {
    setEditingCourse(null);
    setFormData({
      code: '',
      titre: '',
      description: '',
      placesDisponibles: 30,
      dateDebut: '',
      dateFin: '',
      estOuvertInscription: true,
      prix: 0,
      formateurId: 0
    });
    setFormErrors({});
    setShowModal(true);
  };

  const openEditModal = (course: Course) => {
    setEditingCourse(course);
    setFormData({
      code: course.code,
      titre: course.titre,
      description: course.description,
      placesDisponibles: course.placesDisponibles,
      dateDebut: course.dateDebut,
      dateFin: course.dateFin,
      estOuvertInscription: course.estOuvertInscription,
      prix: course.prix || 0,
      formateurId: course.formateurId || 0
    });
    setFormErrors({});
    setShowModal(true);
  };

  const closeModal = () => {
    setShowModal(false);
    setEditingCourse(null);
    setFormErrors({});
  };

  const validateForm = (): boolean => {
    const errors: Record<string, string> = {};
    if (!formData.code.trim()) errors.code = 'Le code est requis';
    if (!formData.titre.trim()) errors.titre = 'Le titre est requis';
    if (!formData.description.trim()) errors.description = 'La description est requise';
    if (formData.placesDisponibles <= 0) errors.placesDisponibles = 'Les places doivent être positives';
    if (!formData.dateDebut) errors.dateDebut = 'La date de début est requise';
    if (!formData.dateFin) errors.dateFin = 'La date de fin est requise';
    if (formData.prix < 0) errors.prix = 'Le prix ne peut pas être négatif';
    if (!formData.formateurId) errors.formateurId = 'Un formateur doit être assigné';
    setFormErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!validateForm()) return;

    setSubmitting(true);
    try {
      if (editingCourse) {
        await updateCourse(editingCourse.id, formData);
        setSuccess('Cours modifié avec succès');
      } else {
        await createCourse(formData);
        setSuccess('Cours créé avec succès');
      }
      closeModal();
      fetchCourses();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Erreur lors de l\'enregistrement');
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Êtes-vous sûr de vouloir supprimer ce cours ?')) return;
    
    try {
      await deleteCourse(id);
      setSuccess('Cours supprimé avec succès');
      fetchCourses();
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
            <h5 className="mb-0">Gestion des Cours</h5>
            <small className="text-muted">{filteredCourses.length} cours</small>
          </div>
          <button className="btn btn-primary" onClick={openCreateModal}>
            <i className="bi bi-plus-lg me-1"></i> Nouveau Cours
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
                  <th>Code</th>
                  <th>Titre</th>
                  <th>Formateur</th>
                  <th>Places</th>
                  <th>Prix</th>
                  <th>Inscription</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filteredCourses.map((course) => (
                  <tr key={course.id}>
                    <td><span className="badge bg-secondary">{course.code}</span></td>
                    <td>{course.titre}</td>
                    <td>{course.formateurNom || course.formateur?.nom || '-'}</td>
                    <td>{course.placesDisponibles}</td>
                    <td>{course.prix} €</td>
                    <td>
                      <span className={`badge ${course.estOuvertInscription ? 'bg-success' : 'bg-danger'}`}>
                        {course.estOuvertInscription ? 'Ouverte' : 'Fermée'}
                      </span>
                    </td>
                    <td>
                      <button 
                        className="btn btn-sm btn-outline-primary me-1"
                        onClick={() => openEditModal(course)}
                        title="Modifier"
                      >
                        <i className="bi bi-pencil"></i>
                      </button>
                      <button 
                        className="btn btn-sm btn-outline-danger"
                        onClick={() => handleDelete(course.id)}
                        title="Supprimer"
                      >
                        <i className="bi bi-trash"></i>
                      </button>
                    </td>
                  </tr>
                ))}
                {filteredCourses.length === 0 && (
                  <tr>
                    <td colSpan={7} className="text-center text-muted py-4">
                      Aucun cours trouvé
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
          <div className="modal-dialog modal-lg">
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title">
                  {editingCourse ? 'Modifier le cours' : 'Nouveau cours'}
                </h5>
                <button type="button" className="btn-close" onClick={closeModal}></button>
              </div>
              <form onSubmit={handleSubmit}>
                <div className="modal-body">
                  <div className="row">
                    <div className="col-md-6 mb-3">
                      <label className="form-label">Code *</label>
                      <input
                        type="text"
                        className={`form-control ${formErrors.code ? 'is-invalid' : ''}`}
                        value={formData.code}
                        onChange={(e) => setFormData({ ...formData, code: e.target.value })}
                      />
                      {formErrors.code && <div className="invalid-feedback">{formErrors.code}</div>}
                    </div>
                    <div className="col-md-6 mb-3">
                      <label className="form-label">Titre *</label>
                      <input
                        type="text"
                        className={`form-control ${formErrors.titre ? 'is-invalid' : ''}`}
                        value={formData.titre}
                        onChange={(e) => setFormData({ ...formData, titre: e.target.value })}
                      />
                      {formErrors.titre && <div className="invalid-feedback">{formErrors.titre}</div>}
                    </div>
                  </div>
                  
                  <div className="mb-3">
                    <label className="form-label">Description *</label>
                    <textarea
                      className={`form-control ${formErrors.description ? 'is-invalid' : ''}`}
                      rows={3}
                      value={formData.description}
                      onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                    ></textarea>
                    {formErrors.description && <div className="invalid-feedback">{formErrors.description}</div>}
                  </div>

                  <div className="row">
                    <div className="col-md-6 mb-3">
                      <label className="form-label">Formateur *</label>
                      <select
                        className={`form-control ${formErrors.formateurId ? 'is-invalid' : ''}`}
                        value={formData.formateurId}
                        onChange={(e) => setFormData({ ...formData, formateurId: parseInt(e.target.value) })}
                      >
                        <option value={0}>-- Sélectionner un formateur --</option>
                        {formateurs.map(f => (
                          <option key={f.id} value={f.id}>
                            {f.prenom} {f.nom} - {f.specialite}
                          </option>
                        ))}
                      </select>
                      {formErrors.formateurId && <div className="invalid-feedback">{formErrors.formateurId}</div>}
                    </div>
                    <div className="col-md-6 mb-3">
                      <label className="form-label">Places disponibles *</label>
                      <input
                        type="number"
                        className={`form-control ${formErrors.placesDisponibles ? 'is-invalid' : ''}`}
                        value={formData.placesDisponibles}
                        onChange={(e) => setFormData({ ...formData, placesDisponibles: parseInt(e.target.value) })}
                      />
                      {formErrors.placesDisponibles && <div className="invalid-feedback">{formErrors.placesDisponibles}</div>}
                    </div>
                  </div>

                  <div className="row">
                    <div className="col-md-6 mb-3">
                      <label className="form-label">Date de début *</label>
                      <input
                        type="date"
                        className={`form-control ${formErrors.dateDebut ? 'is-invalid' : ''}`}
                        value={formData.dateDebut}
                        onChange={(e) => setFormData({ ...formData, dateDebut: e.target.value })}
                      />
                      {formErrors.dateDebut && <div className="invalid-feedback">{formErrors.dateDebut}</div>}
                    </div>
                    <div className="col-md-6 mb-3">
                      <label className="form-label">Date de fin *</label>
                      <input
                        type="date"
                        className={`form-control ${formErrors.dateFin ? 'is-invalid' : ''}`}
                        value={formData.dateFin}
                        onChange={(e) => setFormData({ ...formData, dateFin: e.target.value })}
                      />
                      {formErrors.dateFin && <div className="invalid-feedback">{formErrors.dateFin}</div>}
                    </div>
                  </div>

                  <div className="row">
                    <div className="col-md-6 mb-3">
                      <label className="form-label">Prix (€) *</label>
                      <input
                        type="number"
                        className={`form-control ${formErrors.prix ? 'is-invalid' : ''}`}
                        step="0.01"
                        min="0"
                        value={formData.prix}
                        onChange={(e) => setFormData({ ...formData, prix: parseFloat(e.target.value) })}
                      />
                      {formErrors.prix && <div className="invalid-feedback">{formErrors.prix}</div>}
                    </div>
                    <div className="col-md-6 mb-3">
                      <label className="form-label">Inscription ouverte</label>
                      <div className="form-check">
                        <input
                          type="checkbox"
                          className="form-check-input"
                          id="inscription"
                          checked={formData.estOuvertInscription}
                          onChange={(e) => setFormData({ ...formData, estOuvertInscription: e.target.checked })}
                        />
                        <label className="form-check-label" htmlFor="inscription">
                          Oui, l'inscription est ouverte
                        </label>
                      </div>
                    </div>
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

export default AdminCoursesPage;
