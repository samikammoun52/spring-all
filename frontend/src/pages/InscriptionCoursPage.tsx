import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getCoursDisponibles, inscrireAuCours } from '../services/courseService.ts';
import { Course } from '../types/Course.ts';

const InscriptionCoursPage: React.FC = () => {
  const [courses, setCourses] = useState<Course[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [inscribing, setInscribing] = useState<number | null>(null);

  const fetchCourses = () => {
    setLoading(true);
    getCoursDisponibles()
      .then((res) => {
        const data = res.data;
        if (Array.isArray(data)) {
          setCourses(data);
        } else if (data && Array.isArray(data.content)) {
          setCourses(data.content);
        } else {
          setCourses([]);
        }
      })
      .catch((err) => {
        console.error('Error fetching available courses:', err);
        setError('Erreur lors du chargement des cours disponibles');
        setCourses([]);
      })
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    fetchCourses();
  }, []);

  const handleInscrire = async (coursId: number, coursTitre: string) => {
    setInscribing(coursId);
    setError(null);
    setSuccess(null);
    
    try {
      await inscrireAuCours(coursId);
      setSuccess(`Inscription au cours "${coursTitre}" réussie !`);
      // Refresh the list to remove the course from available list
      fetchCourses();
    } catch (err: any) {
      setError(err.response?.data?.error || 'Erreur lors de l\'inscription');
    } finally {
      setInscribing(null);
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
      <div className="row">
        <div className="col-12">
          {/* Breadcrumb */}
          <nav aria-label="breadcrumb" className="mb-3">
            <ol className="breadcrumb">
              <li className="breadcrumb-item">
                <Link to="/etudiant/dashboard">Dashboard</Link>
              </li>
              <li className="breadcrumb-item">
                <Link to="/courses">Mes Cours</Link>
              </li>
              <li className="breadcrumb-item active" aria-current="page">Inscription</li>
            </ol>
          </nav>

          {/* Alerts */}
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

          {/* Main Card */}
          <div className="card border-0 shadow-sm">
            <div className="card-header bg-white border-0 d-flex justify-content-between align-items-center">
              <div>
                <h5 className="mb-0">Cours Disponibles</h5>
                <small className="text-muted">Choisissez les cours auxquels vous souhaitez vous inscrire</small>
              </div>
              <span className="badge bg-info">{courses.length} cours disponibles</span>
            </div>
            <div className="card-body">
              {courses.length === 0 ? (
                <div className="text-center py-5">
                  <div className="mb-3">
                    <i className="bi bi-check-circle text-success" style={{ fontSize: '3rem' }}></i>
                  </div>
                  <h5 className="text-muted">Aucun cours disponible</h5>
                  <p className="text-muted mb-4">
                    Vous êtes déjà inscrit à tous les cours ouverts ou aucun cours n'est actuellement ouvert aux inscriptions.
                  </p>
                  <Link to="/courses" className="btn btn-primary">
                    Voir mes inscriptions
                  </Link>
                </div>
              ) : (
                <div className="row g-4">
                  {courses.map((course) => (
                    <div key={course.id} className="col-md-6 col-lg-4">
                      <div className="card h-100 border">
                        <div className="card-body">
                          <div className="d-flex justify-content-between align-items-start mb-2">
                            <span className="badge bg-secondary">{course.code}</span>
                            <span className="badge bg-success">
                              {course.placesDisponibles} places
                            </span>
                          </div>
                          <h6 className="card-title">{course.titre}</h6>
                          <p className="card-text text-muted small">
                            {course.description || 'Aucune description disponible.'}
                          </p>
                          <div className="mb-3">
                            <small className="text-muted d-block">
                              <strong>Formateur:</strong> {course.formateurNom || (course.formateur ? `${course.formateur.prenom} ${course.formateur.nom}` : 'Non assigné')}
                            </small>
                            {course.dateDebut && (
                              <small className="text-muted d-block">
                                <strong>Début:</strong> {new Date(course.dateDebut).toLocaleDateString('fr-FR')}
                              </small>
                            )}
                            {course.dateFin && (
                              <small className="text-muted d-block">
                                <strong>Fin:</strong> {new Date(course.dateFin).toLocaleDateString('fr-FR')}
                              </small>
                            )}
                          </div>
                        </div>
                        <div className="card-footer bg-transparent border-top-0">
                          <button
                            className="btn btn-primary w-100"
                            onClick={() => handleInscrire(course.id, course.titre)}
                            disabled={inscribing === course.id}
                          >
                            {inscribing === course.id ? (
                              <>
                                <span className="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>
                                Inscription...
                              </>
                            ) : (
                              "S'inscrire"
                            )}
                          </button>
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default InscriptionCoursPage;
