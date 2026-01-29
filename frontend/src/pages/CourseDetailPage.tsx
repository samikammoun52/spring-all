import React, { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import api from '../services/api.ts';
import { getNotesByCours, saveNote } from '../services/noteService.ts';
import { useAuth } from '../hooks/useAuth.ts';

interface Etudiant {
  id: number;
  matricule: string;
  nom: string;
  prenom: string;
  email: string;
}

interface Inscription {
  id: number;
  etudiant: Etudiant;
  dateInscription: string;
}

interface Note {
  id: number;
  valeur: number;
  dateAttribution: string;
  etudiant?: {
    id: number;
    nom: string;
    prenom: string;
    matricule: string;
  };
  cours?: {
    id: number;
    code: string;
    titre: string;
  };
}

const CourseDetailPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const { user } = useAuth();
  const [course, setCourse] = useState<any>(null);
  const [inscriptions, setInscriptions] = useState<Inscription[]>([]);
  const [notes, setNotes] = useState<Note[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  
  // Note form state
  const [noteValues, setNoteValues] = useState<{ [etudiantId: number]: string }>({});

  const isFormateur = user?.roles?.some(role => role === 'ROLE_FORMATEUR' || role === 'FORMATEUR');
  const isAdmin = user?.roles?.some(role => role === 'ROLE_ADMIN' || role === 'ADMIN');

  useEffect(() => {
    const fetchData = async () => {
      try {
        // Fetch course details
        const courseRes = await api.get(`/api/cours/${id}`);
        setCourse(courseRes.data);

        // Fetch inscriptions for this course
        const inscriptionsRes = await api.get(`/api/inscriptions/cours/${id}`);
        const inscriptionsData = inscriptionsRes.data;
        console.log('Raw inscriptions response:', inscriptionsRes);
        console.log('Inscriptions data:', JSON.stringify(inscriptionsData, null, 2));
        console.log('Inscriptions array length:', Array.isArray(inscriptionsData) ? inscriptionsData.length : 'not array');
        setInscriptions(Array.isArray(inscriptionsData) ? inscriptionsData : []);

        // Fetch notes for this course
        const notesRes = await getNotesByCours(parseInt(id!));
        const notesData = notesRes.data;
        console.log('Initial notes data:', JSON.stringify(notesData, null, 2));
        setNotes(Array.isArray(notesData) ? notesData : []);

        // Initialize note values from existing notes
        const initialNotes: { [key: number]: string } = {};
        if (Array.isArray(notesData)) {
          notesData.forEach((note: any) => {
            const noteEtudiantId = note.etudiant?.id;
            const noteValeur = note.valeur;
            if (noteEtudiantId !== undefined && noteEtudiantId !== null) {
              initialNotes[noteEtudiantId] = noteValeur !== undefined && noteValeur !== null ? String(noteValeur) : '';
            }
          });
        }
        console.log('Initial noteValues:', initialNotes);
        setNoteValues(initialNotes);
      } catch (err: any) {
        setError(err.response?.data?.error || 'Erreur lors du chargement');
      } finally {
        setLoading(false);
      }
    };

    if (id) {
      fetchData();
    }
  }, [id]);

  const handleNoteChange = (etudiantId: number, value: string) => {
    setNoteValues(prev => ({ ...prev, [etudiantId]: value }));
  };

  const handleSubmitNote = async (etudiantId: number) => {
    const valeur = parseFloat(noteValues[etudiantId]);
    if (isNaN(valeur) || valeur < 0 || valeur > 20) {
      setError('La note doit être comprise entre 0 et 20');
      return;
    }

    try {
      setError(null);
      console.log('Saving note for etudiant', etudiantId, 'with value', valeur);
      
      await saveNote(etudiantId, parseInt(id!), valeur);
      
      setSuccess('Note enregistrée avec succès');
      
      // Refresh notes
      const notesRes = await getNotesByCours(parseInt(id!));
      const refreshedNotes = Array.isArray(notesRes.data) ? notesRes.data : [];
      console.log('Refreshed notes from API:', JSON.stringify(refreshedNotes, null, 2));
      setNotes(refreshedNotes);
      
      // Update noteValues with refreshed data
      const updatedNoteValues: { [key: number]: string } = {};
      refreshedNotes.forEach((note: any) => {
        const noteEtudiantId = note.etudiant?.id;
        const noteValeur = note.valeur;
        console.log('Processing note - etudiantId:', noteEtudiantId, 'valeur:', noteValeur);
        if (noteEtudiantId !== undefined && noteEtudiantId !== null) {
          updatedNoteValues[noteEtudiantId] = noteValeur !== undefined && noteValeur !== null ? String(noteValeur) : '';
        }
      });
      console.log('Updated noteValues object:', updatedNoteValues);
      setNoteValues(updatedNoteValues);
      
      setTimeout(() => setSuccess(null), 3000);
    } catch (err: any) {
      console.error('Error saving note:', err);
      setError(err.response?.data?.error || 'Erreur lors de l\'enregistrement de la note');
    }
  };

  const getExistingNote = (etudiantId: number): number | null => {
    const note = notes.find(n => n.etudiant?.id === etudiantId);
    return note ? note.valeur : null;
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
        <div className="col-12">
          <Link to="/courses" className="btn btn-outline-secondary mb-3">
            <i className="bi bi-arrow-left me-2"></i>Retour aux cours
          </Link>
          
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
        </div>
      </div>

      {/* Course Info Card */}
      <div className="row mb-4">
        <div className="col-12">
          <div className="card border-0 shadow-sm">
            <div className="card-header bg-primary text-white">
              <h5 className="mb-0">
                <span className="badge bg-light text-primary me-2">{course?.code}</span>
                {course?.titre}
              </h5>
            </div>
            <div className="card-body">
              <div className="row">
                <div className="col-md-6">
                  <p><strong>Description:</strong> {course?.description || 'Aucune description'}</p>
                  <p><strong>Formateur:</strong> {course?.formateurNom || '-'}</p>
                </div>
                <div className="col-md-6">
                  <p><strong>Places disponibles:</strong> {course?.placesDisponibles}</p>
                  <p>
                    <strong>Statut:</strong> {' '}
                    {course?.estOuvertInscription ? 
                      <span className="badge bg-success">Inscriptions ouvertes</span> : 
                      <span className="badge bg-danger">Inscriptions fermées</span>
                    }
                  </p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Enrolled Students Card */}
      <div className="row">
        <div className="col-12">
          <div className="card border-0 shadow-sm">
            <div className="card-header bg-white border-0 d-flex justify-content-between align-items-center">
              <h5 className="mb-0">Étudiants inscrits</h5>
              <span className="badge bg-info">{inscriptions.length} étudiant(s)</span>
            </div>
            <div className="card-body">
              {inscriptions.length === 0 ? (
                <div className="text-center py-4">
                  <p className="text-muted">Aucun étudiant inscrit à ce cours.</p>
                </div>
              ) : (
                <div className="table-responsive">
                  <table className="table table-hover">
                    <thead>
                      <tr>
                        <th>Matricule</th>
                        <th>Nom</th>
                        <th>Prénom</th>
                        <th>Email</th>
                        <th>Date d'inscription</th>
                        {(isFormateur || isAdmin) && <th>Note</th>}
                        {(isFormateur || isAdmin) && <th>Actions</th>}
                      </tr>
                    </thead>
                    <tbody>
                      {inscriptions.map((inscription, index) => {
                        console.log(`Rendering inscription ${index}:`, inscription);
                        const etudiant = inscription.etudiant;
                        console.log(`Etudiant for inscription ${index}:`, etudiant);
                        if (!etudiant) {
                          console.error(`No etudiant found for inscription ${index}:`, inscription);
                          return null;
                        }
                        const existingNote = getExistingNote(etudiant.id);
                        return (
                          <tr key={inscription.id}>
                            <td><span className="badge bg-secondary">{etudiant.matricule}</span></td>
                            <td>{etudiant.nom}</td>
                            <td>{etudiant.prenom}</td>
                            <td>{etudiant.email}</td>
                            <td>{new Date(inscription.dateInscription).toLocaleDateString('fr-FR')}</td>
                            {(isFormateur || isAdmin) && (
                              <td>
                                <div className="input-group input-group-sm" style={{ width: '120px' }}>
                                  <input
                                    type="number"
                                    className="form-control"
                                    min="0"
                                    max="20"
                                    step="0.5"
                                    placeholder={existingNote !== null ? existingNote.toString() : 'Note'}
                                    value={noteValues[etudiant.id] || ''}
                                    onChange={(e) => handleNoteChange(etudiant.id, e.target.value)}
                                  />
                                  <span className="input-group-text">/20</span>
                                </div>
                                {existingNote !== null && (
                                  <small className="text-muted">Actuelle: {existingNote}/20</small>
                                )}
                              </td>
                            )}
                            {(isFormateur || isAdmin) && (
                              <td>
                                <button
                                  className="btn btn-primary btn-sm"
                                  onClick={() => handleSubmitNote(etudiant.id)}
                                  disabled={!noteValues[etudiant.id]}
                                >
                                  {existingNote !== null ? 'Modifier' : 'Attribuer'}
                                </button>
                              </td>
                            )}
                          </tr>
                        );
                      })}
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

export default CourseDetailPage;
