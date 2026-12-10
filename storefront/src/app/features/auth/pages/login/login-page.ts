import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthLayout } from '../../components/auth-layout/auth-layout';
import { Credentials } from '../../components/credentials/credentials';
import { AuthService } from '../../data-access/auth.service';

@Component({
  selector: 'app-login-page',
  imports: [AuthLayout, Credentials, ReactiveFormsModule, RouterLink],
  templateUrl: './login-page.html',
  styleUrl: '../../components/auth-form.css',
})
export class LoginPage {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  private readonly registration = this.router.currentNavigation()?.extras.state;
  protected readonly registeredEmail: string = this.registration?.['registeredEmail'] ?? '';
  protected readonly newSeller = this.registration?.['registeredRole'] === 'SELLER';
  protected readonly submitting = signal(false);
  protected readonly error = signal('');
  protected readonly form = inject(FormBuilder).nonNullable.group({
    email: [
      this.registeredEmail,
      [Validators.required, Validators.email, Validators.maxLength(254)],
    ],
    password: ['', Validators.required],
  });

  protected submit(): void {
    if (this.submitting()) return;
    this.error.set('');
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting.set(true);
    this.auth
      .login(this.form.getRawValue())
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.submitting.set(false)),
      )
      .subscribe({
        next: () => void this.router.navigateByUrl(this.newSeller ? '/profile' : '/'),
        error: (error: HttpErrorResponse) => this.showError(error.status),
      });
  }

  private showError(status: number): void {
    this.error.set(
      status === 401
        ? 'Check your email and password and try again.'
        : 'Sign in is temporarily unavailable. Please try again later.',
    );
  }
}
