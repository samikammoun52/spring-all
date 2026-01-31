import api from './api';

// ========== Payments ==========

export const getAllPayments = async () => {
  return api.get('/api/payments');
};

export const getPaymentById = async (id: number) => {
  return api.get(`/api/payments/${id}`);
};

export const createPayment = async (payment: {
  studentId: number;
  studentName: string;
  paymentType: string;
  amount: number;
  dueDate?: string;
  academicYear?: string;
  description?: string;
}) => {
  return api.post('/api/payments', payment);
};

export const updatePayment = async (id: number, payment: any) => {
  return api.put(`/api/payments/${id}`, payment);
};

export const deletePayment = async (id: number) => {
  return api.delete(`/api/payments/${id}`);
};

// ========== Student: My Payments/Transactions ==========
// Uses studentId from user context (localStorage user.id)

export const getMyPayments = async (studentId: number) => {
  return api.get(`/api/payments/student/${studentId}`);
};

export const getMyPendingPayments = async (studentId: number) => {
  return api.get(`/api/payments/student/${studentId}/pending`);
};

export const getMyTransactions = async (studentId: number) => {
  return api.get(`/api/transactions/student/${studentId}`);
};

// ========== Payments by Student ==========

export const getPaymentsByStudent = async (studentId: number) => {
  return api.get(`/api/payments/student/${studentId}`);
};

export const getPendingPaymentsByStudent = async (studentId: number) => {
  return api.get(`/api/payments/student/${studentId}/pending`);
};

export const getPaymentsByStudentAndYear = async (studentId: number, academicYear: string) => {
  return api.get(`/api/payments/student/${studentId}/year/${academicYear}`);
};

// ========== Payment Status ==========

export const getPendingPayments = async () => {
  return api.get('/api/payments/pending');
};

export const getPaymentsByStatus = async (status: string) => {
  return api.get(`/api/payments/status/${status}`);
};

// ========== Payment Processing ==========

export const processPayment = async (paymentId: number, data: {
  amount: number;
  paymentMethod: string;
  notes?: string;
}) => {
  return api.post(`/api/payments/${paymentId}/pay`, data);
};

export const processRefund = async (paymentId: number, data: {
  amount: number;
  notes?: string;
}) => {
  return api.post(`/api/payments/${paymentId}/refund`, data);
};

// ========== Transactions ==========

export const getAllTransactions = async () => {
  return api.get('/api/transactions');
};

export const getTransactionById = async (id: number) => {
  return api.get(`/api/transactions/${id}`);
};

export const getTransactionsByPayment = async (paymentId: number) => {
  return api.get(`/api/transactions/payment/${paymentId}`);
};

export const getTransactionsByStudent = async (studentId: number) => {
  return api.get(`/api/transactions/student/${studentId}`);
};

// ========== Helper: Create payment for course and process immediately ==========

export const createAndPayForCourse = async (
  studentId: number,
  studentName: string,
  courseId: number,
  courseName: string,
  amount: number,
  paymentMethod: string
) => {
  // 1. Create the payment record
  const paymentResponse = await createPayment({
    studentId,
    studentName,
    paymentType: 'COURSE',
    amount,
    description: `Inscription au cours: ${courseName} (ID: ${courseId})`,
    academicYear: new Date().getFullYear().toString()
  });
  
  const payment = paymentResponse.data;
  
  // 2. Process the payment immediately
  const transactionResponse = await processPayment(payment.id, {
    amount,
    paymentMethod,
    notes: `Paiement pour inscription au cours: ${courseName}`
  });
  
  return {
    payment,
    transaction: transactionResponse.data
  };
};
