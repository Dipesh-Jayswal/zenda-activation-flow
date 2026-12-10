export type ActivationStatus = 'NOT_ACTIVATED' | 'ACTIVATED';

export interface Student {
  id: number;
  fullName: string;
  grade: string;
  avatarUrl: string | null;
}

export interface School {
  id: number;
  name: string;
  code: string;
  logoUrl: string | null;
}

export interface FeeDetail {
  id: number;
  annualFee: number;
  currency: string;
  interestRate: number;
  creditLineLabel: string;
  promoHeadline: string;
}

export interface DashboardResponse {
  student: Student;
  school: School;
  feeDetails: FeeDetail;
  activationStatus: ActivationStatus;
  activatedAt: string | null;
}
