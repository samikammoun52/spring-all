import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getMyPayments, getMyTransactions } from '../services/paymentService';
import { Payment, Transaction } from '../types/Payment';
import { useAuth } from '../hooks/useAuth';

const MesPaymentsPage: React.FC = () => {
  const { user } = useAuth();
  const [payments, setPayments] = useState<Payment[]>([]);
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [activeTab, setActiveTab] = useState<'payments' | 'transactions'>('payments');

  useEffect(() => {
    if (user?.id) {
      fetchData();
    }
  }, [user]);

  const fetchData = async () => {
    if (!user?.id) {
      setError('ID étudiant non trouvé');
      setLoading(false);
      return;
    }

    setLoading(true);
    setError(null);
    try {
      const [paymentsRes, transactionsRes] = await Promise.all([
        getMyPayments(user.id),
        getMyTransactions(user.id)
      ]);
      setPayments(paymentsRes.data);
      setTransactions(transactionsRes.data);
    } catch (err: any) {
      console.error('Error fetching payment data:', err);
      if (err.response?.status === 0 || err.code === 'ERR_NETWORK') {
        setError('Erreur de connexion au service de paiement. Vérifiez que le service est démarré sur le port 8084.');
      } else {
        setError(err.response?.data?.message || 'Erreur lors du chargement des données');
      }
    } finally {
      setLoading(false);
    }
  };

  const getStatusBadge = (status: string) => {
    const badges: Record<string, string> = {
      'PENDING': 'bg-warning text-dark',
      'PARTIAL': 'bg-info',
      'PAID': 'bg-success',
      'OVERDUE': 'bg-danger',
      'CANCELLED': 'bg-secondary'
    };
    const labels: Record<string, string> = {
      'PENDING': 'En attente',
      'PARTIAL': 'Partiel',
      'PAID': 'Payé',
      'OVERDUE': 'En retard',
      'CANCELLED': 'Annulé'
    };
    return <span className={`badge ${badges[status] || 'bg-secondary'}`}>{labels[status] || status}</span>;
  };

  const getPaymentTypeBadge = (type: string) => {
    const labels: Record<string, string> = {
      'COURSE': 'Cours',
      'TUITION': 'Frais scolarité',
      'REGISTRATION': 'Inscription',
      'OTHER': 'Autre'
    };
    return labels[type] || type;
  };

  const getPaymentMethodIcon = (method: string) => {
    const icons: Record<string, string> = {
      'CARD': 'bi-credit-card',
      'CASH': 'bi-cash',
      'BANK_TRANSFER': 'bi-bank',
      'CHECK': 'bi-file-text',
      'ONLINE': 'bi-globe'
    };
    return icons[method] || 'bi-wallet';
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('fr-FR', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  const formatCurrency = (amount: number) => {
    return `${amount.toFixed(2)} TND`;
  };

  // Calculate totals
  const totalPaid = payments
    .filter(p => p.status === 'PAID')
    .reduce((sum, p) => sum + p.amount, 0);
  const totalPending = payments
    .filter(p => p.status === 'PENDING' || p.status === 'PARTIAL')
    .reduce((sum, p) => sum + (p.amount - p.amountPaid), 0);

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
              <li className="breadcrumb-item active" aria-current="page">Mes Paiements</li>
            </ol>
          </nav>

          {/* Error Alert */}
          {error && (
            <div className="alert alert-danger alert-dismissible fade show" role="alert">
              <i className="bi bi-exclamation-triangle me-2"></i>
              {error}
              <button type="button" className="btn-close" onClick={() => setError(null)}></button>
            </div>
          )}

          {/* Summary Cards */}
          <div className="row g-3 mb-4">
            <div className="col-md-4">
              <div className="card border-0 shadow-sm bg-success text-white">
                <div className="card-body">
                  <div className="d-flex justify-content-between align-items-center">
                    <div>
                      <h6 className="mb-0">Total Payé</h6>
                      <h3 className="mb-0">{formatCurrency(totalPaid)}</h3>
                    </div>
                    <i className="bi bi-check-circle" style={{ fontSize: '2rem' }}></i>
                  </div>
                </div>
              </div>
            </div>
            <div className="col-md-4">
              <div className="card border-0 shadow-sm bg-warning text-dark">
                <div className="card-body">
                  <div className="d-flex justify-content-between align-items-center">
                    <div>
                      <h6 className="mb-0">En Attente</h6>
                      <h3 className="mb-0">{formatCurrency(totalPending)}</h3>
                    </div>
                    <i className="bi bi-hourglass-split" style={{ fontSize: '2rem' }}></i>
                  </div>
                </div>
              </div>
            </div>
            <div className="col-md-4">
              <div className="card border-0 shadow-sm bg-info text-white">
                <div className="card-body">
                  <div className="d-flex justify-content-between align-items-center">
                    <div>
                      <h6 className="mb-0">Transactions</h6>
                      <h3 className="mb-0">{transactions.length}</h3>
                    </div>
                    <i className="bi bi-receipt" style={{ fontSize: '2rem' }}></i>
                  </div>
                </div>
              </div>
            </div>
          </div>

          {/* Tabs */}
          <ul className="nav nav-tabs mb-3">
            <li className="nav-item">
              <button
                className={`nav-link ${activeTab === 'payments' ? 'active' : ''}`}
                onClick={() => setActiveTab('payments')}
              >
                <i className="bi bi-credit-card me-2"></i>
                Mes Paiements ({payments.length})
              </button>
            </li>
            <li className="nav-item">
              <button
                className={`nav-link ${activeTab === 'transactions' ? 'active' : ''}`}
                onClick={() => setActiveTab('transactions')}
              >
                <i className="bi bi-receipt me-2"></i>
                Historique Transactions ({transactions.length})
              </button>
            </li>
          </ul>

          {/* Payments Tab */}
          {activeTab === 'payments' && (
            <div className="card border-0 shadow-sm">
              <div className="card-header bg-white">
                <h5 className="mb-0">
                  <i className="bi bi-credit-card me-2"></i>
                  Mes Paiements
                </h5>
              </div>
              <div className="card-body">
                {payments.length === 0 ? (
                  <div className="text-center py-5">
                    <i className="bi bi-inbox text-muted" style={{ fontSize: '3rem' }}></i>
                    <p className="text-muted mt-3">Aucun paiement trouvé</p>
                  </div>
                ) : (
                  <div className="table-responsive">
                    <table className="table table-hover">
                      <thead className="table-light">
                        <tr>
                          <th>Description</th>
                          <th>Type</th>
                          <th>Montant</th>
                          <th>Payé</th>
                          <th>Reste</th>
                          <th>Statut</th>
                          <th>Date</th>
                        </tr>
                      </thead>
                      <tbody>
                        {payments.map((payment) => (
                          <tr key={payment.id}>
                            <td>
                              <strong>{payment.description || 'Paiement'}</strong>
                              {payment.courseName && (
                                <small className="d-block text-muted">{payment.courseName}</small>
                              )}
                            </td>
                            <td>{getPaymentTypeBadge(payment.paymentType)}</td>
                            <td className="fw-bold">{formatCurrency(payment.amount)}</td>
                            <td className="text-success">{formatCurrency(payment.amountPaid)}</td>
                            <td className="text-danger">
                              {formatCurrency(payment.amount - payment.amountPaid)}
                            </td>
                            <td>{getStatusBadge(payment.status)}</td>
                            <td>
                              <small>{formatDate(payment.createdAt)}</small>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>
            </div>
          )}

          {/* Transactions Tab */}
          {activeTab === 'transactions' && (
            <div className="card border-0 shadow-sm">
              <div className="card-header bg-white">
                <h5 className="mb-0">
                  <i className="bi bi-receipt me-2"></i>
                  Historique des Transactions
                </h5>
              </div>
              <div className="card-body">
                {transactions.length === 0 ? (
                  <div className="text-center py-5">
                    <i className="bi bi-inbox text-muted" style={{ fontSize: '3rem' }}></i>
                    <p className="text-muted mt-3">Aucune transaction trouvée</p>
                  </div>
                ) : (
                  <div className="table-responsive">
                    <table className="table table-hover">
                      <thead className="table-light">
                        <tr>
                          <th>Référence</th>
                          <th>Type</th>
                          <th>Montant</th>
                          <th>Méthode</th>
                          <th>Notes</th>
                          <th>Date</th>
                        </tr>
                      </thead>
                      <tbody>
                        {transactions.map((transaction) => (
                          <tr key={transaction.id}>
                            <td>
                              <code>{transaction.referenceNumber}</code>
                            </td>
                            <td>
                              {transaction.transactionType === 'PAYMENT' ? (
                                <span className="badge bg-success">Paiement</span>
                              ) : (
                                <span className="badge bg-warning text-dark">Remboursement</span>
                              )}
                            </td>
                            <td className={transaction.transactionType === 'PAYMENT' ? 'text-success fw-bold' : 'text-warning fw-bold'}>
                              {transaction.transactionType === 'PAYMENT' ? '+' : '-'}
                              {formatCurrency(transaction.amount)}
                            </td>
                            <td>
                              <i className={`bi ${getPaymentMethodIcon(transaction.paymentMethod)} me-2`}></i>
                              {transaction.paymentMethod}
                            </td>
                            <td>
                              <small className="text-muted">{transaction.notes || '-'}</small>
                            </td>
                            <td>
                              <small>{formatDate(transaction.transactionDate)}</small>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default MesPaymentsPage;
