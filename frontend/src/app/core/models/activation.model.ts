import { ActivationStatus } from './dashboard.model';

export interface ActivationRequest {
  studentId: number;
  name: string;
  phone: string;
  email: string;
  pan: string;
}

export interface ActivationResponse {
  activationId: number;
  studentId: number;
  status: ActivationStatus;
  activatedAt: string;
  name?: string;
  message: string;
}

export interface ActivationStatusResponse {
  studentId: number;
  activated: boolean;
  status: ActivationStatus;
  activatedAt: string | null;
}
