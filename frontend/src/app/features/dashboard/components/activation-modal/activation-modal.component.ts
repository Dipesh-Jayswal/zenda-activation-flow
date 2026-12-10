import { DOCUMENT } from '@angular/common';
import {
  ChangeDetectionStrategy,
  Component,
  EventEmitter,
  HostListener,
  Inject,
  Input,
  OnDestroy,
  OnInit,
  Output
} from '@angular/core';
import { AbstractControl, FormBuilder, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { ActivationRequest } from '../../../../core/models/activation.model';
import {
  emailDotComValidator,
  nameAsPerPanValidator,
  panValidator,
  phoneIndiaValidator,
  trimmedRequiredValidator
} from '../../../../shared/validators/activation.validators';

@Component({
  selector: 'app-activation-modal',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './activation-modal.component.html',
  styleUrl: './activation-modal.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ActivationModalComponent implements OnInit, OnDestroy {
  @Input({ required: true }) studentId!: number;
  @Input() feeDetailId?: number;
  @Input() isSubmitting = false;
  @Input() apiError: string | null = null;
  @Input() backendFieldErrors: Record<string, string> = {};

  @Output() cancelled = new EventEmitter<void>();
  @Output() activateSubmitted = new EventEmitter<ActivationRequest>();

  submitted = false;
  readonly activationForm: FormGroup;

  constructor(
    private readonly fb: FormBuilder,
    @Inject(DOCUMENT) private readonly document: Document
  ) {
    this.activationForm = this.fb.group({
      phone: ['', [trimmedRequiredValidator(), phoneIndiaValidator()]],
      pan: ['', [trimmedRequiredValidator(), panValidator()]],
      name: ['', [trimmedRequiredValidator(), nameAsPerPanValidator()]],
      email: ['', [trimmedRequiredValidator(), emailDotComValidator()]]
    });
  }

  ngOnInit(): void {
    this.document.documentElement.classList.add('modal-open');
    this.document.body.classList.add('modal-open');
  }

  ngOnDestroy(): void {
    this.document.documentElement.classList.remove('modal-open');
    this.document.body.classList.remove('modal-open');
  }

  @HostListener('document:keydown.escape')
  onEscapeKey(): void {
    if (!this.isSubmitting) {
      this.onCancel();
    }
  }

  get phoneControl(): AbstractControl {
    return this.activationForm.get('phone')!;
  }

  get panControl(): AbstractControl {
    return this.activationForm.get('pan')!;
  }

  get nameControl(): AbstractControl {
    return this.activationForm.get('name')!;
  }

  get emailControl(): AbstractControl {
    return this.activationForm.get('email')!;
  }

  isFieldValid(controlName: string): boolean {
    const control = this.activationForm.get(controlName);
    if (!control) {
      return false;
    }
    const raw = typeof control.value === 'string' ? control.value.trim() : '';
    return raw.length > 0 && control.valid;
  }

  shouldShowError(controlName: string): boolean {
    const control = this.activationForm.get(controlName);
    if (!control) {
      return false;
    }
    const hasBackendError = Boolean(this.backendFieldErrors[controlName]);
    return hasBackendError || (control.invalid && (control.dirty || control.touched || this.submitted));
  }

  getFieldError(controlName: string): string | null {
    if (this.backendFieldErrors[controlName]) {
      return this.backendFieldErrors[controlName];
    }

    const control = this.activationForm.get(controlName);
    if (!control || !control.errors) {
      return null;
    }

    if (control.errors['required']) {
      switch (controlName) {
        case 'phone':
          return 'Phone number is required';
        case 'pan':
          return 'PAN card number is required';
        case 'name':
          return 'Name as in PAN Card is required';
        case 'email':
          return 'Email is required';
        default:
          return 'This field is required';
      }
    }

    if (control.errors['invalidPhone']) {
      return 'Phone must start with +91 followed by exactly 10 digits (e.g. +919876543210)';
    }

    if (control.errors['invalidPan']) {
      return 'PAN must match format ABCDE1234F (5 uppercase letters, 4 digits, 1 uppercase letter)';
    }

    if (control.errors['invalidEmailCom']) {
      return 'Enter a valid email address ending in .com (e.g. user@gmail.com)';
    }

    if (control.errors['invalidName']) {
      return 'Name must contain only letters and spaces (no numbers or special characters)';
    }

    return 'Invalid value';
  }

  onCancel(): void {
    if (this.isSubmitting) {
      return;
    }
    this.cancelled.emit();
  }

  onSubmit(): void {
    this.submitted = true;
    this.activationForm.markAllAsTouched();

    if (this.activationForm.invalid || this.isSubmitting) {
      return;
    }

    const raw = this.activationForm.getRawValue();
    this.activateSubmitted.emit({
      studentId: this.studentId,
      ...(this.feeDetailId !== undefined ? { feeDetailId: this.feeDetailId } : {}),
      name: String(raw.name).trim(),
      phone: String(raw.phone).trim(),
      email: String(raw.email).trim(),
      pan: String(raw.pan).trim()
    });
  }
}
