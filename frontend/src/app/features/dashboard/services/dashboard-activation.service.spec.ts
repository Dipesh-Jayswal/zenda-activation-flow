import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';
import { ActivationService } from './activation.service';
import { DashboardService } from './dashboard.service';

describe('Dashboard & Activation HTTP Services', () => {
  let dashboardService: DashboardService;
  let activationService: ActivationService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    dashboardService = TestBed.inject(DashboardService);
    activationService = TestBed.inject(ActivationService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('DashboardService should call GET /dashboard/{studentId}', () => {
    dashboardService.getDashboard(1).subscribe((res) => {
      expect(res.student.fullName).toBe('Jessica John Jones');
    });

    const req = httpMock.expectOne(`${environment.apiBaseUrl}/dashboard/1`);
    expect(req.request.method).toBe('GET');
    req.flush({
      student: { id: 1, fullName: 'Jessica John Jones', grade: 'FS1 Acacia', avatarUrl: null },
      school: { id: 1, name: 'Beaconhouse International School', code: 'BIS-01', logoUrl: null },
      feeDetails: {
        id: 1,
        schoolId: 1,
        annualFee: 340000,
        currency: 'INR',
        interestRate: 0,
        creditLineLabel: 'pre-approved credit line',
        promoHeadline: 'Now pay your fee monthly with @',
        offerCode: 'ZENDA-0PCT-1',
        bannerImageUrl: null,
        active: true
      },
      activationStatus: 'NOT_ACTIVATED',
      activatedAt: null
    });
  });

  it('ActivationService should call POST /activations and GET /activations/{studentId}/status', () => {
    const payload = {
      studentId: 1,
      feeDetailId: 1,
      name: 'KRISHNA KUMAR SINGH',
      phone: '+918329230391',
      email: 'xyz@gmail.com',
      pan: 'EEAPS6789R'
    };

    activationService.activate(payload).subscribe((res) => {
      expect(res.status).toBe('ACTIVATED');
      expect(res.feeDetailId).toBe(1);
    });

    const postReq = httpMock.expectOne(`${environment.apiBaseUrl}/activations`);
    expect(postReq.request.method).toBe('POST');
    expect(postReq.request.body).toEqual(payload);
    postReq.flush({
      activationId: 1,
      studentId: 1,
      feeDetailId: 1,
      status: 'ACTIVATED',
      activatedAt: '2026-12-09T18:00:00Z',
      message: 'Activated'
    });

    activationService.getStatus(1).subscribe((res) => {
      expect(res.activated).toBeTrue();
    });

    const getReq = httpMock.expectOne(`${environment.apiBaseUrl}/activations/1/status`);
    expect(getReq.request.method).toBe('GET');
    getReq.flush({
      studentId: 1,
      feeDetailId: 1,
      activated: true,
      status: 'ACTIVATED',
      activatedAt: '2026-12-09T18:00:00Z'
    });
  });
});
