import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs';
import { environment } from '../../../../../environments/environment';
import { ActivationRequest } from '../../../../core/models/activation.model';
import { ApiErrorResponse } from '../../../../core/models/api-error.model';
import { DashboardResponse } from '../../../../core/models/dashboard.model';
import { ActivationService } from '../../services/activation.service';
import { DashboardService } from '../../services/dashboard.service';
import { ActivationModalComponent } from '../activation-modal/activation-modal.component';
import { FeeWidgetComponent } from '../fee-widget/fee-widget.component';
import { SchoolInfoComponent } from '../school-info/school-info.component';
import { StudentProfileComponent } from '../student-profile/student-profile.component';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    SchoolInfoComponent,
    StudentProfileComponent,
    FeeWidgetComponent,
    ActivationModalComponent
  ],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class DashboardComponent implements OnInit {
  private readonly dashboardService = inject(DashboardService);
  private readonly activationService = inject(ActivationService);
  private readonly route = inject(ActivatedRoute);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly destroyRef = inject(DestroyRef);

  studentId = environment.defaultStudentId;
  dashboard: DashboardResponse | null = null;
  isLoading = true;
  loadError: string | null = null;

  isModalOpen = false;
  isSubmittingActivation = false;
  modalApiError: string | null = null;
  modalFieldErrors: Record<string, string> = {};
  successMessage: string | null = null;

  ngOnInit(): void {
    this.route.paramMap
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((params) => {
        const rawId = params.get('studentId');
        const parsed = rawId ? Number(rawId) : environment.defaultStudentId;
        this.studentId = Number.isInteger(parsed) && parsed > 0 ? parsed : environment.defaultStudentId;
        this.loadDashboard();
      });
  }

  loadDashboard(): void {
    this.isLoading = true;
    this.loadError = null;
    this.cdr.markForCheck();

    this.dashboardService
      .getDashboard(this.studentId)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => {
          this.isLoading = false;
          this.cdr.markForCheck();
        })
      )
      .subscribe({
        next: (response) => {
          this.dashboard = response;
        },
        error: (err: ApiErrorResponse) => {
          this.dashboard = null;
          this.loadError = err?.message || 'Unable to load dashboard details. Please try again.';
        }
      });
  }

  openActivationModal(): void {
    if (!this.dashboard || this.dashboard.activationStatus === 'ACTIVATED') {
      return;
    }
    this.modalApiError = null;
    this.modalFieldErrors = {};
    this.isModalOpen = true;
    this.cdr.markForCheck();
  }

  closeActivationModal(): void {
    if (this.isSubmittingActivation) {
      return;
    }
    this.isModalOpen = false;
    this.modalApiError = null;
    this.modalFieldErrors = {};
    this.cdr.markForCheck();

    if (this.dashboard) {
      this.syncPersistedStatus();
    }
  }

  private syncPersistedStatus(): void {
    const status$ = this.activationService.getStatus(this.studentId);
    if (!status$) {
      return;
    }

    status$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (statusRes) => {
          if (this.dashboard && (statusRes.activated || statusRes.status === 'ACTIVATED')) {
            this.dashboard = {
              ...this.dashboard,
              activationStatus: 'ACTIVATED',
              activatedAt: statusRes.activatedAt ?? this.dashboard.activatedAt
            };
            this.cdr.markForCheck();
          }
        },
        error: () => {
          // Keep current dashboard view intact if background status check fails on cancel.
        }
      });
  }

  handleActivationSubmit(payload: ActivationRequest): void {
    if (this.isSubmittingActivation || !this.dashboard) {
      return;
    }

    this.isSubmittingActivation = true;
    this.modalApiError = null;
    this.modalFieldErrors = {};
    this.cdr.markForCheck();

    this.activationService
      .activate(payload)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => {
          this.isSubmittingActivation = false;
          this.cdr.markForCheck();
        })
      )
      .subscribe({
        next: (response) => {
          if (this.dashboard) {
            this.dashboard = {
              ...this.dashboard,
              student: {
                ...this.dashboard.student,
                fullName: response.name ?? payload.name
              },
              activationStatus: response.status,
              activatedAt: response.activatedAt
            };
          }
          this.isModalOpen = false;
          this.successMessage = response.message || 'Credit line activated successfully.';
          this.refreshDashboardFromApi();
        },
        error: (err: ApiErrorResponse) => {
          this.modalApiError = err?.message || 'Activation failed. Please verify your details and try again.';
          this.modalFieldErrors = err?.fieldErrors || {};
        }
      });
  }

  private refreshDashboardFromApi(): void {
    const refresh$ = this.dashboardService.getDashboard(this.studentId);
    if (!refresh$) {
      return;
    }

    refresh$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (freshDashboard) => {
          this.dashboard = freshDashboard;
          this.cdr.markForCheck();
        },
        error: () => {
          // Keep confirmed activation state visible if background refresh fails transiently.
        }
      });
  }
}
