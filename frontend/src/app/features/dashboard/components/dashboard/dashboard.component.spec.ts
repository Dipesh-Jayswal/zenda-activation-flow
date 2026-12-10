import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { DashboardResponse } from '../../../../core/models/dashboard.model';
import { ActivationService } from '../../services/activation.service';
import { DashboardService } from '../../services/dashboard.service';
import { DashboardComponent } from './dashboard.component';

describe('DashboardComponent', () => {
  let dashboardServiceSpy: jasmine.SpyObj<DashboardService>;
  let activationServiceSpy: jasmine.SpyObj<ActivationService>;

  const baseDashboard: DashboardResponse = {
    student: {
      id: 1,
      fullName: 'Jessica John Jones',
      grade: 'FS1 Acacia',
      avatarUrl: 'assets/images/student-avatar.png'
    },
    school: {
      id: 1,
      name: 'Beaconhouse International School',
      code: 'BIS-01',
      logoUrl: 'assets/images/school-logo.svg'
    },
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
  };

  beforeEach(async () => {
    dashboardServiceSpy = jasmine.createSpyObj('DashboardService', ['getDashboard']);
    activationServiceSpy = jasmine.createSpyObj('ActivationService', ['activate', 'getStatus']);
    activationServiceSpy.getStatus.and.returnValue(
      of({
        studentId: 1,
        activated: false,
        status: 'NOT_ACTIVATED',
        activatedAt: null
      })
    );

    await TestBed.configureTestingModule({
      imports: [DashboardComponent],
      providers: [
        provideRouter([]),
        { provide: DashboardService, useValue: dashboardServiceSpy },
        { provide: ActivationService, useValue: activationServiceSpy }
      ]
    }).compileComponents();
  });

  function createComponent(): ComponentFixture<DashboardComponent> {
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();
    return fixture;
  }

  it('should render student, school, fee details, and Activate Now button from API', () => {
    dashboardServiceSpy.getDashboard.and.returnValue(of(baseDashboard));

    const fixture = createComponent();
    const el: HTMLElement = fixture.nativeElement;

    expect(el.querySelector('[data-testid="school-name"]')?.textContent).toContain('Beaconhouse International School');
    expect(el.querySelector('[data-testid="student-name"]')?.textContent).toContain('Jessica John Jones');
    expect(el.querySelector('[data-testid="student-grade"]')?.textContent).toContain('FS1 Acacia');
    expect(el.querySelector('[data-testid="annual-fee"]')?.textContent).toContain('₹ 3,40,000');
    expect(el.querySelector('[data-testid="activate-now-btn"]')).toBeTruthy();
  });

  it('should open and cancel the modal without calling activation API', () => {
    dashboardServiceSpy.getDashboard.and.returnValue(of(baseDashboard));
    const fixture = createComponent();

    fixture.nativeElement.querySelector('[data-testid="activate-now-btn"]').click();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('[data-testid="activation-modal"]')).toBeTruthy();

    fixture.nativeElement.querySelector('[data-testid="modal-cancel-btn"]').click();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('[data-testid="activation-modal"]')).toBeNull();
    expect(activationServiceSpy.activate).not.toHaveBeenCalled();
    expect(activationServiceSpy.getStatus).toHaveBeenCalledWith(1);
    expect(fixture.nativeElement.querySelector('[data-testid="activate-now-btn"]')).toBeTruthy();
  });

  it('should show ACTIVATED after Cancel if backend reports activation is already persisted', () => {
    dashboardServiceSpy.getDashboard.and.returnValue(of(baseDashboard));
    activationServiceSpy.getStatus.and.returnValue(
      of({
        studentId: 1,
        activated: true,
        status: 'ACTIVATED',
        activatedAt: '2026-12-09T18:00:00Z'
      })
    );

    const fixture = createComponent();
    fixture.nativeElement.querySelector('[data-testid="activate-now-btn"]').click();
    fixture.detectChanges();

    fixture.nativeElement.querySelector('[data-testid="modal-cancel-btn"]').click();
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[data-testid="activation-modal"]')).toBeNull();
    expect(activationServiceSpy.activate).not.toHaveBeenCalled();
    expect(fixture.nativeElement.querySelector('[data-testid="activated-badge"]')?.textContent).toContain('ACTIVATED');
    expect(fixture.nativeElement.querySelector('[data-testid="activate-now-btn"]')).toBeNull();
  });

  it('should update status to ACTIVATED, refresh dashboard from API, and close modal on successful activation', () => {
    const activatedDashboard: DashboardResponse = {
      ...baseDashboard,
      student: {
        ...baseDashboard.student,
        fullName: 'KRISHNA KUMAR SINGH'
      },
      activationStatus: 'ACTIVATED',
      activatedAt: '2026-12-09T18:00:00Z'
    };
    dashboardServiceSpy.getDashboard.and.returnValues(of(baseDashboard), of(activatedDashboard));
    activationServiceSpy.activate.and.returnValue(
      of({
        activationId: 10,
        studentId: 1,
        feeDetailId: 1,
        status: 'ACTIVATED',
        activatedAt: '2026-12-09T18:00:00Z',
        name: 'KRISHNA KUMAR SINGH',
        message: 'Credit line activated successfully'
      })
    );

    const fixture = createComponent();
    const component = fixture.componentInstance;

    component.openActivationModal();
    component.handleActivationSubmit({
      studentId: 1,
      feeDetailId: 1,
      name: 'KRISHNA KUMAR SINGH',
      phone: '+918329230391',
      email: 'xyz@gmail.com',
      pan: 'EEAPS6789R'
    });
    fixture.detectChanges();

    expect(dashboardServiceSpy.getDashboard).toHaveBeenCalledTimes(2);
    expect(fixture.nativeElement.querySelector('[data-testid="activation-modal"]')).toBeNull();
    expect(fixture.nativeElement.querySelector('[data-testid="activated-badge"]')?.textContent).toContain('ACTIVATED');
    expect(fixture.nativeElement.querySelector('[data-testid="student-name"]')?.textContent).toContain('KRISHNA KUMAR SINGH');
  });

  it('should keep modal open and show API error when activation request fails', () => {
    dashboardServiceSpy.getDashboard.and.returnValue(of(baseDashboard));
    activationServiceSpy.activate.and.returnValue(
      throwError(() => ({
        status: 409,
        error: 'Conflict',
        message: 'Credit line is already activated for student id: 1',
        fieldErrors: {}
      }))
    );

    const fixture = createComponent();
    const component = fixture.componentInstance;

    component.openActivationModal();
    component.handleActivationSubmit({
      studentId: 1,
      name: 'KRISHNA KUMAR SINGH',
      phone: '+918329230391',
      email: 'xyz@gmail.com',
      pan: 'EEAPS6789R'
    });
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[data-testid="activation-modal"]')).toBeTruthy();
    expect(fixture.nativeElement.querySelector('[data-testid="modal-api-error"]')?.textContent).toContain('already activated');
  });

  it('should preserve ACTIVATED state and updated student fullName when dashboard reloads from backend', () => {
    dashboardServiceSpy.getDashboard.and.returnValue(
      of({
        ...baseDashboard,
        student: {
          ...baseDashboard.student,
          fullName: 'KRISHNA KUMAR SINGH'
        },
        activationStatus: 'ACTIVATED',
        activatedAt: '2026-12-09T18:00:00Z'
      })
    );

    const fixture = createComponent();
    expect(fixture.nativeElement.querySelector('[data-testid="activated-badge"]')?.textContent).toContain('ACTIVATED');
    expect(fixture.nativeElement.querySelector('[data-testid="student-name"]')?.textContent).toContain('KRISHNA KUMAR SINGH');
    expect(fixture.nativeElement.querySelector('[data-testid="activate-now-btn"]')).toBeNull();
  });

  it('should display error state when dashboard API fails', () => {
    dashboardServiceSpy.getDashboard.and.returnValue(
      throwError(() => ({ status: 500, error: 'Server Error', message: 'Database unavailable' }))
    );

    const fixture = createComponent();
    expect(fixture.nativeElement.querySelector('[data-testid="error-state"]')?.textContent).toContain('Database unavailable');
  });
});
