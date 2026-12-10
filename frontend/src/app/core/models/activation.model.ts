import { ActivationStatus } from './dashboard.model';

export interface ActivationRequest {
  studentId: number;
  feeDetailId?: number;
  name: string;
  phone: string;
  email: string;
  pan: string;
}

export interface ActivationResponse {
  activationId: number;
  studentId: number;
  feeDetailId?: number;
  status: ActivationStatus;
  activatedAt: string;
  name?: string;
  message: string;
}

export interface ActivationStatusResponse {
  studentId: number;
  feeDetailId?: number;
  activated: boolean;
  status: ActivationStatus;
  activatedAt: string | null;
}
