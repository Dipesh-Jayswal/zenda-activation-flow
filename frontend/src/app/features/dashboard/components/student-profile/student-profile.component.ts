import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { Student } from '../../../../core/models/dashboard.model';

@Component({
  selector: 'app-student-profile',
  standalone: true,
  templateUrl: './student-profile.component.html',
  styleUrl: './student-profile.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class StudentProfileComponent {
  @Input({ required: true }) student!: Student;
}
