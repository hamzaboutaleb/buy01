import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, input, output, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { ProfileService } from '../../data-access/profile.service';

@Component({
  selector: 'app-email-editor',
  imports: [ReactiveFormsModule],
  templateUrl: './email-editor.html',
  styleUrl: '../field-editor.css',
})
export class EmailEditor {
  readonly email = input.required<string>();
  readonly updated = output<string>();

  private readonly profiles = inject(ProfileService);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly editing = signal(false);
  protected readonly saving = signal(false);
  protected readonly saved = signal(false);
  protected readonly error = signal('');
  protected readonly address = new FormControl('', {
    nonNullable: true,
    validators: [Validators.required, Validators.email, Validators.maxLength(254)],
  });
  protected readonly form = new FormGroup({ email: this.address });

  protected edit(): void {
    this.address.reset(this.email());
    this.saved.set(false);
    this.error.set('');
    this.editing.set(true);
  }

  protected save(): void {
    if (this.saving()) return;
    const email = this.address.value.trim();
    this.address.setValue(email);
    this.address.markAsTouched();
    this.error.set('');
    if (this.address.invalid) return;
    if (email.toLowerCase() === this.email().toLowerCase()) {
      this.editing.set(false);
      return;
    }

    this.saving.set(true);
    this.profiles.updateEmail(email).pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.saving.set(false)),
    ).subscribe({
      next: (account) => {
        this.updated.emit(account.email);
        this.editing.set(false);
        this.saved.set(true);
      },
      error: (response: HttpErrorResponse) => this.showError(response.status),
    });
  }

  private showError(status: number): void {
    if (status === 409 || status === 400) {
      this.address.setErrors(status === 409 ? { duplicate: true } : { email: true });
      return;
    }
    this.error.set('Could not save your email. Please try again.');
  }
}
