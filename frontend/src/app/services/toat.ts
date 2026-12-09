
import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

export type ToastType = 'success' | 'error' | 'info';

export interface ToastNotification {
  message: string;
  type: ToastType;
  username?: string;
  suffix?: string;
}

@Injectable({
  providedIn: 'root'
})
export class ToastService {
  private toastSubject =
    new BehaviorSubject<ToastNotification | null>(null);

  toast$ = this.toastSubject.asObservable();

  private dismissTimer: ReturnType<typeof setTimeout> | null = null;

  show(
    message: string,
    type: ToastType = 'info',
    username?: string,
    suffix?: string
  ): void {
    // Clear the previous timer if a new toast appears.
    if (this.dismissTimer) {
      clearTimeout(this.dismissTimer);
    }

    this.toastSubject.next({
      message,
      type,
      username,
      suffix
    });

    // Automatically dismiss after 3 seconds.
    this.dismissTimer = setTimeout(() => {
      this.dismiss();
    }, 3000);
  }

  dismiss(): void {
    if (this.dismissTimer) {
      clearTimeout(this.dismissTimer);
      this.dismissTimer = null;
    }

    this.toastSubject.next(null);
  }
}
