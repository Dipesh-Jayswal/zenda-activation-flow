import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { ActivationStatus, FeeDetail } from '../../../../core/models/dashboard.model';
import { InrCurrencyPipe } from '../../../../shared/pipes/inr-currency.pipe';

@Component({
  selector: 'app-fee-widget',
  standalone: true,
  imports: [InrCurrencyPipe],
  templateUrl: './fee-widget.component.html',
  styleUrl: './fee-widget.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class FeeWidgetComponent {
  @Input({ required: true }) feeDetails!: FeeDetail;
  @Input({ required: true }) activationStatus!: ActivationStatus;
  @Output() activateClicked = new EventEmitter<void>();

  get isActivated(): boolean {
    return this.activationStatus === 'ACTIVATED';
  }

  get formattedInterestRate(): string {
    const rate = Number(this.feeDetails?.interestRate ?? 0);
    return Number.isInteger(rate) ? `${rate}%` : `${rate}%`;
  }
}
