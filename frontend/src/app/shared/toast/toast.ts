import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ToastService } from '../../services/toat';

@Component({
  selector: 'app-toast',
  standalone: true,
  templateUrl: './toast.html',
  styleUrl: './toast.scss'
})
export class Toast {
  private toastService = inject(ToastService);

  toast = toSignal(this.toastService.toast$, {
    initialValue: null
  });

  dismiss(): void {
    this.toastService.dismiss();
  }
}