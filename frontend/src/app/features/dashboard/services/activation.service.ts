import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import {
  ActivationRequest,
  ActivationResponse,
  ActivationStatusResponse
} from '../../../core/models/activation.model';

@Injectable({
  providedIn: 'root'
})
export class ActivationService {
  private readonly baseUrl = `${environment.apiBaseUrl}/activations`;

  constructor(private readonly http: HttpClient) {}

  activate(payload: ActivationRequest): Observable<ActivationResponse> {
    return this.http.post<ActivationResponse>(this.baseUrl, payload);
  }

  getStatus(studentId: number): Observable<ActivationStatusResponse> {
    return this.http.get<ActivationStatusResponse>(`${this.baseUrl}/${studentId}/status`);
  }
}
