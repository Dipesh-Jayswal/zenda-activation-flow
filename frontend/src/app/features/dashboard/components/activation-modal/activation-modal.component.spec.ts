import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivationModalComponent } from './activation-modal.component';

describe('ActivationModalComponent', () => {
  let component: ActivationModalComponent;
  let fixture: ComponentFixture<ActivationModalComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ActivationModalComponent]
    }).compileComponents();

    fixture = TestBed.createComponent(ActivationModalComponent);
    component = fixture.componentInstance;
    component.studentId = 1;
    component.feeDetailId = 1;
    fixture.detectChanges();
  });

  afterEach(() => {
    fixture.destroy();
  });

  it('should lock background page scrolling while open and restore on destroy', () => {
    expect(document.body.classList.contains('modal-open')).toBeTrue();
    expect(document.documentElement.classList.contains('modal-open')).toBeTrue();

    fixture.destroy();
    expect(document.body.classList.contains('modal-open')).toBeFalse();
    expect(document.documentElement.classList.contains('modal-open')).toBeFalse();
  });

  it('should display validation errors when submitting an empty form', () => {
    const submitBtn: HTMLButtonElement = fixture.nativeElement.querySelector('[data-testid="modal-submit-btn"]');
    submitBtn.click();
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[data-testid="error-phone"]').textContent).toContain('required');
    expect(fixture.nativeElement.querySelector('[data-testid="error-pan"]').textContent).toContain('required');
    expect(fixture.nativeElement.querySelector('[data-testid="error-name"]').textContent).toContain('required');
    expect(fixture.nativeElement.querySelector('[data-testid="error-email"]').textContent).toContain('required');
  });

  it('should show green tick when valid and remove it when value becomes invalid', () => {
    component.phoneControl.setValue('+919876543210');
    component.phoneControl.markAsDirty();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('[data-testid="valid-tick-phone"]')).toBeTruthy();

    component.phoneControl.setValue('+9198765');
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('[data-testid="valid-tick-phone"]')).toBeNull();
    expect(fixture.nativeElement.querySelector('[data-testid="error-phone"]').textContent).toContain('+91');
  });

  it('should reject special characters in Name as in PAN Card and hide its green tick', () => {
    component.nameControl.setValue('KRISHNA KUMAR SINGH');
    component.nameControl.markAsDirty();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('[data-testid="valid-tick-name"]')).toBeTruthy();

    component.nameControl.setValue('KRISHNA@SINGH!');
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('[data-testid="valid-tick-name"]')).toBeNull();
    expect(fixture.nativeElement.querySelector('[data-testid="error-name"]').textContent).toContain('special characters');
  });

  it('should emit cancelled and not emit activateSubmitted on Cancel', () => {
    const cancelSpy = spyOn(component.cancelled, 'emit');
    const submitSpy = spyOn(component.activateSubmitted, 'emit');

    const cancelBtn: HTMLButtonElement = fixture.nativeElement.querySelector('[data-testid="modal-cancel-btn"]');
    cancelBtn.click();

    expect(cancelSpy).toHaveBeenCalledTimes(1);
    expect(submitSpy).not.toHaveBeenCalled();
  });

  it('should emit activateSubmitted when all fields are valid', () => {
    const submitSpy = spyOn(component.activateSubmitted, 'emit');

    component.activationForm.setValue({
      phone: '+918329230391',
      pan: 'EEAPS6789R',
      name: 'KRISHNA KUMAR SINGH',
      email: 'xyz@gmail.com'
    });
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[data-testid="valid-tick-phone"]')).toBeTruthy();
    expect(fixture.nativeElement.querySelector('[data-testid="valid-tick-pan"]')).toBeTruthy();
    expect(fixture.nativeElement.querySelector('[data-testid="valid-tick-name"]')).toBeTruthy();
    expect(fixture.nativeElement.querySelector('[data-testid="valid-tick-email"]')).toBeTruthy();

    component.onSubmit();

    expect(submitSpy).toHaveBeenCalledWith({
      studentId: 1,
      feeDetailId: 1,
      phone: '+918329230391',
      pan: 'EEAPS6789R',
      name: 'KRISHNA KUMAR SINGH',
      email: 'xyz@gmail.com'
    });
  });
});
