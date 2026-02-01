import React, { useEffect, useState } from 'react';
import { getNotes, createNote, updateNote, deleteNote } from '../../services/noteService';
import { getEtudiants } from '../../services/etudiantService';
import { getCourses } from '../../services/courseService';
import { Note } from '../../types/Note';
import { Etudiant } from '../../types/Etudiant';
import { Course } from '../../types/Course';

interface NoteFormData {
  valeur: number;
  etudiantId: number;
  coursId: number;
}

const AdminNotesPage: React.FC = () => {
  const [notes, setNotes] = useState<Note[]>([]);
  const [etudiants, setEtudiants] = useState<Etudiant[]>([]);
  const [courses, setCourses] = useState<Course[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  
  const [showModal, setShowModal] = useState(false);
  const [editingNote, setEditingNote] = useState<Note | null>(null);
  const [formData, setFormData] = useState<NoteFormData>({
    valeur: 0,
    etudiantId: 0,
    coursId: 0
  });
  const [formErrors, setFormErrors] = useState<Record<string, string>>({});
  const [submitting, setSubmitting] = useState(false);
  const [filterEtudiant, setFilterEtudiant] = useState(0);
  const [filterCourse, setFilterCourse] = useState(0);

  const fetchNotes = async () => {
    try {
      setLoading(true);
      const res = await getNotes();
      const data = res.data;
      if (Array.isArray(data)) {
        setNotes(data);
      } else if (data && Array.isArray(data.content)) {
        setNotes(data.content);
      } else {
        setNotes([]);
      }
    } catch (err: any) {
      setError('Erreur lors du chargement des notes');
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
    fetchNotes();
    fetchEtudiants();
    fetchCourses();
  }, []);

  const filteredNotes = notes.filter(n => {
    if (filterEtudiant && n.etudiant?.id !== filterEtudiant) return false;
    if (filterCourse && n.cours?.id !== filterCourse) return false;
    return true;
  });

  const openCreateModal = () => {
    setEditingNote(null);
    setFormData({ valeur: 0, etudiantId: 0, coursId: 0 });
    setFormErrors({});
    setShowModal(true);
  };

  const openEditModal = (note: Note) => {
    setEditingNote(note);
    setFormData({
      valeur: note.valeur,
      etudiantId: note.etudiant?.id || 0,
      coursId: note.cours?.id || 0
    });
    setFormErrors({});
    setShowModal(true);
  };

  const closeModal = () => {
    setShowModal(false);
    setEditingNote(null);
    setFormErrors({});
  };

  const validateForm = (): boolean => {
    const errors: Record<string, string> = {};
    if (formData.valeur < 0 || formData.valeur > 20) errors.valeur = 'La note doit être entre 0 et 20';
    if (!formData.etudiantId) errors.etudiantId = 'Un étudiant doit être sélectionné';
    if (!formData.coursId) errors.coursId = 'Un cours doit être sélectionné';
    setFormErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!validateForm()) return;

    setSubmitting(true);
    try {
      if (editingNote) {
        await updateNote(editingNote.id, formData);
        setSuccess('Note modifiée avec succès');
      } else {
        await createNote(formData);
        setSuccess('Note créée avec succès');
      }
      closeModal();
      fetchNotes();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Erreur lors de l\'enregistrement');
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Êtes-vous sûr de vouloir supprimer cette note ?')) return;
    
    try {
      await deleteNote(id);
      setSuccess('Note supprimée avec succès');
      fetchNotes();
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
            <h5 className="mb-0">Gestion des Notes</h5>
            <small className="text-muted">{filteredNotes.length} note(s)</small>
          </div>
          <button className="btn btn-primary" onClick={openCreateModal}>
            <i className="bi bi-plus-lg me-1"></i> Nouvelle Note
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
                  <th>Note</th>
                  <th>Appréciation</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filteredNotes.map((note) => {
                  const appreciation = note.valeur >= 16 ? 'Excellent' : 
                                     note.valeur >= 14 ? 'Très Bien' :
                                     note.valeur >= 12 ? 'Bien' :
                                     note.valeur >= 10 ? 'Acceptable' : 'Insuffisant';
                  return (
                    <tr key={note.id}>
                      <td>{note.etudiant?.nom || '-'}</td>
                      <td>{note.cours?.titre || '-'}</td>
                      <td><span className="h5">{note.valeur}/20</span></td>
                      <td>{appreciation}</td>
                      <td>
                        <button 
                          className="btn btn-sm btn-outline-primary me-1"
                          onClick={() => openEditModal(note)}
                          title="Modifier"
                        >
                          <i className="bi bi-pencil"></i>
                        </button>
                        <button 
                          className="btn btn-sm btn-outline-danger"
                          onClick={() => handleDelete(note.id)}
                          title="Supprimer"
                        >
                          <i className="bi bi-trash"></i>
                        </button>
                      </td>
                    </tr>
                  );
                })}
                {filteredNotes.length === 0 && (
                  <tr>
                    <td colSpan={5} className="text-center text-muted py-4">
                      Aucune note trouvée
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
                  {editingNote ? 'Modifier la note' : 'Nouvelle note'}
                </h5>
                <button type="button" className="btn-close" onClick={closeModal}></button>
              </div>
              <form onSubmit={handleSubmit}>
                <div className="modal-body">
                  <div className="mb-3">
                    <label className="form-label">Étudiant *</label>
                    <select
                      className={`form-control ${formErrors.etudiantId ? 'is-invalid' : ''}`}
                      value={formData.etudiantId}
                      onChange={(e) => setFormData({ ...formData, etudiantId: parseInt(e.target.value) })}
                      disabled={!!editingNote}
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
                      disabled={!!editingNote}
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

                  <div className="mb-3">
                    <label className="form-label">Note (0-20) *</label>
                    <div className="input-group">
                      <input
                        type="number"
                        className={`form-control ${formErrors.valeur ? 'is-invalid' : ''}`}
                        min="0"
                        max="20"
                        step="0.5"
                        value={formData.valeur}
                        onChange={(e) => setFormData({ ...formData, valeur: parseFloat(e.target.value) })}
                      />
                      <span className="input-group-text">/20</span>
                    </div>
                    {formErrors.valeur && <div className="invalid-feedback">{formErrors.valeur}</div>}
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

export default AdminNotesPage;
