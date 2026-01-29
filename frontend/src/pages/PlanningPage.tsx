import React, { useEffect, useState, useMemo } from 'react';
import { getPlannings, getMesSeances, getMesSeancesFormateur } from '../services/planningService.ts';
import { Planning } from '../types/Planning.ts';
import { useAuth } from '../hooks/useAuth.ts';

const PlanningPage: React.FC = () => {
  const { user } = useAuth();
  const [plannings, setPlannings] = useState<Planning[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  
  // Filters
  const [filterDate, setFilterDate] = useState<string>('');
  const [filterCours, setFilterCours] = useState<string>('');
  const [filterSalle, setFilterSalle] = useState<string>('');
  const [filterType, setFilterType] = useState<string>('');

  const isEtudiant = user?.roles?.some(role => role === 'ROLE_ETUDIANT' || role === 'ETUDIANT');
  const isFormateur = user?.roles?.some(role => role === 'ROLE_FORMATEUR' || role === 'FORMATEUR');
  const isAdmin = user?.roles?.some(role => role === 'ROLE_ADMIN' || role === 'ADMIN');

  useEffect(() => {
    if (!user) return;
    
    // Students get only their enrolled courses' planning
    // Formateurs get only their own courses' planning
    let fetchFn;
    if (isEtudiant) {
      fetchFn = getMesSeances;
    } else if (isFormateur && !isAdmin) {
      fetchFn = getMesSeancesFormateur;
    } else {
      fetchFn = getPlannings;
    }
    
    fetchFn()
      .then((res) => {
        const data = res.data;
        if (Array.isArray(data)) {
          setPlannings(data);
        } else if (data && Array.isArray(data.content)) {
          setPlannings(data.content);
        } else {
          setPlannings([]);
          console.error('Unexpected API response format:', data);
        }
      })
      .catch((err) => {
        console.error('Error fetching planning:', err);
        setError('Erreur lors du chargement du planning');
        setPlannings([]);
      })
      .finally(() => setLoading(false));
  }, [user, isEtudiant, isFormateur, isAdmin]);

  // Get unique values for filter dropdowns
  const coursOptions = useMemo(() => {
    const unique = new Set<string>();
    plannings.forEach(p => {
      const coursName = p.coursCode ? `${p.coursCode} - ${p.coursTitre}` : (p.cours ? `${p.cours.code} - ${p.cours.titre}` : '');
      if (coursName) unique.add(coursName);
    });
    return Array.from(unique).sort();
  }, [plannings]);

  const salleOptions = useMemo(() => {
    const unique = new Set<string>();
    plannings.forEach(p => {
      const salleName = p.salleNom || p.salle?.nom;
      if (salleName) unique.add(salleName);
    });
    return Array.from(unique).sort();
  }, [plannings]);

  const typeOptions = useMemo(() => {
    const unique = new Set<string>();
    plannings.forEach(p => {
      if (p.typeSeance) unique.add(p.typeSeance);
    });
    return Array.from(unique).sort();
  }, [plannings]);

  // Apply filters
  const filteredPlannings = useMemo(() => {
    return plannings.filter(p => {
      // Date filter
      if (filterDate && p.dateSeance !== filterDate) return false;
      
      // Course filter
      if (filterCours) {
        const coursName = p.coursCode ? `${p.coursCode} - ${p.coursTitre}` : (p.cours ? `${p.cours.code} - ${p.cours.titre}` : '');
        if (coursName !== filterCours) return false;
      }
      
      // Salle filter
      if (filterSalle) {
        const salleName = p.salleNom || p.salle?.nom || '';
        if (salleName !== filterSalle) return false;
      }
      
      // Type filter
      if (filterType && p.typeSeance !== filterType) return false;
      
      return true;
    }).sort((a, b) => {
      // Sort by date then time
      const dateCompare = a.dateSeance.localeCompare(b.dateSeance);
      if (dateCompare !== 0) return dateCompare;
      return a.heureDebut.localeCompare(b.heureDebut);
    });
  }, [plannings, filterDate, filterCours, filterSalle, filterType]);

  const clearFilters = () => {
    setFilterDate('');
    setFilterCours('');
    setFilterSalle('');
    setFilterType('');
  };

  const hasActiveFilters = filterDate || filterCours || filterSalle || filterType;

  const getTypeBadgeClass = (type: string | undefined) => {
    switch (type?.toLowerCase()) {
      case 'cours magistral':
      case 'cours':
        return 'bg-primary';
      case 'tp':
        return 'bg-success';
      case 'td':
        return 'bg-info';
      case 'examen':
        return 'bg-danger';
      default:
        return 'bg-secondary';
    }
  };

  const formatDate = (dateStr: string) => {
    const date = new Date(dateStr);
    return date.toLocaleDateString('fr-FR', { 
      weekday: 'long', 
      year: 'numeric', 
      month: 'long', 
      day: 'numeric' 
    });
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
          {/* Filters Card */}
          <div className="card border-0 shadow-sm mb-4">
            <div className="card-header bg-white border-0">
              <h6 className="mb-0">Filtres</h6>
            </div>
            <div className="card-body">
              <div className="row g-3">
                <div className="col-md-3">
                  <label className="form-label small text-muted">Date</label>
                  <input
                    type="date"
                    className="form-control"
                    value={filterDate}
                    onChange={(e) => setFilterDate(e.target.value)}
                  />
                </div>
                <div className="col-md-3">
                  <label className="form-label small text-muted">Cours</label>
                  <select
                    className="form-select"
                    value={filterCours}
                    onChange={(e) => setFilterCours(e.target.value)}
                  >
                    <option value="">Tous les cours</option>
                    {coursOptions.map(c => (
                      <option key={c} value={c}>{c}</option>
                    ))}
                  </select>
                </div>
                <div className="col-md-3">
                  <label className="form-label small text-muted">Salle</label>
                  <select
                    className="form-select"
                    value={filterSalle}
                    onChange={(e) => setFilterSalle(e.target.value)}
                  >
                    <option value="">Toutes les salles</option>
                    {salleOptions.map(s => (
                      <option key={s} value={s}>{s}</option>
                    ))}
                  </select>
                </div>
                <div className="col-md-3">
                  <label className="form-label small text-muted">Type</label>
                  <select
                    className="form-select"
                    value={filterType}
                    onChange={(e) => setFilterType(e.target.value)}
                  >
                    <option value="">Tous les types</option>
                    {typeOptions.map(t => (
                      <option key={t} value={t}>{t}</option>
                    ))}
                  </select>
                </div>
              </div>
              {hasActiveFilters && (
                <div className="mt-3">
                  <button className="btn btn-outline-secondary btn-sm" onClick={clearFilters}>
                    Effacer les filtres
                  </button>
                </div>
              )}
            </div>
          </div>

          {/* Planning Card */}
          <div className="card border-0 shadow-sm">
            <div className="card-header bg-white border-0 d-flex justify-content-between align-items-center">
              <div>
                <h5 className="mb-0">{isEtudiant ? 'Mon Planning' : 'Planning Général'}</h5>
                {isEtudiant && (
                  <small className="text-muted">Séances de vos cours inscrits uniquement</small>
                )}
              </div>
              <div>
                <span className="badge bg-primary me-2">{filteredPlannings.length} séances</span>
                {hasActiveFilters && (
                  <span className="badge bg-warning text-dark">Filtré</span>
                )}
              </div>
            </div>
            <div className="card-body">
              {filteredPlannings.length === 0 ? (
                <div className="text-center py-4">
                  <p className="text-muted mb-0">
                    {hasActiveFilters 
                      ? "Aucune séance ne correspond aux filtres sélectionnés." 
                      : isEtudiant 
                        ? "Aucune séance planifiée pour vos cours. Inscrivez-vous à des cours pour voir leur planning."
                        : "Aucune séance planifiée."}
                  </p>
                  {hasActiveFilters && (
                    <button className="btn btn-link" onClick={clearFilters}>
                      Effacer les filtres
                    </button>
                  )}
                </div>
              ) : (
                <div className="table-responsive">
                  <table className="table table-hover align-middle">
                    <thead className="table-light">
                      <tr>
                        <th>Date</th>
                        <th>Horaire</th>
                        <th>Cours</th>
                        <th>Formateur</th>
                        <th>Salle</th>
                        <th>Type</th>
                        <th>Statut</th>
                      </tr>
                    </thead>
                    <tbody>
                      {filteredPlannings.map((planning) => (
                        <tr key={planning.id}>
                          <td>
                            <div className="fw-semibold">{formatDate(planning.dateSeance)}</div>
                          </td>
                          <td>
                            <span className="badge bg-light text-dark">
                              {planning.heureDebut} - {planning.heureFin}
                            </span>
                          </td>
                          <td>
                            <div className="fw-semibold">
                              {planning.coursCode || planning.cours?.code || '-'}
                            </div>
                            <small className="text-muted">
                              {planning.coursTitre || planning.cours?.titre || ''}
                            </small>
                          </td>
                          <td>
                            {planning.formateurNom || '-'}
                          </td>
                          <td>
                            <span className="badge bg-secondary">
                              {planning.salleNom || planning.salle?.nom || '-'}
                            </span>
                          </td>
                          <td>
                            <span className={`badge ${getTypeBadgeClass(planning.typeSeance)}`}>
                              {planning.typeSeance || 'Non défini'}
                            </span>
                          </td>
                          <td>
                            {planning.estConfirme ? (
                              <span className="badge bg-success">Confirmé</span>
                            ) : (
                              <span className="badge bg-warning text-dark">En attente</span>
                            )}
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

export default PlanningPage;
