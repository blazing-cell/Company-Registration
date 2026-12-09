import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Company } from '../../interfaces/company';


@Component({
  selector: 'app-company-detail',
  standalone: true,
  imports: [],
  templateUrl: './company-detail.html',
  styleUrl: './company-detail.scss'
})
export class CompanyDetail {
  @Input() company: Company | null = null;


  @Output() closed = new EventEmitter<void>();

  close(): void {
    this.closed.emit();
  }
}