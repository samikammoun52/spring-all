import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getCoursDisponibles, inscrireAuCours } from '../services/courseService';
import { createAndPayForCourse } from '../services/paymentService';
import { Course } from '../types/Course';
import { useAuth } from '../hooks/useAuth';

interface PaymentModalProps {
  course: Course;
  onClose: () => void;
  onConfirm: (paymentMethod: string) => Promise<void>;
  loading: boolean;
}

const PaymentModal: React.FC<PaymentModalProps> = ({ course, onClose, onConfirm, loading }) => {
  const [paymentMethod, setPaymentMethod] = useState<string>('CARD');

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onConfirm(paymentMethod);
  };

  return (
    <div className="modal show d-block" style={{ backgroundColor: 'rgba(0,0,0,0.5)' }}>
      <div className="modal-dialog modal-dialog-centered">
        <div className="modal-content">
          <div className="modal-header bg-primary text-white">
            <h5 className="modal-title">
              <i className="bi bi-credit-card me-2"></i>
              Paiement requis
            </h5>
            <button type="button" className="btn-close btn-close-white" onClick={onClose} disabled={loading}></button>
          </div>
          <form onSubmit={handleSubmit}>
            <div className="modal-body">
              <div className="alert alert-info">
                <i className="bi bi-info-circle me-2"></i>
                Le paiement est obligatoire pour s'inscrire à ce cours.
              </div>
              
              <div className="card mb-3">
                <div className="card-body">
                  <h6 className="card-title">{course.titre}</h6>
                  <p className="card-text text-muted small mb-2">{course.code}</p>
                  <div className="d-flex justify-content-between align-items-center">
                    <span className="text-muted">Frais d'inscription:</span>
                    <span className="h4 mb-0 text-primary">{(course.prix || 100).toFixed(2)} TND</span>
                  </div>
                </div>
              </div>

              <div className="mb-3">
                <label className="form-label fw-bold">Mode de paiement</label>
                <div className="d-grid gap-2">
                  <div className="form-check">
                    <input
                      className="form-check-input"
                      type="radio"
                      name="paymentMethod"
                      id="card"
                      value="CARD"
                      checked={paymentMethod === 'CARD'}
                      onChange={(e) => setPaymentMethod(e.target.value)}
                    />
                    <label className="form-check-label" htmlFor="card">
                      <i className="bi bi-credit-card me-2"></i>
                      Carte bancaire
                    </label>
                  </div>
                  <div className="form-check">
                    <input
                      className="form-check-input"
                      type="radio"
                      name="paymentMethod"
                      id="cash"
                      value="CASH"
                      checked={paymentMethod === 'CASH'}
                      onChange={(e) => setPaymentMethod(e.target.value)}
                    />
                    <label className="form-check-label" htmlFor="cash">
                      <i className="bi bi-cash me-2"></i>
                      Espèces
                    </label>
                  </div>
                  <div className="form-check">
                    <input
                      className="form-check-input"
                      type="radio"
                      name="paymentMethod"
                      id="bank_transfer"
                      value="BANK_TRANSFER"
                      checked={paymentMethod === 'BANK_TRANSFER'}
                      onChange={(e) => setPaymentMethod(e.target.value)}
                    />
                    <label className="form-check-label" htmlFor="bank_transfer">
                      <i className="bi bi-bank me-2"></i>
                      Virement bancaire
                    </label>
                  </div>
                  <div className="form-check">
                    <input
                      className="form-check-input"
                      type="radio"
                      name="paymentMethod"
                      id="online"
                      value="ONLINE"
                      checked={paymentMethod === 'ONLINE'}
                      onChange={(e) => setPaymentMethod(e.target.value)}
                    />
                    <label className="form-check-label" htmlFor="online">
                      <i className="bi bi-globe me-2"></i>
                      Paiement en ligne
                    </label>
                  </div>
                </div>
              </div>
            </div>
            <div className="modal-footer">
              <button type="button" className="btn btn-secondary" onClick={onClose} disabled={loading}>
                Annuler
              </button>
              <button type="submit" className="btn btn-success" disabled={loading}>
                {loading ? (
                  <>
                    <span className="spinner-border spinner-border-sm me-2"></span>
                    Traitement...
                  </>
                ) : (
                  <>
                    <i className="bi bi-check-circle me-2"></i>
                    Payer et s'inscrire
                  </>
                )}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};

const InscriptionCoursPage: React.FC = () => {
  const { user } = useAuth();
  const [courses, setCourses] = useState<Course[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [inscribing, setInscribing] = useState<number | null>(null);
  const [showPaymentModal, setShowPaymentModal] = useState(false);
  const [selectedCourse, setSelectedCourse] = useState<Course | null>(null);
  const [paymentLoading, setPaymentLoading] = useState(false);

  // Get student info from useAuth hook
  const getStudentInfo = () => {
    if (user) {
      return {
        id: user.id,
        name: `${user.prenom || ''} ${user.nom || ''}`.trim() || user.email
      };
    }
    return { id: 0, name: 'Étudiant' };
  };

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

  const handleInscrireClick = (course: Course) => {
    setSelectedCourse(course);
    setShowPaymentModal(true);
    setError(null);
    setSuccess(null);
  };

  const handlePaymentConfirm = async (paymentMethod: string) => {
    if (!selectedCourse) return;
    
    setPaymentLoading(true);
    setError(null);
    
    try {
      const student = getStudentInfo();
      const coursePrice = selectedCourse.prix || 100;
      
      // Step 1: Process payment
      await createAndPayForCourse(
        student.id,
        student.name,
        selectedCourse.id,
        selectedCourse.titre,
        coursePrice,
        paymentMethod
      );
      
      // Step 2: Register for course after successful payment
      await inscrireAuCours(selectedCourse.id);
      
      setSuccess(`Paiement effectué et inscription au cours "${selectedCourse.titre}" réussie !`);
      setShowPaymentModal(false);
      setSelectedCourse(null);
      fetchCourses();
    } catch (err: any) {
      console.error('Payment/inscription error:', err);
      if (err.response?.status === 0 || err.code === 'ERR_NETWORK') {
        setError('Erreur de connexion au service de paiement. Vérifiez que le service est démarré.');
      } else {
        setError(err.response?.data?.message || err.response?.data?.error || 'Erreur lors du paiement ou de l\'inscription');
      }
    } finally {
      setPaymentLoading(false);
    }
  };

  const closePaymentModal = () => {
    setShowPaymentModal(false);
    setSelectedCourse(null);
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
                <small className="text-muted">Choisissez les cours auxquels vous souhaitez vous inscrire (paiement requis)</small>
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
                          {/* Price display */}
                          <div className="mb-3 p-2 bg-light rounded">
                            <div className="d-flex justify-content-between align-items-center">
                              <span className="text-muted small">
                                <i className="bi bi-tag me-1"></i>Prix:
                              </span>
                              <span className="fw-bold text-primary">{(course.prix || 100).toFixed(2)} TND</span>
                            </div>
                          </div>
                        </div>
                        <div className="card-footer bg-transparent border-top-0">
                          <button
                            className="btn btn-primary w-100"
                            onClick={() => handleInscrireClick(course)}
                            disabled={inscribing === course.id}
                          >
                            {inscribing === course.id ? (
                              <>
                                <span className="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>
                                Inscription...
                              </>
                            ) : (
                              <>
                                <i className="bi bi-credit-card me-2"></i>
                                Payer et s'inscrire
                              </>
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

      {/* Payment Modal */}
      {showPaymentModal && selectedCourse && (
        <PaymentModal
          course={selectedCourse}
          onClose={closePaymentModal}
          onConfirm={handlePaymentConfirm}
          loading={paymentLoading}
        />
      )}
    </div>
  );
};

export default InscriptionCoursPage;
