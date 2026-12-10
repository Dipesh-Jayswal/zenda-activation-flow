import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { School } from '../../../../core/models/dashboard.model';

@Component({
  selector: 'app-school-info',
  standalone: true,
  templateUrl: './school-info.component.html',
  styleUrl: './school-info.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class SchoolInfoComponent {
  @Input({ required: true }) school!: School;
}
