export interface Payment {
  id: number;
  studentId: number;
  studentName: string;
  paymentType: 'TUITION' | 'REGISTRATION' | 'CANTEEN' | 'TRANSPORT' | 'COURSE' | 'OTHER';
  amount: number;
  amountPaid: number;
  status: 'PENDING' | 'PARTIAL' | 'PAID' | 'OVERDUE' | 'CANCELLED';
  dueDate: string;
  academicYear: string;
  description: string;
  createdAt: string;
  updatedAt: string;
  courseId?: number;
  courseName?: string;
}

export interface Transaction {
  id: number;
  paymentId: number;
  studentId: number;
  amount: number;
  transactionType: 'PAYMENT' | 'REFUND';
  paymentMethod: 'CASH' | 'CARD' | 'BANK_TRANSFER' | 'CHECK' | 'ONLINE';
  referenceNumber: string;
  notes: string;
  transactionDate: string;
  createdBy: string;
}

export interface PaymentRequest {
  amount: number;
  paymentMethod: string;
  notes?: string;
}
