import React, { useEffect, useState } from 'react';
import { getAllPayments, getAllTransactions } from '../services/paymentService';
import { Payment, Transaction } from '../types/Payment';

const AdminPaymentsPage: React.FC = () => {
  const [payments, setPayments] = useState<Payment[]>([]);
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [activeTab, setActiveTab] = useState<'payments' | 'transactions'>('payments');

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    setLoading(true);
    setError(null);
    try {
      const [paymentsRes, transactionsRes] = await Promise.all([
        getAllPayments(),
        getAllTransactions()
      ]);
      setPayments(paymentsRes.data);
      setTransactions(transactionsRes.data);
    } catch (err: any) {
      console.error('Error fetching data:', err);
      if (err.response?.status === 0 || err.code === 'ERR_NETWORK') {
        setError('Erreur de connexion au service de paiement. Vérifiez que le service est démarré sur le port 8084.');
      } else if (err.response?.status === 403) {
        setError('Accès refusé. Seuls les administrateurs peuvent accéder à cette page.');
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

  const getTransactionTypeBadge = (type: string) => {
    const badges: Record<string, string> = {
      'PAYMENT': 'bg-success',
      'REFUND': 'bg-warning text-dark'
    };
    const labels: Record<string, string> = {
      'PAYMENT': 'Paiement',
      'REFUND': 'Remboursement'
    };
    return <span className={`badge ${badges[type] || 'bg-secondary'}`}>{labels[type] || type}</span>;
  };

  const getPaymentMethodIcon = (method: string) => {
    const icons: Record<string, string> = {
      'CARD': 'bi-credit-card',
      'CASH': 'bi-cash',
      'BANK_TRANSFER': 'bi-bank',
      'CHECK': 'bi-file-text',
      'ONLINE': 'bi-globe'
    };
    const labels: Record<string, string> = {
      'CARD': 'Carte',
      'CASH': 'Espèces',
      'BANK_TRANSFER': 'Virement',
      'CHECK': 'Chèque',
      'ONLINE': 'En ligne'
    };
    return (
      <span>
        <i className={`bi ${icons[method] || 'bi-wallet'} me-1`}></i>
        {labels[method] || method}
      </span>
    );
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
  const totalPayments = payments.reduce((sum, p) => sum + p.amount, 0);
  const totalPaid = payments.reduce((sum, p) => sum + p.amountPaid, 0);
  const totalPending = totalPayments - totalPaid;
  const totalTransactions = transactions.reduce((sum, t) => 
    t.transactionType === 'PAYMENT' ? sum + t.amount : sum - t.amount, 0);

  if (loading) {
    return (
      <div className="container py-4">
        <div className="d-flex justify-content-center align-items-center" style={{ minHeight: '400px' }}>
          <div className="spinner-border text-primary" role="status">
            <span className="visually-hidden">Chargement...</span>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="container-fluid py-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <div>
          <h2 className="mb-1">
            <i className="bi bi-wallet2 me-2"></i>
            Gestion des Paiements
          </h2>
          <p className="text-muted mb-0">Administration des paiements et transactions</p>
        </div>
        <button className="btn btn-outline-primary" onClick={fetchData}>
          <i className="bi bi-arrow-clockwise me-2"></i>
          Actualiser
        </button>
      </div>

      {error && (
        <div className="alert alert-danger d-flex align-items-center" role="alert">
          <i className="bi bi-exclamation-triangle-fill me-2"></i>
          <div>{error}</div>
        </div>
      )}

      {/* Stats Cards */}
      <div className="row g-3 mb-4">
        <div className="col-md-3">
          <div className="card border-0 shadow-sm h-100">
            <div className="card-body">
              <div className="d-flex align-items-center">
                <div className="flex-shrink-0 me-3">
                  <div className="bg-primary bg-opacity-10 rounded-circle p-3">
                    <i className="bi bi-receipt text-primary fs-4"></i>
                  </div>
                </div>
                <div>
                  <h6 className="text-muted mb-1">Total Paiements</h6>
                  <h4 className="mb-0">{payments.length}</h4>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div className="col-md-3">
          <div className="card border-0 shadow-sm h-100">
            <div className="card-body">
              <div className="d-flex align-items-center">
                <div className="flex-shrink-0 me-3">
                  <div className="bg-success bg-opacity-10 rounded-circle p-3">
                    <i className="bi bi-check-circle text-success fs-4"></i>
                  </div>
                </div>
                <div>
                  <h6 className="text-muted mb-1">Montant Encaissé</h6>
                  <h4 className="mb-0 text-success">{formatCurrency(totalPaid)}</h4>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div className="col-md-3">
          <div className="card border-0 shadow-sm h-100">
            <div className="card-body">
              <div className="d-flex align-items-center">
                <div className="flex-shrink-0 me-3">
                  <div className="bg-warning bg-opacity-10 rounded-circle p-3">
                    <i className="bi bi-hourglass-split text-warning fs-4"></i>
                  </div>
                </div>
                <div>
                  <h6 className="text-muted mb-1">Montant En Attente</h6>
                  <h4 className="mb-0 text-warning">{formatCurrency(totalPending)}</h4>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div className="col-md-3">
          <div className="card border-0 shadow-sm h-100">
            <div className="card-body">
              <div className="d-flex align-items-center">
                <div className="flex-shrink-0 me-3">
                  <div className="bg-info bg-opacity-10 rounded-circle p-3">
                    <i className="bi bi-arrow-left-right text-info fs-4"></i>
                  </div>
                </div>
                <div>
                  <h6 className="text-muted mb-1">Transactions</h6>
                  <h4 className="mb-0">{transactions.length}</h4>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Tabs */}
      <ul className="nav nav-tabs mb-4">
        <li className="nav-item">
          <button
            className={`nav-link ${activeTab === 'payments' ? 'active' : ''}`}
            onClick={() => setActiveTab('payments')}
          >
            <i className="bi bi-receipt me-2"></i>
            Paiements ({payments.length})
          </button>
        </li>
        <li className="nav-item">
          <button
            className={`nav-link ${activeTab === 'transactions' ? 'active' : ''}`}
            onClick={() => setActiveTab('transactions')}
          >
            <i className="bi bi-arrow-left-right me-2"></i>
            Transactions ({transactions.length})
          </button>
        </li>
      </ul>

      {/* Payments Tab */}
      {activeTab === 'payments' && (
        <div className="card border-0 shadow-sm">
          <div className="card-header bg-white py-3">
            <h5 className="mb-0">
              <i className="bi bi-list-ul me-2"></i>
              Liste des Paiements
            </h5>
          </div>
          <div className="card-body p-0">
            {payments.length === 0 ? (
              <div className="text-center py-5">
                <i className="bi bi-inbox display-1 text-muted"></i>
                <p className="text-muted mt-3">Aucun paiement enregistré</p>
              </div>
            ) : (
              <div className="table-responsive">
                <table className="table table-hover mb-0">
                  <thead className="table-light">
                    <tr>
                      <th>ID</th>
                      <th>Étudiant</th>
                      <th>Type</th>
                      <th>Description</th>
                      <th className="text-end">Montant</th>
                      <th className="text-end">Payé</th>
                      <th>Statut</th>
                      <th>Date</th>
                    </tr>
                  </thead>
                  <tbody>
                    {payments.map((payment) => (
                      <tr key={payment.id}>
                        <td><span className="badge bg-secondary">#{payment.id}</span></td>
                        <td>
                          <div>
                            <strong>{payment.studentName}</strong>
                            <br />
                            <small className="text-muted">ID: {payment.studentId}</small>
                          </div>
                        </td>
                        <td>{getPaymentTypeBadge(payment.paymentType)}</td>
                        <td>
                          <small>{payment.description || '-'}</small>
                        </td>
                        <td className="text-end fw-bold">{formatCurrency(payment.amount)}</td>
                        <td className="text-end text-success">{formatCurrency(payment.amountPaid)}</td>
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
          <div className="card-header bg-white py-3">
            <h5 className="mb-0">
              <i className="bi bi-arrow-left-right me-2"></i>
              Historique des Transactions
            </h5>
          </div>
          <div className="card-body p-0">
            {transactions.length === 0 ? (
              <div className="text-center py-5">
                <i className="bi bi-inbox display-1 text-muted"></i>
                <p className="text-muted mt-3">Aucune transaction enregistrée</p>
              </div>
            ) : (
              <div className="table-responsive">
                <table className="table table-hover mb-0">
                  <thead className="table-light">
                    <tr>
                      <th>Référence</th>
                      <th>Étudiant ID</th>
                      <th>Type</th>
                      <th>Méthode</th>
                      <th className="text-end">Montant</th>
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
                          <span className="badge bg-secondary">#{transaction.studentId}</span>
                        </td>
                        <td>{getTransactionTypeBadge(transaction.transactionType)}</td>
                        <td>{getPaymentMethodIcon(transaction.paymentMethod)}</td>
                        <td className={`text-end fw-bold ${transaction.transactionType === 'PAYMENT' ? 'text-success' : 'text-warning'}`}>
                          {transaction.transactionType === 'PAYMENT' ? '+' : '-'}
                          {formatCurrency(transaction.amount)}
                        </td>
                        <td>
                          <small>{transaction.notes || '-'}</small>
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
  );
};

export default AdminPaymentsPage;
