import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

export const PHONE_REGEX = /^\+91[0-9]{10}$/;
export const EMAIL_COM_REGEX = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.com$/;
export const PAN_REGEX = /^[A-Z]{5}[0-9]{4}[A-Z]$/;
export const NAME_AS_PER_PAN_REGEX = /^[A-Za-z]+(?:\s+[A-Za-z]+)*$/;

export function trimmedRequiredValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const value = typeof control.value === 'string' ? control.value.trim() : '';
    return value.length > 0 ? null : { required: true };
  };
}

export function nameAsPerPanValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const raw = typeof control.value === 'string' ? control.value.trim() : '';
    if (!raw) {
      return null;
    }
    const valid = raw.length >= 2 && raw.length <= 150 && NAME_AS_PER_PAN_REGEX.test(raw);
    return valid ? null : { invalidName: true };
  };
}

export function phoneIndiaValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const raw = typeof control.value === 'string' ? control.value.trim() : '';
    if (!raw) {
      return null;
    }
    return PHONE_REGEX.test(raw) ? null : { invalidPhone: true };
  };
}

export function emailDotComValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const raw = typeof control.value === 'string' ? control.value.trim() : '';
    if (!raw) {
      return null;
    }
    const valid = EMAIL_COM_REGEX.test(raw) && !raw.includes('..');
    return valid ? null : { invalidEmailCom: true };
  };
}

export function panValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const raw = typeof control.value === 'string' ? control.value.trim() : '';
    if (!raw) {
      return null;
    }
    return PAN_REGEX.test(raw) ? null : { invalidPan: true };
  };
}
