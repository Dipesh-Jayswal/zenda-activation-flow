import { FormControl } from '@angular/forms';
import {
  emailDotComValidator,
  nameAsPerPanValidator,
  panValidator,
  phoneIndiaValidator,
  trimmedRequiredValidator
} from './activation.validators';

describe('Activation Validators', () => {
  describe('phoneIndiaValidator', () => {
    const validator = phoneIndiaValidator();

    it('should accept +91 followed by 10 digits', () => {
      expect(validator(new FormControl('+919876543210'))).toBeNull();
      expect(validator(new FormControl('+918329230391'))).toBeNull();
    });

    it('should reject invalid phone formats', () => {
      expect(validator(new FormControl('9876543210'))).toEqual({ invalidPhone: true });
      expect(validator(new FormControl('+91987654321'))).toEqual({ invalidPhone: true });
      expect(validator(new FormControl('+9198765432101'))).toEqual({ invalidPhone: true });
      expect(validator(new FormControl('+9198765abcde'))).toEqual({ invalidPhone: true });
      expect(validator(new FormControl('+14155552671'))).toEqual({ invalidPhone: true });
    });
  });

  describe('emailDotComValidator', () => {
    const validator = emailDotComValidator();

    it('should accept valid .com emails', () => {
      expect(validator(new FormControl('user@gmail.com'))).toBeNull();
      expect(validator(new FormControl('dipesh@example.com'))).toBeNull();
    });

    it('should reject non-.com or invalid emails', () => {
      expect(validator(new FormControl('user@gmail'))).toEqual({ invalidEmailCom: true });
      expect(validator(new FormControl('user@example.in'))).toEqual({ invalidEmailCom: true });
      expect(validator(new FormControl('invalid-email'))).toEqual({ invalidEmailCom: true });
      expect(validator(new FormControl('user@site..com'))).toEqual({ invalidEmailCom: true });
    });
  });

  describe('panValidator', () => {
    const validator = panValidator();

    it('should accept ABCDE1234F format', () => {
      expect(validator(new FormControl('ABCDE1234F'))).toBeNull();
      expect(validator(new FormControl('EEAPS6789R'))).toBeNull();
    });

    it('should reject malformed PAN values', () => {
      expect(validator(new FormControl('abcde1234f'))).toEqual({ invalidPan: true });
      expect(validator(new FormControl('ABCD1234F'))).toEqual({ invalidPan: true });
      expect(validator(new FormControl('12345ABCDE'))).toEqual({ invalidPan: true });
    });
  });

  describe('nameAsPerPanValidator', () => {
    const validator = nameAsPerPanValidator();

    it('should accept letters and spaces only', () => {
      expect(validator(new FormControl('KRISHNA KUMAR SINGH'))).toBeNull();
      expect(validator(new FormControl('Jessica John Jones'))).toBeNull();
    });

    it('should reject special characters, digits, and single-char values', () => {
      expect(validator(new FormControl('KRISHNA@SINGH'))).toEqual({ invalidName: true });
      expect(validator(new FormControl('John_Doe'))).toEqual({ invalidName: true });
      expect(validator(new FormControl('John-123'))).toEqual({ invalidName: true });
      expect(validator(new FormControl('A'))).toEqual({ invalidName: true });
    });
  });

  describe('trimmedRequiredValidator', () => {
    const validator = trimmedRequiredValidator();

    it('should reject empty or whitespace-only values', () => {
      expect(validator(new FormControl(''))).toEqual({ required: true });
      expect(validator(new FormControl('   '))).toEqual({ required: true });
      expect(validator(new FormControl('Jessica'))).toBeNull();
    });
  });
});
