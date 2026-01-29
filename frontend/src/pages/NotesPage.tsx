import React, { useEffect, useState, useMemo } from 'react';
import { getNotes, getMesNotesFormateur, getMesNotesEtudiant } from '../services/noteService.ts';
import { Note } from '../types/Note.ts';
import { useAuth } from '../hooks/useAuth.ts';

const NotesPage: React.FC = () => {
  const { user } = useAuth();
  const [notes, setNotes] = useState<Note[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [filterCours, setFilterCours] = useState<string>('');

  const isEtudiant = user?.roles?.some(role => role === 'ROLE_ETUDIANT' || role === 'ETUDIANT');
  const isFormateur = user?.roles?.some(role => role === 'ROLE_FORMATEUR' || role === 'FORMATEUR');
  const isAdmin = user?.roles?.some(role => role === 'ROLE_ADMIN' || role === 'ADMIN');

  useEffect(() => {
    let fetchFn;
    if (isFormateur && !isAdmin) {
      fetchFn = getMesNotesFormateur;
    } else if (isEtudiant) {
      fetchFn = getMesNotesEtudiant;
    } else {
      // Admin sees all notes
      fetchFn = getNotes;
    }
    
    fetchFn()
      .then((res) => {
        const data = res.data;
        if (Array.isArray(data)) {
          setNotes(data);
        } else if (data && Array.isArray(data.content)) {
          setNotes(data.content);
        } else {
          setNotes([]);
          console.error('Unexpected API response format:', data);
        }
      })
      .catch((err) => {
        console.error('Error fetching notes:', err);
        setError('Erreur lors du chargement des notes');
        setNotes([]);
      })
      .finally(() => setLoading(false));
  }, [user, isFormateur, isAdmin, isEtudiant]);

  // Get unique course options
  const coursOptions = useMemo(() => {
    const unique = new Set<string>();
    notes.forEach(n => {
      if (n.cours) unique.add(`${n.cours.code} - ${n.cours.titre}`);
    });
    return Array.from(unique).sort();
  }, [notes]);

  // Filter notes by selected course
  const filteredNotes = useMemo(() => {
    if (!filterCours) return notes;
    return notes.filter(n => n.cours && `${n.cours.code} - ${n.cours.titre}` === filterCours);
  }, [notes, filterCours]);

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
              <h5 className="mb-0">Mes Notes</h5>
              <span className="badge bg-primary">{filteredNotes.length} notes</span>
            </div>
            <div className="card-body">
              {/* Course filter dropdown */}
              <div className="mb-3">
                <label className="form-label small text-muted">Filtrer par cours</label>
                <select
                  className="form-select"
                  value={filterCours}
                  onChange={e => setFilterCours(e.target.value)}
                >
                  <option value="">Tous les cours</option>
                  {coursOptions.map(c => (
                    <option key={c} value={c}>{c}</option>
                  ))}
                </select>
              </div>
              {filteredNotes.length === 0 ? (
                <p className="text-muted mb-0">Aucune note disponible.</p>
              ) : (
                <div className="table-responsive">
                  <table className="table table-hover">
                    <thead>
                      <tr>
                        <th>Cours</th>
                        <th>Note</th>
                        <th>Date</th>
                      </tr>
                    </thead>
                    <tbody>
                      {filteredNotes.map((note) => (
                        <tr key={note.id}>
                          <td>{note.cours ? `${note.cours.code} - ${note.cours.titre}` : '-'}</td>
                          <td><span className="badge bg-info">{note.valeur}/20</span></td>
                          <td>{note.dateAttribution}</td>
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

export default NotesPage;
