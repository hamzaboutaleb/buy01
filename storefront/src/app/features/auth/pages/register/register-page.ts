import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, ValidatorFn, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthLayout } from '../../components/auth-layout/auth-layout';
import { Credentials } from '../../components/credentials/credentials';
import { AuthService } from '../../data-access/auth.service';
import { AccountRole } from '../../../../core/session/session.service';

const passwordByteLimit: ValidatorFn = (control) =>
  new TextEncoder().encode(control.value).length > 72 ? { tooManyBytes: true } : null;

@Component({
  selector: 'app-register-page',
  imports: [AuthLayout, Credentials, ReactiveFormsModule, RouterLink],
  templateUrl: './register-page.html',
  styleUrls: ['../../components/auth-form.css', './register-page.css'],
})
export class RegisterPage {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  private readonly builder = inject(FormBuilder).nonNullable;

  protected readonly submitting = signal(false);
  protected readonly error = signal('');
  protected readonly form = this.builder.group({
    role: this.builder.control<AccountRole>('CLIENT'),
    name: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(254)]],
    password: [
      '',
      [Validators.required, Validators.pattern(/\S/), Validators.minLength(8), passwordByteLimit],
    ],
  });

  protected submit(): void {
    if (this.submitting()) return;
    this.error.set('');
    this.form.markAllAsTouched();
    if (this.form.invalid) return;

    const account = this.form.getRawValue();
    this.submitting.set(true);
    this.auth
      .register(account)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.submitting.set(false)),
      )
      .subscribe({
        next: ({ email, role }) =>
          void this.router.navigateByUrl('/login', {
            state: { registeredEmail: email, registeredRole: role },
            replaceUrl: true,
          }),
        error: (response: HttpErrorResponse) => this.showError(response.status, account.email),
      });
  }

  private showError(status: number, submittedEmail: string): void {
    const email = this.form.controls.email;
    if (status === 409 && email.value === submittedEmail) {
      email.setErrors({ duplicate: true });
      return;
    }
    this.error.set(
      status === 400
        ? 'Check your details and try again.'
        : 'Registration is temporarily unavailable. Please try again later.',
    );
  }
}
