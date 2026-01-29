import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getCourses, getMesCours, getMesCoursFormateur, desinscrireDuCours } from '../services/courseService.ts';
import { Course } from '../types/Course.ts';
import { useAuth } from '../hooks/useAuth.ts';

const CoursesPage: React.FC = () => {
  const { user } = useAuth();
  const [courses, setCourses] = useState<Course[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const isEtudiant = user?.roles?.some(role => role === 'ROLE_ETUDIANT' || role === 'ETUDIANT');
  const isFormateur = user?.roles?.some(role => role === 'ROLE_FORMATEUR' || role === 'FORMATEUR');

  const fetchCourses = () => {
    setLoading(true);
    let fetchFn;
    if (isEtudiant) {
      fetchFn = getMesCours;
    } else if (isFormateur) {
      fetchFn = getMesCoursFormateur;
    } else {
      fetchFn = getCourses;
    }
    
    fetchFn()
      .then((res) => {
        const data = res.data;
        if (Array.isArray(data)) {
          setCourses(data);
        } else if (data && Array.isArray(data.content)) {
          setCourses(data.content);
        } else {
          setCourses([]);
          console.error('Unexpected API response format:', data);
        }
      })
      .catch((err) => {
        console.error('Error fetching courses:', err);
        setError('Erreur lors du chargement des cours');
        setCourses([]);
      })
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    if (user) {
      fetchCourses();
    }
  }, [user, isEtudiant, isFormateur]);

  const handleDesinscrire = async (coursId: number) => {
    if (window.confirm('Voulez-vous vraiment vous désinscrire de ce cours ?')) {
      try {
        await desinscrireDuCours(coursId);
        fetchCourses();
      } catch (err: any) {
        setError(err.response?.data?.error || 'Erreur lors de la désinscription');
      }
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

  if (error) {
    return (
      <div className="container-fluid" style={{ paddingTop: '80px' }}>
        <div className="alert alert-danger alert-dismissible fade show" role="alert">
          {error}
          <button type="button" className="btn-close" onClick={() => setError(null)}></button>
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
              <h5 className="mb-0">{isEtudiant ? 'Mes Inscriptions' : 'Tous les Cours'}</h5>
              <div className="d-flex gap-2 align-items-center">
                <span className="badge bg-primary">{courses.length} cours</span>
                {isEtudiant && (
                  <Link to="/etudiant/inscription" className="btn btn-success btn-sm">
                    S'inscrire à un cours
                  </Link>
                )}
              </div>
            </div>
            <div className="card-body">
              {courses.length === 0 ? (
                <div className="text-center py-4">
                  <p className="text-muted mb-3">
                    {isEtudiant 
                      ? "Vous n'êtes inscrit à aucun cours pour le moment." 
                      : "Aucun cours disponible."}
                  </p>
                  {isEtudiant && (
                    <Link to="/etudiant/inscription" className="btn btn-primary">
                      Découvrir les cours disponibles
                    </Link>
                  )}
                </div>
              ) : (
                <div className="table-responsive">
                  <table className="table table-hover">
                    <thead>
                      <tr>
                        <th>Code</th>
                        <th>Titre</th>
                        <th>Formateur</th>
                        <th>Places</th>
                        <th>Statut</th>
                        <th>Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      {courses.map((course) => (
                        <tr key={course.id}>
                          <td><span className="badge bg-secondary">{course.code}</span></td>
                          <td>{course.titre}</td>
                          <td>{course.formateurNom || (course.formateur ? `${course.formateur.prenom} ${course.formateur.nom}` : '-')}</td>
                          <td>{course.placesDisponibles}</td>
                          <td>
                            {course.estOuvertInscription ? 
                              <span className="badge bg-success">Ouvert</span> : 
                              <span className="badge bg-danger">Fermé</span>
                            }
                          </td>
                          <td>
                            <div className="d-flex gap-2">
                              {(isFormateur || !isEtudiant) && (
                                <Link to={`/courses/${course.id}`} className="btn btn-outline-primary btn-sm">
                                  Voir détails
                                </Link>
                              )}
                              {isEtudiant && (
                                <button 
                                  className="btn btn-outline-danger btn-sm"
                                  onClick={() => handleDesinscrire(course.id)}
                                >
                                  Se désinscrire
                                </button>
                              )}
                            </div>
                          </td>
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

export default CoursesPage;
